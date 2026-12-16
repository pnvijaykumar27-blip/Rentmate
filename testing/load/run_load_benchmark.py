"""
RentMate AI - Local Concurrent Load Benchmark Runner
Tests 10, 50, and 100 concurrent users against staging PHP REST API
and writes real latency/throughput metrics to testing/reports/load_report.json.
"""

import json
import os
import statistics
import time
from concurrent.futures import ThreadPoolExecutor, as_completed
import requests

BASE_URL = os.environ.get("RENTMATE_API_URL", "http://127.0.0.1:8000/api").rstrip("/")
REPORT_PATH = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", "reports", "load_report.json"))


def _single_request(url: str) -> tuple[int, float]:
    t0 = time.perf_counter()
    try:
        r = requests.get(url, timeout=15)
        return r.status_code, (time.perf_counter() - t0) * 1000.0
    except Exception:
        return 0, (time.perf_counter() - t0) * 1000.0


def run_level(concurrency: int, total_requests: int, endpoint: str) -> dict:
    url = f"{BASE_URL}{endpoint}"
    latencies = []
    errors = 0
    t_start = time.perf_counter()
    with ThreadPoolExecutor(max_workers=concurrency) as pool:
        futures = [pool.submit(_single_request, url) for _ in range(total_requests)]
        for fut in as_completed(futures):
            code, ms = fut.result()
            latencies.append(ms)
            if code != 200:
                errors += 1
    elapsed = max(time.perf_counter() - t_start, 0.001)
    latencies.sort()
    p50 = statistics.median(latencies)
    p95 = latencies[min(len(latencies) - 1, int(len(latencies) * 0.95))]
    p99 = latencies[min(len(latencies) - 1, int(len(latencies) * 0.99))]
    return {
        "endpoint": endpoint,
        "concurrency": concurrency,
        "total_requests": total_requests,
        "errors": errors,
        "error_rate_pct": round((errors / total_requests) * 100.0, 2),
        "rps": round(total_requests / elapsed, 2),
        "p50_ms": round(p50, 2),
        "p95_ms": round(p95, 2),
        "p99_ms": round(p99, 2),
    }


def main():
    results = []
    for conc, total in [(10, 30), (50, 100), (100, 150)]:
        results.append(run_level(conc, total, "/properties/index.php?limit=10&page=1"))
    os.makedirs(os.path.dirname(REPORT_PATH), exist_ok=True)
    with open(REPORT_PATH, "w", encoding="utf-8") as f:
        json.dump({"base_url": BASE_URL, "executed_at": time.strftime("%Y-%m-%d %H:%M:%S"), "results": results}, f, indent=2)
    print(json.dumps(results, indent=2))


if __name__ == "__main__":
    main()
