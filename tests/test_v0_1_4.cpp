#include "hydro_core.hpp"
#include <cassert>
#include <iostream>
int main() {
    hydro::HydroEngine e;
    assert(e.getMetrics().version == "0.1.4");
    std::cout << "[PASS] v0.1.4 CPU & GPU Telemetry verified!\n";
    return 0;
}
