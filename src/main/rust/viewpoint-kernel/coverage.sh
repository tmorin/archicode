#!/usr/bin/env bash
# The coverage of the viewpoint kernel by `cargo test`: prints the table by file and fails below 90 % of the lines or of the
# branches. The unit tests (src/*_tests.rs) are not counted. It needs jq and cargo-llvm-cov (see CLAUDE.md beside this file).
set -euo pipefail
cd "$(dirname "$0")"

# rustc counts branches with an unstable flag, which the pinned stable compiler takes with RUSTC_BOOTSTRAP. It is set for this
# measure only: embed.sh, which builds what ships, never sees it.
export RUSTC_BOOTSTRAP=1
tests='_tests\.rs$'
cargo llvm-cov --branch --ignore-filename-regex "$tests" --fail-under-lines 90
# cargo llvm-cov has no --fail-under-branches; a measure that saw no branch is a failure too
cargo llvm-cov report --ignore-filename-regex "$tests" --json --summary-only |
  jq -e '.data[0].totals.branches | .count > 0 and .percent >= 90' >/dev/null ||
  { echo "error: the branch coverage of the viewpoint kernel is below 90 %" >&2; exit 1; }
