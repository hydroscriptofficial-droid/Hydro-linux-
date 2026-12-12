#include "hydro_core.hpp"
#include <cstring>

namespace hydro {

HydroEngine::HydroEngine()
    : used_bytes_(92ULL * 1024ULL * 1024ULL), // ~92MB รวม Classic Desktop Compositor & VFS
      target_fps_(30) {}

bool HydroEngine::requestMemory(uint64_t bytes) {
    if (used_bytes_ + bytes > MAX_RAM_BYTES) return false;
    used_bytes_ += bytes;
    return true;
}

void HydroEngine::releaseMemory(uint64_t bytes) {
    used_bytes_ = (bytes >= used_bytes_) ? (64ULL * 1024ULL * 1024ULL) : (used_bytes_ - bytes);
}

void HydroEngine::setTargetFps(int fps) {
    if (fps >= 15 && fps <= 120) target_fps_ = fps;
}

bool HydroEngine::validateDebArchiveHeader(const std::vector<uint8_t>& header) const {
    if (header.size() < 8) return false;
    return std::memcmp(header.data(), "!<arch>\n", 8) == 0;
}

SystemMetrics HydroEngine::getMetrics() const {
    return SystemMetrics{
        used_bytes_,
        MAX_RAM_BYTES,
        target_fps_,
        "0.2.1",
        "Hydro Linux v0.2.1 Classic Wine/Winlator Desktop UI"
    };
}

} // namespace hydro
