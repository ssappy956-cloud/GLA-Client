cmake_minimum_required(VERSION 3.22)
project(gla_client_mod LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 20)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)
set(CMAKE_POSITION_INDEPENDENT_CODE ON)

if(NOT ANDROID)
    message(FATAL_ERROR "GLA native module must be built with the Android NDK.")
endif()

if(NOT ANDROID_ABI STREQUAL "arm64-v8a")
    message(FATAL_ERROR "GLA native module currently supports arm64-v8a only.")
endif()

set(SWEETLOADER_ANDROID_ROOT
    "${CMAKE_CURRENT_LIST_DIR}/../host/caramelclient/app/src/main/cpp/sweetloader"
    CACHE PATH "Path to the SweetLoader native SDK checkout")

if(NOT EXISTS "${SWEETLOADER_ANDROID_ROOT}/CMakeLists.txt" OR
   NOT EXISTS "${SWEETLOADER_ANDROID_ROOT}/include/pl/Mod.hpp")
    message(FATAL_ERROR
        "SweetLoader was not found. Run: git submodule update --init --recursive. "
        "Expected headers under: ${SWEETLOADER_ANDROID_ROOT}/include/pl")
endif()

add_subdirectory("${SWEETLOADER_ANDROID_ROOT}"
                 "${CMAKE_CURRENT_BINARY_DIR}/sweetloader")

add_library(gla_client_mod SHARED
    src/GlaClientMod.cpp
    ../native-core/src/build_core.cpp
)

target_include_directories(gla_client_mod PRIVATE
    "${CMAKE_CURRENT_LIST_DIR}/include"
    "${CMAKE_CURRENT_LIST_DIR}/../native-core/include"
    "${SWEETLOADER_ANDROID_ROOT}/include"
)

target_compile_options(gla_client_mod PRIVATE
    -Wall -Wextra -Wpedantic
    -fvisibility=hidden
    -fvisibility-inlines-hidden
)

target_link_libraries(gla_client_mod PRIVATE sweetloader)

find_library(GLA_ANDROID_LOG_LIB log)
if(GLA_ANDROID_LOG_LIB)
    target_link_libraries(gla_client_mod PRIVATE "${GLA_ANDROID_LOG_LIB}")
endif()

set_target_properties(gla_client_mod PROPERTIES
    OUTPUT_NAME "gla_client_mod"
    LIBRARY_OUTPUT_DIRECTORY "${CMAKE_BINARY_DIR}/out/${ANDROID_ABI}"
)
