#!/usr/bin/env python3
"""Objective 4: fail the pipeline if pass rate < 95% or line coverage < 70%.

Usage: quality_gate.py REPORTS_DIR
Expects REPORTS_DIR/unit, REPORTS_DIR/api and REPORTS_DIR/ui to hold JUnit XML files,
and a jacoco.xml somewhere under REPORTS_DIR.
"""
import os
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

MIN_PASS_RATE = 95.0
MIN_COVERAGE = 70.0


def read_suite(folder: Path):
    """Returns (passed, total, names of failed tests). Skipped tests count as not passed."""
    passed, total, failed = 0, 0, []
    for file in sorted(folder.rglob("*.xml")):
        root = ET.parse(file).getroot()
        if root.tag not in ("testsuite", "testsuites"):
            continue
        for case in root.iter("testcase"):
            total += 1
            if any(case.find(tag) is not None for tag in ("failure", "error", "skipped")):
                failed.append(case.get("name"))
            else:
                passed += 1
    return passed, total, failed


def read_coverage(reports: Path) -> float:
    for file in reports.rglob("jacoco.xml"):
        for counter in ET.parse(file).getroot().findall("counter"):
            if counter.get("type") == "LINE":
                covered, missed = int(counter.get("covered")), int(counter.get("missed"))
                return 100.0 * covered / (covered + missed)
    return 0.0  # no report counts as no coverage


def main() -> None:
    reports = Path(sys.argv[1])
    out = ["# Quality gate", "", "| Suite | Passed | Total |", "| --- | --- | --- |"]
    problems, all_failed, passed_sum, total_sum = [], [], 0, 0

    for suite in ("unit", "api", "ui"):
        passed, total, failed = read_suite(reports / suite)
        out.append(f"| {suite} | {passed} | {total} |")
        passed_sum, total_sum = passed_sum + passed, total_sum + total
        all_failed += [f"{suite}: {name}" for name in failed]
        if total == 0:
            problems.append(f"No {suite} test results found")

    pass_rate = 100.0 * passed_sum / total_sum if total_sum else 0.0
    coverage = read_coverage(reports)
    if pass_rate < MIN_PASS_RATE:
        problems.append(f"Pass rate {pass_rate:.1f}% is below {MIN_PASS_RATE:.0f}%")
    if coverage < MIN_COVERAGE:
        problems.append(f"Coverage {coverage:.1f}% is below {MIN_COVERAGE:.0f}%")

    out += ["", "| Check | Result | Required |", "| --- | --- | --- |",
            f"| Test pass rate | {pass_rate:.1f}% ({passed_sum}/{total_sum}) | {MIN_PASS_RATE:.0f}% |",
            f"| Line coverage | {coverage:.1f}% | {MIN_COVERAGE:.0f}% |", ""]
    if all_failed:
        out += ["Tests that did not pass:", ""] + [f"- {name}" for name in all_failed] + [""]
    out.append("**GATE FAILED:** " + "; ".join(problems) if problems else "**GATE PASSED**")

    text = "\n".join(out)
    print(text)
    if os.environ.get("GITHUB_STEP_SUMMARY"):  # shows the table on the GitHub run page
        with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as f:
            f.write(text + "\n")
    sys.exit(1 if problems else 0)


if __name__ == "__main__":
    main()
