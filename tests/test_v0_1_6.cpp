#include "hydro_core.hpp"
#include <cassert>
#include <iostream>
int main() {
    hydro::HydroEngine e;
    assert(e.getMetrics().target_fps == 30);
    std::cout << "[PASS] v0.1.6 Default 30 FPS lock verified\n";
    return 0;
}
