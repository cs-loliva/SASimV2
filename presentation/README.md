# SASimV2 – presentation materials

Prepared by Lenard Amiel A. Oliva for the CSMC211 final defense (December 15, 2026).

| Folder | Contents |
|---|---|
| `uml/` | `SASimV2-UML.drawio` with three pages (Model view, Engine view, Link view) and a PNG of each page |
| `manuscript/` | DCS-template LaTeX source (`main.tex`, `etd.cls`, chapters, appendices, figures) and `SASimV2-Manuscript.pdf` |
| `slides/` | `SASimV2-Defense.pptx` (with speaker notes) and a PDF copy |

## Rebuild the manuscript

From `manuscript/`: `pdflatex main`, `bibtex main`, `pdflatex main`, `pdflatex main`. The folder also uploads to Overleaf as is.

## Regenerate the numbers

All results come from the corrected V2 code (16-holiday calendar):

```
mkdir out
dir /s /b src\*.java > out\sources.txt
javac -d out @out\sources.txt
java -cp out sasimv2.Main --experiment
java -cp out sasimv2.Main --experiment --years 4 --out output/years4
```

## Notes

- The UML diagrams were generated from the compiled V2 source, so names, visibilities and parameters match the code. `IncomingApplication.passedExam` is shown as public (+) because it is public in the code.
- The PNGs were rendered from the same layout as the .drawio file. To get draw.io's own rendering, open the .drawio file and use File → Export as → PNG.
