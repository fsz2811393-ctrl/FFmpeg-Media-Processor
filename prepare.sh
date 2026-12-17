#!/bin/bash
set -eu
cd "$(dirname "$0")"
m=https://repo.maven.apache.org/maven2
get() { if [ ! -f "$1" ]; then curl -fLSs --retry 2 "$2" -o "$1"; fi; }
get build-tools_r35_linux.zip https://dl.google.com/android/repository/build-tools_r35_linux.zip
get platform-35_r02.zip https://dl.google.com/android/repository/platform-35_r02.zip
get ecj-3.39.0.jar "$m/org/eclipse/jdt/ecj/3.39.0/ecj-3.39.0.jar"
get latest.aar "$m/dev/ffmpegkit-maintained/ffmpeg-kit-full-gpl/8.1.9/ffmpeg-kit-full-gpl-8.1.9.aar"
get smart.jar "$m/com/arthenica/smart-exception-java/0.2.1/smart-exception-java-0.2.1.jar"
get common.jar "$m/com/arthenica/smart-exception-common/0.2.1/smart-exception-common-0.2.1.jar"
sha256sum -c deps.sha256
unzip -qo build-tools_r35_linux.zip
unzip -qo platform-35_r02.zip '*/android.jar'
unzip -qo latest.aar -d lib
bash app/build.sh
