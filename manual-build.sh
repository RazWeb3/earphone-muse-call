#!/bin/sh
# Gradle daemonが使えない環境向けの手動ビルド（aapt2/javac/d8/apksigner）。
# 前提: JAVA_HOME, ANDROID_HOME が設定済み。junit jarは tools/junit/ に置く。
set -eu
cd "$(dirname "$0")"
export PATH="$JAVA_HOME/bin:$PATH"
BT="$ANDROID_HOME/build-tools/36.0.0"
AJAR="$ANDROID_HOME/platforms/android-36/android.jar"
OUT="app/build/manual"
rm -rf "$OUT"
mkdir -p "$OUT/res" "$OUT/gen" "$OUT/classes" "$OUT/dex" "$OUT/test-classes"

# 単体テスト
"$JAVA_HOME/bin/javac" -encoding UTF-8 -cp "$AJAR:tools/junit/junit-4.13.2.jar:tools/junit/hamcrest-core-1.3.jar" -d "$OUT/test-classes" \
  app/src/main/java/jp/convly/earphonemuse/IntentSpec.java \
  app/src/main/java/jp/convly/earphonemuse/CallButtonMatcher.java \
  app/src/main/java/jp/convly/earphonemuse/RelayState.java \
  app/src/main/java/jp/convly/earphonemuse/RelayPrefs.java \
  app/src/test/java/jp/convly/earphonemuse/IntentSpecTest.java \
  app/src/test/java/jp/convly/earphonemuse/CallButtonMatcherTest.java \
  app/src/test/java/jp/convly/earphonemuse/RelayPrefsTest.java
"$JAVA_HOME/bin/java" -cp "$OUT/test-classes:tools/junit/junit-4.13.2.jar:tools/junit/hamcrest-core-1.3.jar" \
  org.junit.runner.JUnitCore jp.convly.earphonemuse.IntentSpecTest jp.convly.earphonemuse.CallButtonMatcherTest jp.convly.earphonemuse.RelayPrefsTest

# リソース（手動リンク用にpackage属性入りのmanifestを生成。AGPビルドでは不要）
sed 's|<manifest xmlns:android=|<manifest package="jp.convly.earphonemuse" android:versionCode="11" android:versionName="1.0.1" xmlns:android=|' \
  app/src/main/AndroidManifest.xml > "$OUT/AndroidManifest.xml"
"$BT/aapt2" compile --dir app/src/main/res -o "$OUT/res/res.zip"
"$BT/aapt2" link -o "$OUT/app-unsigned.apk" -I "$AJAR" \
  --manifest "$OUT/AndroidManifest.xml" \
  --java "$OUT/gen" --min-sdk-version 26 --target-sdk-version 36 \
  "$OUT/res/res.zip"

# コンパイル + dex
find app/src/main/java "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
"$JAVA_HOME/bin/javac" -encoding UTF-8 -source 17 -target 17 -cp "$AJAR" -d "$OUT/classes" @"$OUT/sources.txt"
"$BT/d8" --lib "$AJAR" --min-api 26 --output "$OUT/dex" $(find "$OUT/classes" -name '*.class')
cd "$OUT/dex" && zip -q ../app-unsigned.apk classes.dex && cd - >/dev/null

# 署名（デバッグ鍵）
if [ ! -f tools/debug.keystore ]; then
  "$JAVA_HOME/bin/keytool" -genkeypair -keystore tools/debug.keystore -storepass android \
    -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Android Debug,O=Android,C=US" >/dev/null 2>&1
fi
"$BT/zipalign" -f 4 "$OUT/app-unsigned.apk" "$OUT/app-aligned.apk"
"$BT/apksigner" sign --ks tools/debug.keystore --ks-pass pass:android \
  --out "$OUT/muse-assist-relay-probe.apk" "$OUT/app-aligned.apk"
"$BT/apksigner" verify "$OUT/muse-assist-relay-probe.apk"
"$BT/aapt2" dump badging "$OUT/muse-assist-relay-probe.apk" | head -5
echo "APK: $OUT/muse-assist-relay-probe.apk"
