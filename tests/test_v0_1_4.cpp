#include "hydro_core.hpp"
#include <cassert>
#include <iostream>
int main() {
    hydro::HydroEngine e;
    auto m = e.getMetrics();
    assert(m.allocated_bytes > 0 && m.max_ram_bytes == hydro::MAX_RAM_BYTES);
    std::cout << "[PASS] v0.1.4 Telemetry metrics verified\n";
    return 0;
}
