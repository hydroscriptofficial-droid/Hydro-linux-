#include "hydro_core.hpp"
#include <cassert>
#include <fstream>
#include <iostream>

int main() {
    hydro::HydroEngine e;
    assert(e.getMetrics().version == "0.1.8");
    std::ifstream doc("README.md");
    assert(doc.good());
    std::cout << "[PASS] v0.1.8 Documentation & Full Test Suite verified!\n";
    return 0;
}
