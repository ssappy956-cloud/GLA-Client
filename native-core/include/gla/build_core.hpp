#pragma once

#include <cstddef>
#include <cstdint>
#include <map>
#include <string>
#include <vector>

namespace gla {
struct BlockPos { int x{}; int y{}; int z{}; };
struct Rgb { std::uint8_t r{}; std::uint8_t g{}; std::uint8_t b{}; };
struct Pixel { std::uint8_t r{}; std::uint8_t g{}; std::uint8_t b{}; std::uint8_t a{255}; };
struct Image { int width{}; int height{}; std::vector<Pixel> pixels; };

// One available block stack in the player's hotbar (slots 0..8).
struct HotbarBlock {
    std::string block_id;
    int slot{};
    Rgb map_color{};
    int available_count{};
};

struct Placement {
    BlockPos target{};
    std::string block_id;
    int hotbar_slot{};
    std::size_t pixel_index{};
    double color_distance{};
};

struct MapArtConfig {
    // Exact first target block. No hidden forward/up offset is added.
    BlockPos origin{};
    int quarter_turns{};
    int max_color_distance{150};
    std::uint8_t transparent_below{16};
};

BlockPos rotate_offset(int x, int z, int quarter_turns);

struct MapArtPlan {
    std::vector<Placement> placements;
    std::map<std::string, int> material_counts;
    std::size_t skipped_transparent{};
    std::size_t pixels_without_material{};
};

// Plans an RGBA image using only the supplied hotbar stacks.
// It does not read or modify Minecraft by itself.
MapArtPlan make_mapart_plan(
    const Image& image,
    const std::vector<HotbarBlock>& hotbar,
    const MapArtConfig& config);

struct SchematicBlock {
    int x{};
    int y{};
    int z{};
    std::string block_id;
};

struct SchematicConfig {
    BlockPos origin{};
    BlockPos player_position{};
    int quarter_turns{};
    int scale{1};
};

struct SchematicPlacement { BlockPos target{}; std::string block_id; };

// Applies origin, rotation, scaling, then orders targets nearest to player.
std::vector<SchematicPlacement> make_schematic_plan(
    const std::vector<SchematicBlock>& blocks,
    const SchematicConfig& config);

// Pass feet coordinates, not eye coordinates.
BlockPos block_under_feet(double feet_x, double feet_y, double feet_z);
} // namespace gla
