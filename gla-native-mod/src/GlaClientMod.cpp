#include <atomic>
#include <chrono>
#include <cstdint>
#include <cstdio>
#include <string>
#include <string_view>
#include <thread>
#include <utility>
#include <vector>

#include <pl/Mod.hpp>
#include <pl/ModMenu.hpp>
#include <pl/runtime/LocalPlayer.hpp>

#include "gla/build_core.hpp"

namespace {

constexpr std::string_view kStatusModuleId = "gla.client.status";
constexpr std::uint32_t kGlaGreen = 0xFF39FF14U;
constexpr std::uint32_t kWhite = 0xFFFFFFFFU;
constexpr std::uint32_t kMuted = 0xFFB5C6BAU;

void clearStatusHud() {
    const std::vector<pl::modmenu::DrawCommand> empty;
    pl::modmenu::submitDrawCommands(kStatusModuleId, empty);
}

void publishStatusHud() {
    std::vector<pl::modmenu::DrawCommand> commands;
    commands.reserve(6);

    auto addText = [&commands](float y, std::uint32_t color,
                               float size, std::string text) {
        pl::modmenu::DrawCommand command;
        command.type = pl::modmenu::DrawCommandType::Text;
        command.x = 18.0F;
        command.y = y;
        command.w = 380.0F;
        command.h = 22.0F;
        command.color = color;
        command.size = size;
        command.text = std::move(text);
        commands.push_back(std::move(command));
    };

    addText(20.0F, kGlaGreen, 18.0F,
            "G L A   C L I E N T  /  N A T I V E");
    addText(44.0F, kWhite, 14.0F,
            "AutoMapArt native planning core: linked");

    float position[3]{};
    if (pl::runtime::ReadLocalPlayerPosition(position)) {
        char coordinates[128]{};
        std::snprintf(coordinates, sizeof(coordinates),
                      "Player position: X %.2f  Y %.2f  Z %.2f",
                      static_cast<double>(position[0]),
                      static_cast<double>(position[1]),
                      static_cast<double>(position[2]));
        addText(66.0F, kGlaGreen, 14.0F, coordinates);
        addText(87.0F, kMuted, 13.0F,
                "Local-player feed: LIVE (position snapshot)");
    } else {
        addText(66.0F, kMuted, 14.0F,
                "Local-player feed: waiting for a fresh game snapshot");
        addText(87.0F, kMuted, 13.0F,
                "Enter a world to check coordinate availability");
    }

    addText(109.0F, kMuted, 13.0F,
            "Inventory / block feed: not connected");
    addText(130.0F, kMuted, 13.0F,
            "Automatic placement: disabled until validated");

    pl::modmenu::submitDrawCommands(kStatusModuleId, commands);
}

class GlaClientMod {
public:
    static GlaClientMod &instance() {
        static GlaClientMod mod;
        return mod;
    }

    GlaClientMod() : mSelf(*ll::mod::NativeMod::current()) {}

    bool load() {
        // Smoke-test the exact feet-to-block conversion from GLA's existing core.
        // This is deliberately a local test value, not fabricated player data.
        const gla::BlockPos probe = gla::block_under_feet(0.25, 64.0, -0.25);
        if (probe.x != 0 || probe.y != 64 || probe.z != -1) {
            mSelf.getLogger().error("GLA native planning-core smoke test failed");
            return false;
        }

        mSelf.getLogger().info(
            "GLA native module loaded; AutoMapArt planning core is linked");
        return true;
    }

    bool enable() {
        const bool registered =
            pl::modmenu::ModuleBuilder("gla.client.status", "GLA Client Status")
                .modId(mSelf.getId())
                .description(
                    "Native GLA status and read-only local-player coordinates. "
                    "Inventory, block data and automatic placement are not connected.")
                .defaultEnabled(true)
                .onToggle([this](std::string_view, bool enabled) {
                    if (enabled) {
                        startHudWorker();
                    } else {
                        stopHudWorker();
                        clearStatusHud();
                    }
                })
                .registerModule();

        if (!registered) {
            mSelf.getLogger().error("Failed to register the GLA status module");
            return false;
        }

        startHudWorker();
        return true;
    }

    bool disable() {
        stopHudWorker();
        clearStatusHud();
        pl::modmenu::unregisterModule(kStatusModuleId);
        return true;
    }

    bool unload() {
        return disable();
    }

private:
    void startHudWorker() {
        bool expected = false;
        if (!mRunning.compare_exchange_strong(expected, true,
                                              std::memory_order_acq_rel)) {
            return;
        }

        mWorker = std::thread([this] {
            while (mRunning.load(std::memory_order_acquire)) {
                publishStatusHud();
                std::this_thread::sleep_for(std::chrono::milliseconds(250));
            }
        });
    }

    void stopHudWorker() {
        mRunning.store(false, std::memory_order_release);
        if (mWorker.joinable() &&
            mWorker.get_id() != std::this_thread::get_id()) {
            mWorker.join();
        }
    }

    ll::mod::NativeMod &mSelf;
    std::atomic_bool mRunning{false};
    std::thread mWorker;
};

} // namespace

PL_REGISTER_MOD(GlaClientMod, GlaClientMod::instance())
