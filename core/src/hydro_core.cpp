#include "hydro_core.hpp"
namespace hydro {
HydroEngine::HydroEngine() : used_bytes_(78ULL * 1024ULL * 1024ULL), target_fps_(30) {}
bool HydroEngine::requestMemory(uint64_t bytes) {
    if (used_bytes_ + bytes > MAX_RAM_BYTES) return false;
    used_bytes_ += bytes; return true;
}
void HydroEngine::releaseMemory(uint64_t bytes) {
    used_bytes_ = (bytes >= used_bytes_) ? (54ULL * 1024ULL * 1024ULL) : (used_bytes_ - bytes);
}
void HydroEngine::setTargetFps(int fps) { if (fps >= 15 && fps <= 120) target_fps_ = fps; }
SystemMetrics HydroEngine::getMetrics() const {
    return SystemMetrics{used_bytes_, MAX_RAM_BYTES, target_fps_, "0.1.8", "Hydro Linux v0.1.8 Documented Release"};
}
}
