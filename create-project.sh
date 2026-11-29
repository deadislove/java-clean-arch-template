#!/usr/bin/env bash
#
# One-command project generator for java-clean-arch-template.
#
# Wraps the two steps a user would otherwise run by hand (install the
# archetype, then call `mvn archetype:generate` with half a dozen -D flags)
# into a single command. See docs/operations.md for what each argument
# controls and for the raw `mvn archetype:generate` invocation this calls.
#
# Usage:
#   ./create-project.sh <groupId> <artifactId> <package> [outputDir] [version]
#
# Example:
#   ./create-project.sh com.acme order-service com.acme.orderservice ../ 0.1.0-SNAPSHOT
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

ARCHETYPE_GROUP_ID="com.davidskyspace"
ARCHETYPE_ARTIFACT_ID="java-clean-arch-archetype"
ARCHETYPE_VERSION="1.0.0"

if [[ $# -lt 3 || "${1:-}" == "-h" || "${1:-}" == "--help" ]]; then
  cat >&2 <<EOF
Usage: $0 <groupId> <artifactId> <package> [outputDir] [version]

  groupId    Maven groupId for the new project        (e.g. com.acme)
  artifactId Maven artifactId / jar name / app name    (e.g. order-service)
  package    Java base package for the new project     (e.g. com.acme.orderservice)
  outputDir  Where to create <artifactId>/ into         (default: current directory)
  version    Initial Maven version                      (default: 0.1.0-SNAPSHOT)

Example:
  $0 com.acme order-service com.acme.orderservice
EOF
  exit 1
fi

GROUP_ID="$1"
ARTIFACT_ID="$2"
PACKAGE="$3"
OUTPUT_DIR="${4:-.}"
VERSION="${5:-0.1.0-SNAPSHOT}"

echo "==> Installing the archetype into your local Maven repository (idempotent, no network if already cached)..."
mvn -q -f "$SCRIPT_DIR/archetype/pom.xml" install

mkdir -p "$OUTPUT_DIR"

echo "==> Generating ${ARTIFACT_ID} (package ${PACKAGE}) in ${OUTPUT_DIR}..."
(
  cd "$OUTPUT_DIR"
  mvn -q archetype:generate \
    -DarchetypeGroupId="$ARCHETYPE_GROUP_ID" \
    -DarchetypeArtifactId="$ARCHETYPE_ARTIFACT_ID" \
    -DarchetypeVersion="$ARCHETYPE_VERSION" \
    -DgroupId="$GROUP_ID" \
    -DartifactId="$ARTIFACT_ID" \
    -Dversion="$VERSION" \
    -Dpackage="$PACKAGE" \
    -DinteractiveMode=false
)

echo "==> Done: ${OUTPUT_DIR}/${ARTIFACT_ID}"
echo "    cd ${OUTPUT_DIR}/${ARTIFACT_ID} && mvn test"
