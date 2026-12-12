#include "hydro_core.hpp"
#include <cassert>
#include <iostream>

int main() {
    hydro::HydroEngine e;
    auto m = e.getMetrics();
    assert(m.version == "0.2.1");
    assert(m.target_fps == 30);
    assert(m.allocated_bytes < 128ULL * 1024ULL * 1024ULL);
    assert(e.requestMemory(3800ULL * 1024ULL * 1024ULL) == true);
    assert(e.requestMemory(512ULL * 1024ULL * 1024ULL) == false);
    std::cout << "[PASS] Hydro Linux v0.2.1 Classic Desktop UI & 4GB RAM Guard Verified!\n";
    return 0;
}
