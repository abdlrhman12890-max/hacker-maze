#!/usr/bin/env bash
# HackerMaze - one-file start for macOS and Linux.
#
# The game is JavaFX, so it needs a JDK that includes JavaFX. If this folder
# has no such JDK yet, this script downloads one (about 330 MB, once) into
# ./jdk, compiles the sources into ./out and starts the game. Nothing is
# installed system-wide and no admin rights are needed.
set -u
cd "$(dirname "$0")"

JDK_LINUX_URL="https://github.com/bell-sw/Liberica/releases/download/21.0.13+11/bellsoft-jdk21.0.13+11-linux-amd64-full.tar.gz"
JDK_MAC_URL="https://github.com/bell-sw/Liberica/releases/download/21.0.13+11/bellsoft-jdk21.0.13+11-macos-aarch64-full.tar.gz"
JDKROOT="$PWD/jdk"

find_jdk() {
    for d in "$JDKROOT"/*/; do
        [ -x "${d}bin/javac" ] || continue
        if "${d}bin/java" --list-modules 2>/dev/null | grep -q javafx.controls; then
            echo "${d%/}"
            return 0
        fi
    done
    return 1
}

JDK="$(find_jdk || true)"

if [ -z "${JDK}" ]; then
    echo "[1/3] No JDK with JavaFX in this folder yet. Downloading one (about 330 MB, once)..."
    mkdir -p "$JDKROOT"
    case "$(uname -s)" in
        Darwin) URL="$JDK_MAC_URL" ;;
        *)      URL="$JDK_LINUX_URL" ;;
    esac
    if command -v curl >/dev/null 2>&1; then
        curl -L --fail -o "$JDKROOT/jdk.tar.gz" "$URL" || { echo "Download failed. Check the internet connection and run this again."; exit 1; }
    else
        wget -O "$JDKROOT/jdk.tar.gz" "$URL" || { echo "Download failed. Check the internet connection and run this again."; exit 1; }
    fi
    echo "[2/3] Unpacking Java..."
    tar xzf "$JDKROOT/jdk.tar.gz" -C "$JDKROOT" || { echo "Could not unpack the download."; exit 1; }
    rm -f "$JDKROOT/jdk.tar.gz"
    JDK="$(find_jdk || true)"
    [ -n "${JDK}" ] || { echo "The downloaded JDK does not contain JavaFX. Delete ./jdk and run this again."; exit 1; }
else
    echo "[1/3] Java with JavaFX is already here, no download needed."
    echo "[2/3] Nothing to unpack."
fi

echo "[3/3] Compiling the game..."
rm -rf out
"$JDK/bin/javac" -encoding UTF-8 -d out src/*.java || { echo "Compilation failed (see the messages above)."; exit 1; }

echo "Starting HackerMaze..."
exec "$JDK/bin/java" -cp out MainApp
