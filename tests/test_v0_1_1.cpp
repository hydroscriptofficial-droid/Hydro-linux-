#include "hydro_core.hpp"
#include <cassert>
#include <iostream>
int main() {
    hydro::HydroEngine e;
    auto m = e.getMetrics();
    assert(!m.status.empty());
    assert(e.requestMemory(3800ULL * 1024ULL * 1024ULL) == true);
    assert(e.requestMemory(512ULL * 1024ULL * 1024ULL) == false);
    std::cout << "[PASS] v0.1.1 UI & Memory Ceiling verified\n";
    return 0;
}
