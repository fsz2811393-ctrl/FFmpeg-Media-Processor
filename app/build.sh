#!/bin/bash
set -eu
cd "$(dirname "$0")"
root="$(cd .. && pwd)"
export TMPDIR="$root" PATH="$root/android-15:$PATH"
sdk="$root/android-35/android.jar"
mkdir -p build/{classes,dex,lib}
aapt2 compile --dir res -o build/res.zip
aapt2 link -I "$sdk" --manifest AndroidManifest.xml -A assets -o build/base.apk build/res.zip
java -Djava.io.tmpdir="$root" -jar "$root"/ecj-3.39.0.jar -proc:none -1.8 -encoding UTF-8 -bootclasspath "$sdk" -classpath "$root/lib/classes.jar:$root/smart.jar:$root/android-15/core-lambda-stubs.jar" -d build/classes *.java
cd build
d8 --lib "$sdk" --min-api 26 --output dex $(find classes -name '*.class') "$root/lib/classes.jar" "$root/smart.jar" "$root/common.jar"
cp -r "$root"/lib/jni/* lib/
cp dex/classes.dex .
zip -q -r base.apk classes.dex lib
zipalign -f -P 16 4 base.apk aligned.apk
if [ ! -e "$root/sign.p12" ]; then
 umask 077
 openssl rand -hex 30 > "$root/pass"
 keytool -genkeypair -keystore "$root/sign.p12" -storepass:file "$root/pass" -alias liteframe -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=LiteFrame Android"
fi
apksigner sign --ks "$root/sign.p12" --ks-pass "file:$root/pass" --out "$root/LiteFrame-1.0.apk" aligned.apk
apksigner verify --verbose "$root/LiteFrame-1.0.apk"
