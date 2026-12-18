#!/usr/bin/env bash
# Builds a macOS installer for Campfire with jpackage. Run it on a Mac.
# The installer bundles its own Java runtime, so the receiver does not need Java.
#
# Usage: ./package-macos.sh [dmg|pkg|app-image]   (default: dmg)
#   dmg       Disk image: open it and drag Campfire to Applications
#   pkg       Installer that puts Campfire in Applications
#   app-image Just the app: dist/Campfire.app
set -euo pipefail
cd "$(dirname "$0")"

TYPE="${1:-dmg}"
NAME="Campfire"
VERSION="1.0.0"
JAR="studentcommunicationapp-1.0-SNAPSHOT.jar"
MAIN_CLASS="cse.chalmers.grou05.studentcommunicationapp.Launcher"

if ! command -v jpackage >/dev/null; then
  echo "jpackage not found. Install JDK 25 (e.g. https://adoptium.net) and make sure java -version shows 25." >&2
  exit 1
fi

# The jar gets the JavaFX native libraries of the machine it is built on (Intel or Apple Silicon),
# so the app only runs on Macs with the same kind of processor.
./mvnw -q clean package -DskipTests

# jpackage copies everything in --input into the app, so give it only the jar.
rm -rf target/jpackage-input dist
mkdir -p target/jpackage-input dist
cp "target/$JAR" target/jpackage-input/

jpackage \
  --type "$TYPE" \
  --input target/jpackage-input \
  --main-jar "$JAR" \
  --main-class "$MAIN_CLASS" \
  --name "$NAME" \
  --app-version "$VERSION" \
  --vendor "Group 05" \
  --description "Chat app for students" \
  --mac-package-name "$NAME" \
  --dest dist

echo "Done:"
ls -1 dist
