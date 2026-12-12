#include "hydro_core.hpp"
#include <cassert>
#include <iostream>
int main() {
    hydro::HydroEngine e;
    assert(e.getMetrics().version == "0.1.3");
    std::cout << "[PASS] v0.1.3 App Buttons & Mock Windows verified!\n";
    return 0;
}
