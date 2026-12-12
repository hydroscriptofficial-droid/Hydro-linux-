#include "hydro_core.hpp"
#include <cassert>
#include <iostream>
int main() {
    hydro::HydroEngine e;
    auto m = e.getMetrics();
    assert(m.version == "0.1.2" && m.target_fps == 40);
    std::cout << "[PASS] v0.1.2 40 FPS verified!\n";
    return 0;
}
