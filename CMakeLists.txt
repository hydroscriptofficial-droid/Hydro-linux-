cmake_minimum_required(VERSION 3.16)
project(HydroLinux VERSION 0.2.1 LANGUAGES CXX)
set(CMAKE_CXX_STANDARD 20)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

add_library(hydro_core STATIC core/src/hydro_core.cpp)
target_include_directories(hydro_core PUBLIC core/include)

enable_testing()
foreach(V 0_1_0 0_1_1 0_1_2 0_1_3 0_1_4 0_1_5 0_1_6 0_1_7 0_1_8 0_2_0 0_2_1)
    add_executable(test_v${V} tests/test_v${V}.cpp)
    target_link_libraries(test_v${V} PRIVATE hydro_core)
    add_test(NAME HydroV${V}Test COMMAND test_v${V} WORKING_DIRECTORY ${CMAKE_SOURCE_DIR})
endforeach()
