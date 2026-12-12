#include "hydro_core.hpp"
#include <cassert>
#include <iostream>
#include <vector>
int main() {
    hydro::HydroEngine e;
    std::vector<uint8_t> valid_deb = {'!', '<', 'a', 'r', 'c', 'h', '>', '\n'};
    std::vector<uint8_t> invalid_zip = {'P', 'K', 0x03, 0x04, 0x14, 0x00, 0x00, 0x00};
    assert(e.validateDebArchiveHeader(valid_deb) == true);
    assert(e.validateDebArchiveHeader(invalid_zip) == false);
    std::cout << "[PASS] v0.2.0 DEB archive validator verified\n";
    return 0;
}
