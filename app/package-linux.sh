#!/usr/bin/env bash
# Builds a Linux installer for Campfire with jpackage.
# The installer bundles its own Java runtime, so the receiver does not need Java.
#
# Usage: ./package-linux.sh [rpm|deb|app-image]   (default: rpm)
#   rpm       Fedora/RHEL installer, needs: sudo dnf install rpm-build
#   deb       Debian/Ubuntu installer, must be built on Debian/Ubuntu (needs dpkg-deb, fakeroot)
#   app-image A folder that runs without installing: dist/Campfire/bin/Campfire
set -euo pipefail
cd "$(dirname "$0")"

TYPE="${1:-rpm}"
NAME="Campfire"
JAR="studentcommunicationapp.jar"
MAIN_CLASS="cse.chalmers.grou05.studentcommunicationapp.Launcher"

# jpackage builds the bundled runtime from the JDK's jmods. Fedora's OpenJDK ships them
# separately, and without them jlink refuses because Fedora modifies conf/security/java.security.
JAVA_HOME="${JAVA_HOME:-$(dirname "$(dirname "$(readlink -f "$(command -v jpackage)")")")}"
if [[ ! -d "$JAVA_HOME/jmods" ]]; then
  echo "Missing $JAVA_HOME/jmods. On Fedora: sudo dnf install java-25-openjdk-jmods" >&2
  exit 1
fi
if [[ "$TYPE" == "rpm" ]] && ! command -v rpmbuild >/dev/null; then
  echo "Missing rpmbuild. On Fedora: sudo dnf install rpm-build" >&2
  exit 1
fi

# The version is set in one place: <version> in pom.xml. Raise it before building an installer
# for a new release, or installing it will not replace the installed version.
VERSION="$(./mvnw -q help:evaluate -Dexpression=project.version -DforceStdout)"
if [[ ! "$VERSION" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
  echo "The version in pom.xml is '$VERSION'. Installers need three numbers, such as 1.2.0." >&2
  exit 1
fi
echo "Building $NAME $VERSION"

./mvnw -q clean package -DskipTests

# jpackage copies everything in --input into the app, so give it only the jar.
rm -rf target/jpackage-input dist
mkdir -p target/jpackage-input dist
cp "target/$JAR" target/jpackage-input/

ARGS=(
  --input target/jpackage-input
  --main-jar "$JAR"
  --main-class "$MAIN_CLASS"
  --name "$NAME"
  --app-version "$VERSION"
  --vendor "Group 05"
  --description "Chat app for students"
  --icon packaging/campfire.png
  --dest dist
)

if [[ "$TYPE" == "rpm" || "$TYPE" == "deb" ]]; then
  ARGS+=(--type "$TYPE" --linux-shortcut --linux-menu-group "Network;Chat" --linux-package-name campfire)
else
  ARGS+=(--type app-image)
fi

jpackage "${ARGS[@]}"
echo "Done:"
ls -1 dist
