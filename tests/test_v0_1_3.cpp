#include "hydro_core.hpp"
#include <cassert>
#include <iostream>
int main() {
    hydro::HydroEngine e;
    assert(e.requestMemory(64ULL * 1024ULL * 1024ULL) == true);
    e.releaseMemory(64ULL * 1024ULL * 1024ULL);
    assert(e.getMetrics().allocated_bytes <= hydro::MAX_RAM_BYTES);
    std::cout << "[PASS] v0.1.3 Window allocation verified\n";
    return 0;
}
