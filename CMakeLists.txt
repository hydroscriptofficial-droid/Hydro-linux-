cmake_minimum_required(VERSION 3.16)
project(HydroLinux VERSION 0.1.1 LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 20)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

add_library(hydro_core STATIC core/src/hydro_core.cpp)
target_include_directories(hydro_core PUBLIC core/include)

enable_testing()
add_executable(test_v0_1_0 tests/test_v0_1_0.cpp)
target_link_libraries(test_v0_1_0 PRIVATE hydro_core)
add_test(NAME HydroV010Test COMMAND test_v0_1_0)

add_executable(test_v0_1_1 tests/test_v0_1_1.cpp)
target_link_libraries(test_v0_1_1 PRIVATE hydro_core)
add_test(NAME HydroV011Test COMMAND test_v0_1_1)
