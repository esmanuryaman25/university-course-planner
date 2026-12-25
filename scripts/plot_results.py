"""Draws the charts of the report from results/benchmark.csv.

Usage: python3 scripts/plot_results.py      (needs: pip install matplotlib)
"""
import csv
import os

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

RESULTS = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "results")
COLORS = {"Kahn": "#257de0", "DFS (Topological)": "#f47230", "DepthFirstOrder only": "#00b894"}
MARKERS = {"Kahn": "o", "DFS (Topological)": "s", "DepthFirstOrder only": "^"}

with open(os.path.join(RESULTS, "benchmark.csv")) as f:
    ROWS = list(csv.DictReader(f))


def series(experiment, graph, method, x):
    rows = [r for r in ROWS if (r["experiment"], r["graph"], r["method"]) == (experiment, graph, method)]
    return [int(r[x]) for r in rows], [float(r["median_ms"]) for r in rows]


def draw(filename, title, xlabel, lines, log):
    """lines: list of (label, method, xs, ys, line style)"""
    fig, ax = plt.subplots(figsize=(7, 4.1))
    for label, method, (xs, ys), style in lines:
        ax.plot(xs, ys, style, color=COLORS[method], marker=MARKERS[method], markersize=6,
                linewidth=2, label=label)
    if log:
        ax.set_xscale("log")
        ax.set_yscale("log")
    ax.set_title(title, loc="left", fontsize=11)
    ax.set_xlabel(xlabel)
    ax.set_ylabel("Median time (ms" + (", log scale)" if log else ")"))
    ax.xaxis.set_major_formatter(matplotlib.ticker.FuncFormatter(lambda v, _: f"{int(v):,}"))
    ax.grid(color="#e6e6e6", linewidth=0.8)
    ax.set_axisbelow(True)
    ax.spines[["top", "right"]].set_visible(False)
    ax.legend(frameon=False, fontsize=9)
    fig.tight_layout()
    fig.savefig(os.path.join(RESULTS, filename), dpi=200)
    plt.close(fig)


METHODS = ["Kahn", "DFS (Topological)", "DepthFirstOrder only"]
draw("chart_size.png", "Growing acyclic graphs, E = 4V", "Courses V (log scale)",
     [(m, m, series("size", "acyclic", m, "vertices"), "-") for m in METHODS], True)
draw("chart_density.png", "Fixed V = 50,000, growing number of prerequisites", "Prerequisites E",
     [(m, m, series("density", "acyclic", m, "edges"), "-") for m in METHODS], False)
draw("chart_cycle.png", "Graphs with and without one cycle, E = 4V", "Courses V (log scale)",
     [(m + ", " + g, m, series("size", g, m, "vertices"), style)
      for m in METHODS[:2] for g, style in (("acyclic", "-"), ("cyclic", "--"))], True)
print("Charts written to results/")
