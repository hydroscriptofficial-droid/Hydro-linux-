#include "hydro_core.hpp"
#include <cassert>
#include <iostream>

int main() {
    hydro::HydroEngine engine;
    auto m = engine.getMetrics();

    // ตรวจเวอร์ชัน 0.1.1 และ RAM พื้นฐานของ Glass UI
    assert(m.version == "0.1.1");
    assert(m.status == "Hydro Glass UI Active");
    assert(m.allocated_bytes < 128ULL * 1024ULL * 1024ULL);

    // ตรวจเพดาน 4GB
    assert(engine.requestMemory(3800ULL * 1024ULL * 1024ULL) == true);
    assert(engine.requestMemory(512ULL * 1024ULL * 1024ULL) == false);

    std::cout << "[PASS] Hydro Linux v0.1.1 UI & Memory Guard Verification Passed!\n";
    return 0;
}
