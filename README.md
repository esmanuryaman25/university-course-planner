# University Course Planner

A Java console application that stores university courses and their prerequisites as a directed graph.
It finds a valid order for taking the courses, reports circular prerequisites and shows which courses a student can take next.

Individual term project for the course *Data Structures* (2026/2027), Project 4.
Repository: https://github.com/nevatunc/university-course-planner

## Features

- Add and remove courses and prerequisites
- Show the direct prerequisites of a course and the full dependency list
- Generate a valid course order, or name the courses that form a cycle
- Show eligible courses for a list of completed courses
- Compare Kahn's algorithm with DFS-based topological sorting
- Load and save catalogs as CSV files, and generate random ones

## Requirements

- JDK 11 or newer (developed and tested with JDK 25 on macOS)
- `lib/algs4.jar` is included; nothing else has to be installed
- Only to redraw the charts: Python 3 with matplotlib

Run all commands from the project folder.

## Build and run

macOS or Linux:

```bash
./build.sh
./run.sh
```

`./run.sh data/cyclic` starts with the example that contains a cycle.

Windows (Command Prompt or PowerShell):

```bat
javac --release 11 -encoding UTF-8 -cp lib/algs4.jar -sourcepath "src;test" -d out src/courseplanner/Main.java src/courseplanner/benchmark/Benchmark.java test/courseplanner/AllTests.java test/courseplanner/StackDemo.java
java -cp "out;lib/algs4.jar" courseplanner.Main
```

The Windows commands use the same classes, but they were not run on a Windows computer.

## Tests

```bash
./test.sh
```

Windows: `java -cp "out;lib/algs4.jar" courseplanner.AllTests`

The program prints PASS or FAIL for each of the 20 tests. The last line should be `Total: 20, passed: 20, failed: 0`.
The exit code is 1 if a test fails. The saved output is in `results/test_results.txt`.

`java -cp out:lib/algs4.jar courseplanner.StackDemo` shows the stack overflow of recursive DFS on a long chain of courses.

## Benchmark

```bash
./benchmark.sh results/my_benchmark.csv
```

This takes about one minute and needs about 4 GB of free memory. Without an argument it overwrites `results/benchmark.csv`, the file used in the report.
`python3 scripts/plot_results.py` redraws the charts from `results/benchmark.csv`.

## Data

Each catalog is a folder with two files:

| File | Columns |
|---|---|
| `courses.csv` | `code,name,credits` |
| `prerequisites.csv` | `prerequisite,course` (the prerequisite is taken first) |

| Folder | Content |
|---|---|
| `data/curriculum` | Main dataset: 32 courses, 48 prerequisites. An invented computer science curriculum. |
| `data/cyclic` | 7 courses, 7 prerequisites, with the cycle CS102 -> CS201 -> CS301 -> CS102 |
| `data/generated` | 200 courses, 600 prerequisites, made by the generator with seed 2026 |

Generate another dataset (courses, prerequisites, seed, new folder):

```bash
java -cp out:lib/algs4.jar courseplanner.generator.CurriculumGenerator 1000 4000 7 data/my_dataset
```

## Project structure

| Path | Content |
|---|---|
| `src/courseplanner/model` | `Course`, `CourseCatalog`, `PlannerException` |
| `src/courseplanner/graph` | `PrerequisiteGraph`: builds the algs4 `Digraph` from the catalog |
| `src/courseplanner/algorithm` | `KahnSorter` (written from scratch), `DfsSorter` (uses algs4), `OrderChecker` |
| `src/courseplanner/service` | `CoursePlanner`: orders, cycles, eligible courses |
| `src/courseplanner/io` | `CatalogFiles`: CSV reading and writing |
| `src/courseplanner/generator` | `CurriculumGenerator`: random curricula |
| `src/courseplanner/benchmark` | `Benchmark`: time measurements |
| `src/courseplanner/ui` | `ConsoleMenu` |
| `test` | Automatic tests |
| `results` | Measurements, charts and saved program output |
| `report` | Technical report (DOCX and PDF) |

## Library code and project code

`lib/algs4.jar` is the unmodified library of Sedgewick and Wayne (https://algs4.cs.princeton.edu/code/), licensed under GPLv3.
The project uses its `Digraph`, `Topological`, `DirectedCycle`, `DepthFirstOrder`, `SeparateChainingHashST`, `ST`, `SET`, `Queue` and `StdRandom`.
Everything in `src`, `test` and `scripts` was written for this project. Kahn's algorithm does not use the library class `TopologicalX`.

## Use of AI

The code, tests, invented dataset, documentation and report were produced with the AI tool Claude Code (Anthropic), following the student's instructions.
