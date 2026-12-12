#pragma once
#include <cstdint>
#include <string>
#include <vector>

namespace hydro {

constexpr uint64_t MAX_RAM_BYTES = 4ULL * 1024ULL * 1024ULL * 1024ULL; // 4GB Hard Cap

struct SystemMetrics {
    uint64_t allocated_bytes;
    uint64_t max_ram_bytes;
    int target_fps;
    std::string version;
    std::string status;
};

class HydroEngine {
public:
    HydroEngine();
    bool requestMemory(uint64_t bytes);
    void releaseMemory(uint64_t bytes);
    void setTargetFps(int fps);
    bool validateDebArchiveHeader(const std::vector<uint8_t>& header) const;
    SystemMetrics getMetrics() const;

private:
    uint64_t used_bytes_;
    int target_fps_;
};

} // namespace hydro
