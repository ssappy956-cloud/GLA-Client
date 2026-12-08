# GLA Native Build Core — first implementation slice

Portable C++ construction logic, separated from the Minecraft-specific runtime.

Included:
- AutoMapArt image-to-block planning from RGBA pixels and supplied hotbar stacks.
- Exact origin semantics: pixel 0 maps to the exact origin supplied by the game adapter. There is no hidden forward or vertical offset.
- Stack limits, transparent-pixel skipping, nearest-colour selection, material counts, and 90-degree rotations.
- Schematic coordinate transformation, rotation, scaling, and nearest-player ordering.
- Feet-coordinate conversion and five unit tests.

Boundary: this library plans placements. It does not yet read Minecraft's live world/inventory or send block placements. That requires a separate, supported game-runtime adapter. This portable core intentionally contains no game-memory hooks, packet tampering, or anti-cheat bypass.

Build/test with CMake 3.20+ and a C++17 compiler:
- Configure: cmake -S . -B build -DGLA_BUILD_TESTS=ON
- Build: cmake --build build --config Release
- Test: ctest --test-dir build --output-on-failure
