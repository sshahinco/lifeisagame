import json
import os

with open(os.path.join(os.path.dirname(__file__), "benchmark.json")) as f:
    data = json.load(f)

print("| Benchmark | Params | Score | Error | Units |")
print("|-----------|--------|-------|-------|-------|")

for b in data:
    name = b["benchmark"].split(".")[-1]

    params = b.get("params", {})
    params_str = ", ".join(f"{k}={v}" for k, v in params.items()) if params else "-"

    score = b["primaryMetric"]["score"]
    error = b["primaryMetric"].get("scoreError", 0)
    unit = b["primaryMetric"]["scoreUnit"]

    print(f"| {name} | {params_str} | {score:.3f} | {error:.3f} | {unit} |")
