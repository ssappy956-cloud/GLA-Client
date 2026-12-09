#include "gla/build_core.hpp"

#include <algorithm>
#include <cmath>
#include <limits>
#include <stdexcept>

namespace gla {
namespace {
double color_distance(const Rgb& a, const Pixel& b) {
    const double dr = static_cast<double>(a.r) - b.r;
    const double dg = static_cast<double>(a.g) - b.g;
    const double db = static_cast<double>(a.b) - b.b;
    return std::sqrt(3.0 * dr * dr + 4.0 * dg * dg + 2.0 * db * db);
}

BlockPos rotate_relative(int x, int z, int turns) {
    switch ((turns % 4 + 4) % 4) {
        case 1: return {z, 0, -x};
        case 2: return {-x, 0, -z};
        case 3: return {-z, 0, x};
        default: return {x, 0, z};
    }
}

long long distance_squared(const BlockPos& a, const BlockPos& b) {
    const long long dx = static_cast<long long>(a.x) - b.x;
    const long long dy = static_cast<long long>(a.y) - b.y;
    const long long dz = static_cast<long long>(a.z) - b.z;
    return dx * dx + dy * dy + dz * dz;
}
} // namespace

BlockPos rotate_offset(int x, int z, int quarter_turns) {
    if (quarter_turns < 0 || quarter_turns > 3)
        throw std::invalid_argument("quarter_turns must be between 0 and 3.");
    return rotate_relative(x, z, quarter_turns);
}

MapArtPlan make_mapart_plan(
    const Image& image,
    const std::vector<HotbarBlock>& hotbar,
    const MapArtConfig& config) {
    if (image.width <= 0 || image.height <= 0)
        throw std::invalid_argument("Image dimensions must be positive.");
    const auto expected = static_cast<std::size_t>(image.width) *
                          static_cast<std::size_t>(image.height);
    if (image.pixels.size() != expected)
        throw std::invalid_argument("Pixel buffer size does not match image dimensions.");
    if (config.quarter_turns < 0 || config.quarter_turns > 3)
        throw std::invalid_argument("quarter_turns must be between 0 and 3.");

    std::vector<int> remaining;
    remaining.reserve(hotbar.size());
    for (const auto& item : hotbar) {
        if (item.slot < 0 || item.slot > 8)
            throw std::invalid_argument("Hotbar slots must be between 0 and 8.");
        remaining.push_back(std::max(0, item.available_count));
    }

    MapArtPlan plan;
    plan.placements.reserve(expected);
    for (std::size_t index = 0; index < image.pixels.size(); ++index) {
        const Pixel& pixel = image.pixels[index];
        if (pixel.a < config.transparent_below) {
            ++plan.skipped_transparent;
            continue;
        }

        int best_index = -1;
        double best_distance = std::numeric_limits<double>::max();
        for (std::size_t i = 0; i < hotbar.size(); ++i) {
            if (remaining[i] <= 0 || hotbar[i].block_id.empty()) continue;
            const double distance = color_distance(hotbar[i].map_color, pixel);
            if (distance < best_distance) {
                best_distance = distance;
                best_index = static_cast<int>(i);
            }
        }
        if (best_index < 0 || best_distance > config.max_color_distance) {
            ++plan.pixels_without_material;
            continue;
        }

        --remaining[static_cast<std::size_t>(best_index)];
        const int x = static_cast<int>(index % static_cast<std::size_t>(image.width));
        const int z = static_cast<int>(index / static_cast<std::size_t>(image.width));
        const BlockPos rotated = rotate_relative(x, z, config.quarter_turns);
        const HotbarBlock& selected = hotbar[static_cast<std::size_t>(best_index)];
        plan.placements.push_back({
            {config.origin.x + rotated.x, config.origin.y, config.origin.z + rotated.z},
            selected.block_id, selected.slot, index, best_distance
        });
        ++plan.material_counts[selected.block_id];
    }
    return plan;
}

std::vector<SchematicPlacement> make_schematic_plan(
    const std::vector<SchematicBlock>& blocks,
    const SchematicConfig& config) {
    if (config.quarter_turns < 0 || config.quarter_turns > 3)
        throw std::invalid_argument("quarter_turns must be between 0 and 3.");
    if (config.scale < 1 || config.scale > 16)
        throw std::invalid_argument("scale must be between 1 and 16.");

    std::vector<SchematicPlacement> result;
    const std::size_t expansion = static_cast<std::size_t>(config.scale) *
                                  static_cast<std::size_t>(config.scale) *
                                  static_cast<std::size_t>(config.scale);
    result.reserve(blocks.size() * expansion);
    for (const auto& block : blocks) {
        const BlockPos rotated = rotate_relative(block.x, block.z, config.quarter_turns);
        for (int dx = 0; dx < config.scale; ++dx) {
            for (int dy = 0; dy < config.scale; ++dy) {
                for (int dz = 0; dz < config.scale; ++dz) {
                    result.push_back({
                        {config.origin.x + rotated.x * config.scale + dx,
                         config.origin.y + block.y * config.scale + dy,
                         config.origin.z + rotated.z * config.scale + dz},
                        block.block_id
                    });
                }
            }
        }
    }
    std::stable_sort(result.begin(), result.end(), [&](const auto& a, const auto& b) {
        return distance_squared(a.target, config.player_position) <
               distance_squared(b.target, config.player_position);
    });
    return result;
}

BlockPos block_under_feet(double feet_x, double feet_y, double feet_z) {
    return {static_cast<int>(std::floor(feet_x)),
            static_cast<int>(std::floor(feet_y)),
            static_cast<int>(std::floor(feet_z))};
}
} // namespace gla
