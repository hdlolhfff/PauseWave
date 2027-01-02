#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "$0")"

targets=("$@")
if (( $# == 0 )); then
    while IFS= read -r version; do
        targets+=("$version")
    done < <(awk -F= '/^[0-9]+\./ {print $1}' versions.properties)
fi

for version in "${targets[@]}"; do
    if [[ $version == 1.21.11 || $version != 1.* ]]; then
        JAVA_HOME="${PAUSEWAVE_JDK25:-${JAVA_HOME:-}}" ./gradlew --no-daemon build "-PminecraftVersion=$version"
    else
        JAVA_HOME="${PAUSEWAVE_JDK21:-${JAVA_HOME:-}}" ./legacy/gradlew -p legacy --no-daemon build "-PminecraftVersion=$version"
    fi
done
