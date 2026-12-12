#include "hydro_core.hpp"
#include <cassert>
#include <iostream>
int main() {
    hydro::HydroEngine e;
    e.setTargetFps(40);
    assert(e.getMetrics().target_fps == 40);
    std::cout << "[PASS] v0.1.2 40 FPS mode verified\n";
    return 0;
}
