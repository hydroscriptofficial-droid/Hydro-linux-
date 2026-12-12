#include "hydro_core.hpp"
#include <cassert>
#include <iostream>
int main() {
    hydro::HydroEngine e;
    e.setTargetFps(15);
    assert(e.getMetrics().target_fps == 15);
    e.setTargetFps(5); // ค่าต่ำกว่าเกณฑ์ต้องไม่เปลี่ยน
    assert(e.getMetrics().target_fps == 15);
    std::cout << "[PASS] v0.1.5 Settings bounds verified\n";
    return 0;
}
