#!/usr/bin/env bash
# bench.sh: the times of the slow paths, a released tag (the base) against the working tree (the new), side by side.
#
# Usage: scripts/bench.sh [--base-tag TAG] [--runs N] [--no-build]
#   --base-tag TAG  the tag of the base program (default: archicode-0.28.0)
#   --runs N        samples per case and side; the figure is their median (default: 3)
#   --no-build      take the working tree's target/ as it is (a missing base is still built)
# The base is built once, in ~/.cache/archicode-byte-identity/<tag>, the folder scripts/byte-identity.sh uses.
# Needs: JAVA_HOME of a JDK 25, git, tar, rustup, Node, and the Maven and npm dependencies in their caches (the builds are offline).
# Exit 0 when every case was measured on both sides, whatever the figures; 1 when a case fails; 2 on a usage error or a failed build.
set -u -o pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
TAG="archicode-0.28.0"
RUNS=3
BUILD=1

die() { echo "bench: $1" >&2; exit 2; }

while [ $# -gt 0 ]; do
  case "$1" in
    --base-tag) [ $# -ge 2 ] || die "--base-tag needs a tag"; TAG="$2"; shift 2 ;;
    --runs) [ $# -ge 2 ] || die "--runs needs a number"; RUNS="$2"; shift 2 ;;
    --no-build) BUILD=0; shift ;;
    -h|--help) sed -n '2,/^set -u/p' "$0" | sed '$d'; exit 0 ;;
    *) die "unknown option $1" ;;
  esac
done
case "$RUNS" in ''|*[!0-9]*|0*) die "--runs needs a positive number, not '$RUNS'" ;; esac

BASE_DIR="${HOME}/.cache/archicode-byte-identity/${TAG}"
BASE="$BASE_DIR/src"
NEW_LOG="$ROOT/target/bench-build.log"

if [ ! -f "$BASE/target/quarkus-app/quarkus-run.jar" ] || [ ! -f "$BASE/target/kernel/viewpoint_kernel.wasm" ] ||
  [ ! -f "$BASE/target/editor-webapp/standalone.html" ]; then
  git -C "$ROOT" rev-parse -q --verify "$TAG^{commit}" >/dev/null || die "unknown tag $TAG"
  echo "building the base program from the tag $TAG in $BASE_DIR"
  mkdir -p "$BASE" || die "cannot create $BASE"
  (cd "$ROOT" && git archive "$TAG") | tar -x -C "$BASE" || die "cannot extract the tag $TAG"
  (cd "$BASE" && ./mvnw -o -q package -DskipTests -DskipITs >"$BASE_DIR/build.log" 2>&1) ||
    die "the base build failed, see $BASE_DIR/build.log"
fi

if [ "$BUILD" = 1 ]; then
  echo "building the working tree"
  mkdir -p "$ROOT/target" || die "cannot create $ROOT/target"
  (cd "$ROOT" && ./mvnw -o -q package -DskipTests -DskipITs >"$NEW_LOG" 2>&1) || die "the build failed, see $NEW_LOG"
fi
for built in quarkus-app/quarkus-run.jar kernel/viewpoint_kernel.wasm editor-webapp/standalone.html; do
  [ -f "$ROOT/target/$built" ] || die "no $ROOT/target/$built"
done

exec node "$ROOT/scripts/bench.mjs" --base "$BASE" --runs "$RUNS"
