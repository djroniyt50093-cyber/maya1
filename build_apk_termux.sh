#!/usr/bin/env bash
set -e
echo "=== MAYA v2.1 Termux Local APK Builder ==="

# 1. Check required tools
for bin in java zipalign apksigner; do
  if ! command -v "$bin" >/dev/null 2>&1; then
    echo "Missing tool: $bin"
    echo "Run first: pkg update -y && pkg install -y openjdk-17 android-tools aapt2 dx ecj"
    exit 1
  fi
done

ANDROID_JAR="$PREFIX/share/android/android.jar"
if [ ! -f "$ANDROID_JAR" ]; then
  ANDROID_JAR=$(find "$PREFIX" -name "android.jar" 2>/dev/null | head -n 1 || true)
fi
if [ -z "$ANDROID_JAR" ] || [ ! -f "$ANDROID_JAR" ]; then
  echo "android.jar not found in Termux PREFIX."
  echo "Tip: Use GitHub Actions (.github/workflows/build-apk.yml) for guaranteed Gradle APK build."
  exit 1
fi

SRC_DIR="$HOME/maya/android/app/src/main"
BUILD_DIR="$HOME/maya_apk_build"
rm -rf "$BUILD_DIR"
mkdir -p "$BUILD_DIR/gen" "$BUILD_DIR/obj" "$BUILD_DIR/dex" "$BUILD_DIR/apk"

echo "[1/5] Compiling resources with aapt2..."
aapt2 compile --dir "$SRC_DIR/res" -o "$BUILD_DIR/compiled_res.zip"
aapt2 link -o "$BUILD_DIR/base.apk"   -I "$ANDROID_JAR"   --manifest "$SRC_DIR/AndroidManifest.xml"   --java "$BUILD_DIR/gen"   "$BUILD_DIR/compiled_res.zip"

echo "[2/5] Compiling Java sources..."
mkdir -p "$BUILD_DIR/classes"
JAVA_FILES=$(find "$SRC_DIR/java" "$BUILD_DIR/gen" -name "*.java")
javac -source 17 -target 17 -cp "$ANDROID_JAR" -d "$BUILD_DIR/classes" $JAVA_FILES

echo "[3/5] Converting to DEX with d8..."
d8 --lib "$ANDROID_JAR" --output "$BUILD_DIR/dex" $(find "$BUILD_DIR/classes" -name "*.class")

echo "[4/5] Packaging APK..."
cp "$BUILD_DIR/base.apk" "$BUILD_DIR/unsigned.apk"
cd "$BUILD_DIR/dex" && zip -uj "$BUILD_DIR/unsigned.apk" classes.dex

echo "[5/5] Aligning & Signing APK..."
if [ ! -f "$HOME/maya/maya-debug.keystore" ]; then
  keytool -genkeypair -v     -keystore "$HOME/maya/maya-debug.keystore"     -storepass android -keypass android     -alias maya -keyalg RSA -keysize 2048 -validity 10000     -dname "CN=MayaAI,OU=Mobile,O=Rony,L=BD,S=BD,C=BD"
fi

zipalign -f -p 4 "$BUILD_DIR/unsigned.apk" "$BUILD_DIR/aligned.apk"
apksigner sign --ks "$HOME/maya/maya-debug.keystore"   --ks-pass pass:android --key-pass pass:android   --out "$BUILD_DIR/Maya-v2.1.apk" "$BUILD_DIR/aligned.apk"

mkdir -p "$HOME/storage/downloads"
cp -f "$BUILD_DIR/Maya-v2.1.apk" "$HOME/storage/downloads/Maya-v2.1.apk"
echo "DONE! Saved to Download/Maya-v2.1.apk"
