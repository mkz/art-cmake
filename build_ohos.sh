#!/bin/bash
#
# Build script for standalone dalvikvm and libart.so (targeting OpenHarmony)
#
# Usage:
#   ./build_ohos.sh              # Release build
#   ./build_ohos.sh debug        # Debug build
#   ./build_ohos.sh clean        # Clean build directory
#
# Requirements:
#   - Clang/LLVM (the ART codebase requires Clang)
#   - CMake 3.16 or later
#   - zlib development headers
#   - Optional: lz4, lzma for compression support
#
# On Fedora/RHEL:
#   sudo dnf install clang cmake zlib-devel lz4-devel xz-devel
#
# On Ubuntu/Debian:
#   sudo apt install clang cmake zlib1g-dev liblz4-dev liblzma-dev

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BUILD_DIR="${SCRIPT_DIR}/build_ohos"
BUILD_TYPE="Release"
OHOS_TOOLCHAIN_CMAKE="/opt/ohos-sdk/sdk/default/openharmony/native/build/cmake/ohos.toolchain.cmake"

# Parse arguments
case "$1" in
    debug)
        BUILD_TYPE="Debug"
        ;;
    clean)
        echo "Cleaning build directory..."
        rm -rf "${BUILD_DIR}"
        exit 0
        ;;
    help|--help|-h)
        echo "Usage: $0 [debug|clean|help]"
        echo ""
        echo "  (no args)  - Build release version"
        echo "  debug      - Build debug version"
        echo "  clean      - Remove build directory"
        echo "  help       - Show this message"
        exit 0
        ;;
esac

# Check for Clang
if ! command -v clang++ &> /dev/null; then
    echo "Error: clang++ not found. The ART codebase requires Clang to build."
    echo "Please install Clang/LLVM and try again."
    exit 1
fi

# Create build directory
mkdir -p "${BUILD_DIR}"
cd "${BUILD_DIR}"

# Configure with CMake using Clang
echo "Configuring with CMake (${BUILD_TYPE})..."
cmake "${SCRIPT_DIR}" \
    -DCMAKE_TOOLCHAIN_FILE="${OHOS_TOOLCHAIN_CMAKE}" \
    -DOHOS_ARCH=x86_64
#    -DCMAKE_BUILD_TYPE="${BUILD_TYPE}" \
#    -DCMAKE_C_COMPILER=clang \
#    -DCMAKE_CXX_COMPILER=clang++ \
#    -DCMAKE_EXPORT_COMPILE_COMMANDS=ON

# Build
echo "Building..."
NPROC=$(nproc 2>/dev/null || sysctl -n hw.ncpu 2>/dev/null || echo 4)
cmake --build . --parallel "${NPROC}"

echo ""
echo "Build complete!"
echo ""
echo "Output files:"
echo "  Binary:  ${BUILD_DIR}/bin/dalvikvm64"
echo "  Runtime: ${BUILD_DIR}/lib/libart.so"
echo ""
echo "To run dalvikvm:"
echo "  export LD_LIBRARY_PATH=${BUILD_DIR}/lib:\$LD_LIBRARY_PATH"
echo "  ${BUILD_DIR}/bin/dalvikvm64 -help"
echo ""
