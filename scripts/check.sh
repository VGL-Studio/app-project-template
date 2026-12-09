#!/usr/bin/env bash
# JVM quality gate (ADR-0010, ADR-0047). Shared by:
#   - the AI at step 5 of an auto-run session (local check),
#   - the build-and-test job of .github/workflows/pr-check.yml,
#   - .github/workflows/main-guard.yml.
# Emulator tests are not here; they run in the ui-test job of CI.
#
# Screenshot tests are handled per image file. By convention every screenshot test passes an
# explicit path: captureRoboImage("src/test/screenshots/<Name>.png"). From those paths:
#   - every expected image exists: verify them all;
#   - some images are missing:
#       in CI   -> still run the whole gate, with the screenshot check of that module, then fail (reference
#                  images must be committed with the PR). The tests of a test-first commit run; the test of
#                  each missing image fails, and Roborazzi writes the image CI draws to
#                  <module>/build/outputs/roborazzi/<Name>_actual.png, which pr-check uploads.
#       locally -> record the module, then restore the existing reference images byte for byte,
#                  so only the missing images are added and existing ones are never overwritten.
#
# Everything is checked in ONE Gradle invocation, so unit tests run only once
# (the Roborazzi task reuses that test run).
#
# Changing this file changes the quality gate: high-risk plan, cross-review required.

set -euo pipefail
cd "$(dirname "$0")/.."

in_ci() { [ -n "${GITHUB_ACTIONS:-}" ]; }
GRADLE=(./gradlew --no-daemon --console=plain)

# A Java that Gradle cannot run on stops Gradle with an unreadable error; say which Java to use instead.
echo "== Java"
scripts/java-check.sh

echo "== Script tests"
if command -v python3 > /dev/null && command -v jq > /dev/null; then
  scripts/tests/run.sh
elif in_ci; then
  echo "::error::CI thiếu python3 hoặc jq để chạy scripts/tests/run.sh."
  exit 1
else
  echo "CHÚ Ý: thiếu python3 hoặc jq, bỏ qua test của script (CI vẫn chạy)."
fi

screenshot_tasks=()
added=()
missing=()
# :app has product flavors, so its Roborazzi tasks carry the staging variant (recordRoborazziStagingDebug).
for dir in app/ core/*/ feature/*/; do
  dir="${dir%/}"
  variant="Debug"; [ "${dir}" = "app" ] && variant="StagingDebug"
  [ -f "${dir}/build.gradle.kts" ] || continue
  # Test source sets: src/test, and variant ones such as src/testStaging of :app (staging-only screens).
  test_dirs=()
  for test_dir in "${dir}"/src/test "${dir}"/src/test[A-Z]*; do [ -d "${test_dir}" ] && test_dirs+=("${test_dir}"); done
  [ "${#test_dirs[@]}" -gt 0 ] || continue
  # A comment line (starting with //, /*, a KDoc "* ", " */" or a bare " *") is not a capture call: a KDoc that names
  # the call does not fail the gate, and a path in a KDoc example needs no reference image. Known limits: a comment at
  # the end of a code line still counts; a KDoc line written "*captureRoboImage" with no space still counts; a code
  # line starting with "* " (a wrapped multiplication) is skipped, which ktlint never produces as it keeps the
  # operator at the end of the line. A line starting with "*" followed by a letter, such as a spread "*arrayOf",
  # is code and counts.
  # grep exits 1 when nothing matches; under pipefail that must not stop the script.
  code_lines="$({ grep -rh 'captureRoboImage[(]' "${test_dirs[@]}" || true; } \
    | { grep -vE '^[[:space:]]*(//|/\*|\*([[:space:]]|/|$))' || true; })"
  calls="$({ grep -o 'captureRoboImage[(]' <<< "${code_lines}" || true; } | wc -l | tr -d ' ')"
  [ "${calls}" -gt 0 ] || continue
  module=":${dir//\//:}"

  expected="$({ grep -oE 'captureRoboImage\("src/test/screenshots/[^"]+\.png"' <<< "${code_lines}" || true; } \
    | sed -E 's/^captureRoboImage\("//; s/"$//' | sort -u)"
  named="$({ grep -oE 'captureRoboImage\("src/test/screenshots/[^"]+\.png"' <<< "${code_lines}" || true; } | wc -l | tr -d ' ')"
  if [ "${named}" -ne "${calls}" ]; then
    echo "::error::${module}: mọi captureRoboImage phải ghi rõ đường dẫn \"src/test/screenshots/<Tên>.png\" (ADR-0047)."
    exit 1
  fi

  module_missing=()
  while IFS= read -r image; do
    [ -n "${image}" ] || continue
    [ -f "${dir}/${image}" ] || module_missing+=("${dir}/${image}")
  done <<< "${expected}"

  if [ "${#module_missing[@]}" -eq 0 ]; then
    screenshot_tasks+=("${module}:verifyRoborazzi${variant}")
  elif in_ci; then
    # Verify the module anyway: the test of each missing image fails with "The original file (...) was not
    # found" and Roborazzi writes the image CI draws to build/outputs/roborazzi/<Name>_actual.png.
    missing+=("${module_missing[@]}")
    screenshot_tasks+=("${module}:verifyRoborazzi${variant}") # also for missing images, see above
  else
    # Keep a copy of the existing reference images, record the module, then put the copies back.
    backup="$(mktemp -d)"
    cp -p "${dir}"/src/test/screenshots/*.png "${backup}/" 2> /dev/null || true
    "${GRADLE[@]}" "${module}:recordRoborazzi${variant}"
    cp -p "${backup}"/*.png "${dir}/src/test/screenshots/" 2> /dev/null || true
    rm -rf "${backup}"
    added+=("${module_missing[@]}")
    screenshot_tasks+=("${module}:verifyRoborazzi${variant}")
  fi
done

echo "== Quality gate: module rules, ktlint, unit tests, screenshots, lint, staging build"
gate_status=0
"${GRADLE[@]}" --continue \
  checkModuleDependencies \
  ktlintCheck \
  testDebugUnitTest \
  testStagingDebugUnitTest \
  ${screenshot_tasks[@]+"${screenshot_tasks[@]}"} \
  :app:lintStagingDebug \
  :app:assembleStagingDebug || gate_status=$?

# Missing reference images fail CI after the gate ran, so a test-first commit shows which tests fail and why.
if [ "${#missing[@]}" -gt 0 ]; then
  for image in "${missing[@]}"; do
    actual="${image%%/src/test/screenshots/*}/build/outputs/roborazzi/$(basename "${image}" .png)_actual.png"
    echo "::error::Thiếu ảnh chuẩn ${image}. Ảnh CI vẽ: ${actual} trong artifact build-and-test-reports, lấy ở lần chạy của commit có code của màn; xem ảnh, chép về ${image} và commit cùng PR, hoặc chạy scripts/check.sh trên máy để ghi ảnh mới."
  done
  exit 1 # missing reference images fail CI even when the gate passed
fi
[ "${gate_status}" -eq 0 ] || exit "${gate_status}"

scripts/test-summary.sh jvm

if [ "${#added[@]}" -gt 0 ]; then
  echo "CHÚ Ý: đã ghi ảnh chuẩn mới: ${added[*]}. Xem từng ảnh và commit cùng thay đổi."
fi
echo "== Cổng chất lượng: QUA"
