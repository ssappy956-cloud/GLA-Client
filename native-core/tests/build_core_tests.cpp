#include "gla/build_core.hpp"

#include <cstdlib>
#include <iostream>
#include <stdexcept>
#include <string>
#include <vector>

namespace {
void require(bool condition, const std::string& message) {
    if (!condition) throw std::runtime_error(message);
}
void test_mapart_origin_has_no_hidden_offset() {
    gla::Image image{1, 1, {{255, 0, 0, 255}}};
    std::vector<gla::HotbarBlock> hotbar{{"minecraft:red_concrete", 2, {255, 0, 0}, 1}};
    gla::MapArtConfig config;
    config.origin = {10, 64, -7};
    const auto plan = gla::make_mapart_plan(image, hotbar, config);
    require(plan.placements.size() == 1, "expected one placement");
    const auto& p = plan.placements.front();
    require(p.target.x == 10 && p.target.y == 64 && p.target.z == -7,
            "first map-art target must equal the supplied origin exactly");
    require(p.hotbar_slot == 2, "hotbar slot was not preserved");
}
void test_rotation_and_transparency() {
    gla::Image image{2, 1, {{255, 0, 0, 255}, {0, 0, 255, 0}}};
    std::vector<gla::HotbarBlock> hotbar{{"minecraft:red_concrete", 0, {255, 0, 0}, 1}};
    gla::MapArtConfig config;
    config.origin = {5, 70, 8};
    config.quarter_turns = 1;
    const auto plan = gla::make_mapart_plan(image, hotbar, config);
    require(plan.placements.size() == 1, "transparent pixel should be skipped");
    require(plan.skipped_transparent == 1, "transparent count incorrect");
    require(plan.placements[0].target.x == 5 && plan.placements[0].target.z == 8,
            "first rotated pixel must remain at the origin");
}
void test_stack_capacity() {
    gla::Image image{2, 1, {{255, 0, 0, 255}, {255, 0, 0, 255}}};
    std::vector<gla::HotbarBlock> hotbar{{"minecraft:red_concrete", 4, {255, 0, 0}, 1}};
    const auto plan = gla::make_mapart_plan(image, hotbar, {});
    require(plan.placements.size() == 1, "planner exceeded stack count");
    require(plan.pixels_without_material == 1, "missing material count incorrect");
}
void test_schematic_rotation_scale() {
    std::vector<gla::SchematicBlock> source{{1, 0, 0, "minecraft:stone"}};
    gla::SchematicConfig config;
    config.origin = {20, 40, 60};
    config.player_position = {21, 40, 59};
    config.quarter_turns = 1;
    config.scale = 2;
    const auto plan = gla::make_schematic_plan(source, config);
    require(plan.size() == 8, "scale 2 should expand one block to 8");
    for (const auto& block : plan) {
        require(block.target.x == 20 || block.target.x == 21, "scaled X incorrect");
        require(block.target.y == 40 || block.target.y == 41, "scaled Y incorrect");
        require(block.target.z == 58 || block.target.z == 59, "rotated Z incorrect");
        require(block.block_id == "minecraft:stone", "block ID changed");
    }
}
void test_feet_coordinate_floor() {
    const auto p = gla::block_under_feet(12.99, 65.0, -3.01);
    require(p.x == 12 && p.y == 65 && p.z == -4, "feet conversion failed");
}
}
int main() {
    try {
        test_mapart_origin_has_no_hidden_offset();
        test_rotation_and_transparency();
        test_stack_capacity();
        test_schematic_rotation_scale();
        test_feet_coordinate_floor();
        std::cout << "GLA native build-core tests: 5/5 passed\n";
        return EXIT_SUCCESS;
    } catch (const std::exception& ex) {
        std::cerr << "Test failure: " << ex.what() << '\n';
        return EXIT_FAILURE;
    }
}
