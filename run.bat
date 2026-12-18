@echo off
REM Compile and run SASimV2.
REM Usage: run.bat [options]
REM   run.bat                                         narrated demo (seed 42)
REM   run.bat --experiment                            5 scenarios x 30 seeds, 2 years
REM   run.bat --experiment --years 4 --out output/years4
if not exist out mkdir out
dir /s /b src\*.java > out\sources.txt
javac -d out @out\sources.txt || exit /b 1
java -cp out sasimv2.Main %*
