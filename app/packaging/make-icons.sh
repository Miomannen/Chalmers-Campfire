#!/usr/bin/env bash
# Makes the icon files from campfire.svg. The results are committed, so only run this after
# changing the logo. Needs ImageMagick 7 with SVG support (magick) and Python with Pillow.
set -euo pipefail
cd "$(dirname "$0")"

TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
magick -background none -density 576 campfire.svg -resize 1024x1024 -depth 8 -strip "$TMP/1024.png"

# Linux installer
magick "$TMP/1024.png" -resize 512x512 -strip campfire.png
# Windows installer and .exe, with the sizes Windows asks for
magick "$TMP/1024.png" -define icon:auto-resize=256,128,64,48,32,24,16 campfire.ico
# macOS app; Pillow makes all the sizes an .icns holds
python3 -c 'import sys; from PIL import Image; Image.open(sys.argv[1]).save(sys.argv[2])' \
  "$TMP/1024.png" campfire.icns

# Window and taskbar icon, shown by the app itself
RES=../src/main/resources/cse/chalmers/grou05/studentcommunicationapp/view
for size in 32 64 256; do
  magick "$TMP/1024.png" -resize "${size}x${size}" -strip "$RES/campfire-$size.png"
done

echo "Icons updated."
