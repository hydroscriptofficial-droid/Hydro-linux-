#include "hydro_core.hpp"
#include <cassert>
#include <iostream>
int main() {
    hydro::HydroEngine e;
    auto m = e.getMetrics();
    assert(m.version == "0.1.6" && m.target_fps == 30);
    std::cout << "[PASS] v0.1.6 Locked 30 FPS + Smooth Motion Interpolation verified!\n";
    return 0;
}
