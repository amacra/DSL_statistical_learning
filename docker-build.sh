#!/bin/bash
# Build the DSL project Docker image.
# Uses a temporary Docker config to avoid credential helper issues on some systems.
# No need to edit ~/.docker/config.json.
set -e
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BUILD_CONFIG="$(mktemp -d)"
echo '{}' > "$BUILD_CONFIG/config.json"
export DOCKER_CONFIG="$BUILD_CONFIG"
cd "$SCRIPT_DIR"
docker build -t dsl-project .
rm -rf "$BUILD_CONFIG"
