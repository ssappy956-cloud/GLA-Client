#include <array>
#include <string_view>

#include <pl/Mod.hpp>
#include <pl/ModMenu.hpp>

#include "gla/build_core.hpp"

namespace {

constexpr std::string_view kStatusModuleId = "gla.client.status";
constexpr std::uint32_t kGlaGreen = 0xFF39FF14U;
constexpr std::uint32_t kWhite = 0xFFFFFFFFU;
constexpr std::uint32_t kMuted = 0xFFB5C6BAU;

void clearStatusHud() {
    const std::array<pl::modmenu::DrawCommand, 0> empty{};
    pl::modmenu::submitDrawCommands(kStatusModuleId, empty);
}

void publishStatusHud(bool visible) {
    if (!visible) {
        clearStatusHud();
        return;
    }

    const std::array<pl::modmenu::DrawCommand, 4> commands{{
        {
            .type = pl::modmenu::DrawCommandType::Text,
            .x = 18.0F,
            .y = 20.0F,
            .w = 330.0F,
            .h = 24.0F,
            .color = kGlaGreen,
            .size = 18.0F,
            .text = "G L A   C L I E N T  /  N A T I V E",
        },
        {
            .type = pl::modmenu::DrawCommandType::Text,
            .x = 18.0F,
            .y = 44.0F,
            .w = 330.0F,
            .h = 20.0F,
            .color = kWhite,
            .size = 14.0F,
            .text = "AutoMapArt native planning core: linked",
        },
        {
            .type = pl::modmenu::DrawCommandType::Text,
            .x = 18.0F,
            .y = 64.0F,
            .w = 330.0F,
            .h = 20.0F,
            .color = kMuted,
            .size = 13.0F,
            .text = "Live world / inventory feed: not connected",
        },
        {
            .type = pl::modmenu::DrawCommandType::Text,
            .x = 18.0F,
            .y = 83.0F,
            .w = 360.0F,
            .h = 20.0F,
            .color = kMuted,
            .size = 13.0F,
            .text = "Block placement is disabled until a validated adapter exists",
        },
    }};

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
                    "Native GLA status panel. Live world data and automatic "
                    "block placement are not available in this integration slice.")
                .defaultEnabled(true)
                .onToggle([](std::string_view, bool enabled) {
                    publishStatusHud(enabled);
                })
                .registerModule();

        if (!registered) {
            mSelf.getLogger().error("Failed to register the GLA status module");
            return false;
        }

        publishStatusHud(true);
        return true;
    }

    bool disable() {
        clearStatusHud();
        pl::modmenu::unregisterModule(kStatusModuleId);
        return true;
    }

    bool unload() {
        return disable();
    }

private:
    ll::mod::NativeMod &mSelf;
};

} // namespace

PL_REGISTER_MOD(GlaClientMod, GlaClientMod::instance())
