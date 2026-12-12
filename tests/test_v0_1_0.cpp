#include "hydro_core.hpp"
#include <cassert>
#include <iostream>
int main() {
    hydro::HydroEngine e;
    auto m = e.getMetrics();
    assert(!m.version.empty());
    assert(m.allocated_bytes < 128ULL * 1024ULL * 1024ULL);
    assert(e.requestMemory(3500ULL * 1024ULL * 1024ULL) == true);
    assert(e.requestMemory(1024ULL * 1024ULL * 1024ULL) == false);
    std::cout << "[PASS] v0.1.0 RAM Guard verified\n";
    return 0;
}
