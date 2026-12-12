#include "hydro_core.hpp"
#include <cassert>
#include <cstring>
#include <iostream>
bool isValidDebHeader(const char* header8) {
    return std::strncmp(header8, "!<arch>\n", 8) == 0;
}
int main() {
    assert(isValidDebHeader("!<arch>\n") == true);
    assert(isValidDebHeader("PK\x03\x04\x14\x00\x00\x00") == false);
    std::cout << "[PASS] v0.1.7 .deb header check verified\n";
    return 0;
}
