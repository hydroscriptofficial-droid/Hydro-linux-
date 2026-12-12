#include "hydro_core.hpp"
#include <cassert>
#include <iostream>
#include <vector>

int main() {
    hydro::HydroEngine e;
    auto m = e.getMetrics();

    assert(m.version == "0.2.0");
    assert(m.target_fps == 30);
    assert(m.allocated_bytes < 128ULL * 1024ULL * 1024ULL);

    // ตรวจเพดาน 4GB
    assert(e.requestMemory(3800ULL * 1024ULL * 1024ULL) == true);
    assert(e.requestMemory(512ULL * 1024ULL * 1024ULL) == false);

    // ตรวจ Magic Header ของไฟล์ .deb
    std::vector<uint8_t> valid_deb = {'!', '<', 'a', 'r', 'c', 'h', '>', '\n'};
    std::vector<uint8_t> invalid_zip = {'P', 'K', 0x03, 0x04, 0x14, 0x00, 0x00, 0x00};
    assert(e.validateDebArchiveHeader(valid_deb) == true);
    assert(e.validateDebArchiveHeader(invalid_zip) == false);

    std::cout << "[PASS] Hydro Linux v0.2.0 Terminal & DEB Unpacker Core Verified!\n";
    return 0;
}
