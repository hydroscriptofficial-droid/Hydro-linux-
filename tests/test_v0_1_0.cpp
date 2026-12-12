#include "hydro_core.hpp"
#include <cassert>
#include <iostream>

int main() {
    hydro::HydroEngine engine;
    auto m = engine.getMetrics();

    // 1. ตรวจเวอร์ชันและ RAM เริ่มต้นต้องน้อยๆ (ไม่เกิน 128MB)
    assert(m.version == "0.1.0");
    assert(m.allocated_bytes < 128ULL * 1024ULL * 1024ULL);

    // 2. ตรวจเพดาน 4GB: ขอเพิ่ม 3.5GB ต้องผ่าน
    assert(engine.requestMemory(3500ULL * 1024ULL * 1024ULL) == true);

    // 3. ขอเพิ่มอีก 1GB (รวมเกิน 4GB) ต้องถูกบล็อกทันที
    assert(engine.requestMemory(1024ULL * 1024ULL * 1024ULL) == false);

    std::cout << "[PASS] Hydro Linux v0.1.0 Termux Verification Passed!\n";
    return 0;
}
