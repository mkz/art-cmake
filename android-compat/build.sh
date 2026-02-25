#!/usr/bin/env bash
# build.sh — compile android-compat + testapp to .class files and optionally DEX.
#
# Usage:
#   ./build.sh            # compile to .class only (no d8 required)
#   ./build.sh dex        # also convert to DEX with d8
#   ./build.sh run        # compile to DEX then run with the host dalvikvm64
#   ./build.sh clean      # remove build/ directory
#
# Prerequisites:
#   javac (JDK 11+)
#   d8    (Android build-tools, only needed for 'dex' and 'run' targets)
#   dalvikvm64 + libart.so (only needed for 'run' target)
#
# Installing d8 (quickest):
#   Option A — Android command-line tools:
#     Download https://developer.android.com/studio#command-line-tools-only
#     Unzip, then: cmdline-tools/bin/sdkmanager --sdk_root=$HOME/android-sdk "build-tools;35.0.0"
#     export PATH="$HOME/android-sdk/build-tools/35.0.0:$PATH"
#
#   Option B — Extract from a local Android Studio / SDK installation:
#     export PATH="$HOME/Android/Sdk/build-tools/<version>:$PATH"

set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

BUILD_DIR="$SCRIPT_DIR/build"
CLASSES_DIR="$BUILD_DIR/classes"
COMPAT_SRC="$SCRIPT_DIR/src"
APP_SRC="$SCRIPT_DIR/testapp"

# Host dalvikvm64 defaults (override with env vars if needed)
ART_BIN="${ART_BIN:-$SCRIPT_DIR/../build/bin/dalvikvm64}"
ART_LIB="${ART_LIB:-$SCRIPT_DIR/../build/lib}"

TARGET="${1:-classes}"

# -----------------------------------------------------------------------
# Locate d8 — check PATH first, then common SDK install locations.
# -----------------------------------------------------------------------
find_d8() {
    if command -v d8 &>/dev/null; then
        echo "d8"
        return 0
    fi

    # Common SDK locations
    local candidates=(
        "$HOME/Android/Sdk/build-tools"
        "$HOME/android-sdk/build-tools"
        "/opt/android-sdk/build-tools"
        "/usr/local/android-sdk/build-tools"
    )
    for base in "${candidates[@]}"; do
        if [[ -d "$base" ]]; then
            # Pick the highest version directory
            local d8path
            d8path=$(find "$base" -maxdepth 2 -name "d8" -type f 2>/dev/null | sort -V | tail -1)
            if [[ -n "$d8path" ]]; then
                echo "$d8path"
                return 0
            fi
        fi
    done

    return 1
}

# -----------------------------------------------------------------------
clean() {
    echo "Cleaning $BUILD_DIR"
    rm -rf "$BUILD_DIR"
}

# -----------------------------------------------------------------------
compile_classes() {
    mkdir -p "$CLASSES_DIR"

    echo "==> Compiling android-compat framework sources..."
    mapfile -t FRAMEWORK_SOURCES < <(find "$COMPAT_SRC" -name "*.java" | sort)
    javac --release 8 \
          -d "$CLASSES_DIR" \
          "${FRAMEWORK_SOURCES[@]}"

    echo "==> Compiling testapp sources..."
    mapfile -t APP_SOURCES < <(find "$APP_SRC" -name "*.java" | sort)
    javac --release 8 \
          -cp "$CLASSES_DIR" \
          -d "$CLASSES_DIR" \
          "${APP_SOURCES[@]}"

    echo "Classes written to $CLASSES_DIR"
}

# -----------------------------------------------------------------------
make_dex() {
    compile_classes

    local D8
    if ! D8=$(find_d8); then
        echo "" >&2
        echo "ERROR: 'd8' not found." >&2
        echo "" >&2
        echo "Install Android build-tools and add to PATH, for example:" >&2
        echo "  # Download command-line tools from https://developer.android.com/studio#command-line-tools-only" >&2
        echo "  unzip commandlinetools-linux-*.zip -d \$HOME/android-sdk/cmdline-tools/latest" >&2
        echo "  \$HOME/android-sdk/cmdline-tools/latest/bin/sdkmanager --sdk_root=\$HOME/android-sdk \"build-tools;35.0.0\"" >&2
        echo "  export PATH=\"\$HOME/android-sdk/build-tools/35.0.0:\$PATH\"" >&2
        echo "" >&2
        exit 1
    fi

    echo "==> Converting to DEX with d8 ($D8)..."
    mkdir -p "$BUILD_DIR"
    mapfile -t CLASS_FILES < <(find "$CLASSES_DIR" -name "*.class" | sort)
    "$D8" --release \
          --min-api 26 \
          --output "$BUILD_DIR" \
          "${CLASS_FILES[@]}"

    echo "DEX written to $BUILD_DIR/classes.dex"
}

# -----------------------------------------------------------------------
run_app() {
    make_dex

    if [[ ! -x "$ART_BIN" ]]; then
        echo "ERROR: dalvikvm64 not found at $ART_BIN" >&2
        echo "  Build the CMake project first: cd cmake && ./build.sh" >&2
        exit 1
    fi

    echo "==> Running MainActivity on host ART..."
    LD_LIBRARY_PATH="$ART_LIB" \
    "$ART_BIN" \
        -Xbootclasspath:"$BUILD_DIR/classes.dex" \
        -cp "$BUILD_DIR/classes.dex" \
        android.app.ActivityThread \
        com.example.hello.MainActivity
}

# -----------------------------------------------------------------------
case "$TARGET" in
    clean)          clean ;;
    classes)        compile_classes ;;
    dex)            make_dex ;;
    run)            run_app ;;
    *)
        echo "Unknown target: $TARGET"
        echo "Usage: $0 [clean|classes|dex|run]"
        exit 1
        ;;
esac
