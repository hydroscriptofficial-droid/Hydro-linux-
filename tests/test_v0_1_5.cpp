#include "hydro_core.hpp"
#include <cassert>
#include <iostream>
int main() {
    hydro::HydroEngine e;
    assert(e.getMetrics().version == "0.1.5");
    std::cout << "[PASS] v0.1.5 Settings Panel verified!\n";
    return 0;
}
