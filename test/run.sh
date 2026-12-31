#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/.."
for pair in 'check Check' 'feel HapticCheck' 'brush Rendering' 'widths WidthsCheck'; do
  set -- $pair
  python3 "test/$1.py"
  java -ea "test/$2.java"
done
