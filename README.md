# SASimV2

**An object-oriented discrete-event simulation of the Student Assistantship (SA) lifecycle at Ateneo de Naga University.**

SASimV2 models the whole SA scholarship process at ADNU as it runs over a school year: application, CAAO screening, committee award, office placement, daily duty hours, and renewal at the end of each semester. The rules come from an interview with the College Admissions and Aid Office (CAAO). Every value the office did not disclose is a labelled, configurable assumption, and the two confidential rules (committee ranking and office matching) are interchangeable Strategy implementations.

Final project for **CSMC211 Object-Oriented Programming and Design**, Department of Computer Science, Ateneo de Naga University, by **Lenard Amiel A. Oliva**.

📄 [Manuscript (PDF)](presentation/manuscript/SASimV2-Manuscript.pdf) · 🖼️ [UML diagrams](presentation/uml/) · 🎤 [Defense slides (PDF)](presentation/slides/SASimV2-Defense.pdf)

---

## What it finds

Five scenarios, 30 seeds each, over two and four simulated school years (full tables in Chapter 4 of the manuscript and in [`analysis/chapter4_results.md`](analysis/chapter4_results.md)):

- **The 315-hour rule cannot be met on weekdays alone.** A semester has 92 to 96 non-holiday weekdays, so at most 276 to 288 hours. Without Saturday duty, no scholar renews.
- **The margin is thin.** With Saturday duty, the median placed scholar finishes only 8.5 hours above 315. The share short of hours roughly halves with each extra duty day: 26.5% at 112 days, 1.8% at 116.
- **The calendar matters more than any discretionary rule.** Two fixed holidays added in V2 (April 10 and August 28) lower baseline renewal from 76.4% to 70.6%.
- **Schedule-aware matching helps.** It shortens placement by about four days and raises renewal by 2.3 to 2.7 points (paired over 30 seeds, significant after Bonferroni correction).
- **The committee policy changes who is admitted, not how scholars fare.** NeedFirst admits needier students than a lottery, but its renewal edge (0.6 points) is not distinguishable from zero.

SASimV2 does not prescribe changes to the program. It makes the interaction of its rules visible and testable.

---

## Quick start

**Requirements:** a JDK 11 or newer (no libraries needed). For the analysis, Python 3 with pandas and matplotlib.

| Command (Windows) | What it does |
|---|---|
| `run.bat` | Narrated demo: one run, seed 42, two school years |
| `run.bat --experiment` | 5 scenarios × 30 seeds over two years (about 3 seconds) |
| `run.bat --experiment --years 4 --out output/years4` | Robustness run over four school years |
| `reproduce.bat` | Both experiments plus the analysis: all of Chapter 4 from scratch |

In PowerShell, prefix the scripts with `.\` (for example `.\run.bat --experiment`). On macOS or Linux, use `./run.sh` and `./reproduce.sh` with the same options.

| Option | Meaning |
|---|---|
| `--experiment` | Run the five fixed scenarios and print the comparison table |
| `--seed N` | Seed for the demo run (default 42) |
| `--seeds N` | Seeds per scenario in experiment mode (default 30) |
| `--years N` | School years per run (default 2) |
| `--policy lottery` | Lottery committee instead of the default NeedFirst (demo only) |
| `--matching first` | FirstAvailable (blind) matching instead of the default ScheduleFit (demo only) |
| `--weekdays-only` | Disallow Saturday duty (demo only) |
| `--out DIR` | Output folder for the CSV files (default `output`) |

For the analysis on its own: `pip install -r analysis/requirements.txt`, then `python analysis/chapter4.py`. It writes every Chapter 4 number to `analysis/chapter4_results.md` and the four figures to `analysis/figures/`.

The same seed always gives the same output.

---

## Repository layout

```
SASimV2/
├── run.bat / run.sh              compile and run (any option can follow)
├── reproduce.bat / reproduce.sh  both experiments + analysis
├── src/sasimv2/
│   ├── Main.java                 entry point, command-line options
│   ├── model/                    WHAT exists at ADNU (9 types)
│   └── engine/                   HOW it runs over time (17 types)
├── analysis/
│   ├── chapter4.py               every Chapter 4 number and figure, from the CSVs
│   ├── chapter4_results.md       generated results, by table
│   └── figures/                  Figures 4.1–4.4
├── presentation/
│   ├── manuscript/               LaTeX source (DCS template) and SASimV2-Manuscript.pdf
│   ├── uml/                      SASimV2-UML.drawio (model, engine, link views) + PNGs
│   └── slides/                   defense deck (.pptx with notes, and PDF)
└── output/                       CSV files written by the program (generated, not committed)
```

### Design at a glance

| Package | Types |
|---|---|
| `model` | `Student`, `Timetable`, `Application` (abstract), `IncomingApplication`, `ContinuingApplication`, `ApplicationStatus` (enum), `Scholar`, `ScholarStatus` (enum), `Office` |
| `engine` | `Simulation`, `SimConfig`, `Event` (abstract), `ApplicationEvent`, `CommitteeSessionEvent`, `ResultReleaseEvent`, `WeekEvent`, `SemesterEndEvent`, `ApplicantGenerator`, `DecisionPolicy`, `NeedFirstPolicy`, `LotteryPolicy`, `MatchingStrategy`, `ScheduleFitMatching`, `FirstAvailableMatching`, `DataRecorder`, `Experiment` |

- **Discrete-event engine:** a priority queue of about 945 events per two-year run, so the clock jumps between moments instead of ticking through empty days.
- **Strategy pattern** for the two rules CAAO keeps confidential: committee ranking (`NeedFirstPolicy`, `LotteryPolicy`) and office matching (`ScheduleFitMatching`, `FirstAvailableMatching`).
- **A scholar is a role, not a subclass:** `Scholar` holds a reference to a `Student`, because a terminated scholar is still the same student.
- **Confirmed rules vs. assumptions** are separated in `SimConfig`: CAAO values are `static final`; everything else is a configurable field.
- **Seven seeded random streams**, one per process (arrivals, applicant attributes, committee order, matching, attendance, grades, office hours).
- **Bronze, silver and gold data layers:** a raw event log, cleaned per-application and per-scholar-semester tables, and per-scenario summaries with 95% confidence intervals.

Suggested reading order: `SimConfig` → `Simulation` → `Event` and the five events in the order they occur in a year → `Application` and its subclasses → `Office` → the two Strategy interfaces → `DataRecorder` and `Experiment`.

---

## Verification

- **Differential testing:** SASimV2 was checked against the earlier reference design, SASim, on the same seeds. The comparison found one defect in V2 (`openSlots()`). After the fix, and with SASim's 14-holiday calendar restored temporarily, the two programs agree byte for byte over both experiments.
- **Structural checks:** eight automated checks (see `analysis/chapter4_results.md`) all pass, including the weekday ceiling: with Saturday duty disallowed, no scholar reaches 315 hours.

---

## Data and privacy

The simulation uses **synthetic students only**. No real student record was used or is represented, in line with the Data Privacy Act of 2012 (RA 10173).

## AI use and authorship

SASimV2's source code was written by the author class by class, with AI assistance that is traceable in the commit history (an AI-assisted `Comparator` in `NeedFirstPolicy` and Copilot-autocompleted comments). It implements a refactored reconstruction of SASim's design, which was produced with AI assistance from the author's requirements and scope. The full statement, including what each tool produced and how its output was checked, is **Appendix A** of the manuscript.

## Acknowledgments

- The **College Admissions and Aid Office (CAAO)** of Ateneo de Naga University, for the interview the rules are based on.
- **John Rey A. Lobis**, who proposed the SA program as the topic and requested and conducted the CAAO interview.
