#!/bin/sh
# Reproduces Chapter 4 of the manuscript (macOS/Linux). Needs a JDK and Python 3 with pandas and matplotlib.
./run.sh --experiment || exit 1
./run.sh --experiment --years 4 --out output/years4 || exit 1
python3 analysis/chapter4.py || exit 1
