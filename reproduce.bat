@echo off
REM Reproduces Chapter 4 of the manuscript from scratch:
REM   1. main experiment      -> output\experiment\
REM   2. 4-year robustness run -> output\years4\experiment\
REM   3. analysis              -> analysis\chapter4_results.md and analysis\figures\
REM Needs a JDK (javac, java) and Python 3 with pandas and matplotlib:
REM   pip install -r analysis\requirements.txt
call run.bat --experiment || exit /b 1
call run.bat --experiment --years 4 --out output/years4 || exit /b 1
python analysis\chapter4.py || exit /b 1
echo.
echo Done. Numbers: analysis\chapter4_results.md   Figures: analysis\figures\
