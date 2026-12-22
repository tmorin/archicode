#!/usr/bin/env bash
# Downloads .mvn/wrapper/maven-wrapper.jar, which git ignores, before the first `./mvnw` of a job. `mvnw` would do it
# itself, but with one try and without a word when it fails: the job then stops on `ClassNotFoundException:
# org.apache.maven.wrapper.MavenWrapperMain`. Here the download is tried again and a failure says what the server answered.
# The address is `wrapperUrl` of .mvn/wrapper/maven-wrapper.properties, the one `mvnw` reads. Run from the root of the
# sources to build. Does nothing when the file is there.
#
#   .github/scripts/fetch-maven-wrapper.sh
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
# shellcheck source=SCRIPTDIR/release-lib.sh
. "${here}/release-lib.sh"

properties=".mvn/wrapper/maven-wrapper.properties"
jar=".mvn/wrapper/maven-wrapper.jar"
if [ -s "${jar}" ]; then
  echo "${jar} is there"
  exit 0
fi
[ -f "${properties}" ] || die "${properties} is missing: run this from the root of the sources"
url="$(sed -n 's/^wrapperUrl=//p' "${properties}" | tr -d '\r')"
[ -n "${url}" ] || die "${properties} has no wrapperUrl"

# waits 1, 2, 4, 8 and 16 seconds between the tries; the file takes its name only once it is complete
curl --fail --silent --show-error --location --retry 5 --retry-all-errors --connect-timeout 20 --max-time 60 \
  --output "${jar}.part" "${url}" || {
  rm -f "${jar}.part"
  die "cannot download ${url}"
}
mv "${jar}.part" "${jar}"
echo "downloaded ${url}"
