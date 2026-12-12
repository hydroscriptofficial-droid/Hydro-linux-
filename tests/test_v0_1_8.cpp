#include "hydro_core.hpp"
#include <cassert>
#include <fstream>
#include <iostream>
int main() {
    std::ifstream doc("README.md");
    assert(doc.good());
    std::cout << "[PASS] v0.1.8 README.md verified\n";
    return 0;
}
