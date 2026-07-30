#!/usr/bin/env python3
"""Calculate weighted test scores from Maven Surefire XML reports and post to kvdb."""

import glob
import json
import os
import sys
import xml.etree.ElementTree as ET
from datetime import UTC, datetime

import requests

TEST_SCORES: dict[str, int] = {}


def load_test_scores() -> dict[str, int]:
    """Load the {test method name: weight} mapping from the TEST_SCORES env var."""
    raw = os.environ.get("TEST_SCORES")
    if raw:
        try:
            return json.loads(raw)
        except json.JSONDecodeError:
            print("Warning: Failed to parse TEST_SCORES from environment, using empty map")
    return {}


def parse_surefire_reports(reports_dir: str) -> tuple[int, int, int, list[str]]:
    """Parse all Surefire XML reports and calculate weighted scores.

    Returns:
        Tuple of (passed_score, failed_score, total_score, failed_test_names)
    """
    passed_score = 0
    failed_score = 0
    failed_tests: list[str] = []

    xml_files = glob.glob(os.path.join(reports_dir, "TEST-*.xml"))
    if not xml_files:
        print(f"Warning: no Surefire XML reports found under {reports_dir}")

    for xml_file in xml_files:
        tree = ET.parse(xml_file)
        root = tree.getroot()
        for testcase in root.findall("testcase"):
            test_name = testcase.get("name", "")
            # JUnit5 test names from surefire may include "()" or parameter info; strip it.
            test_name = test_name.split("(")[0].strip()

            score = TEST_SCORES.get(test_name, 0)
            if score == 0 and test_name not in TEST_SCORES:
                print(f"Warning: No score defined for test '{test_name}'")

            failed_or_error = testcase.find("failure") is not None or testcase.find("error") is not None
            skipped = testcase.find("skipped") is not None

            if skipped:
                continue
            if failed_or_error:
                failed_score += score
                failed_tests.append(test_name)
            else:
                passed_score += score

    total_score = sum(TEST_SCORES.values())
    return passed_score, failed_score, total_score, failed_tests


def post_to_kvdb(bucket_name: str, write_key: str, github_user: str, passed_score: int, total_score: int) -> None:
    data = {
        "passed_score": passed_score,
        "timestamp": datetime.now(UTC).isoformat(),
    }
    key = f"{github_user}-java"
    url = f"https://kvdb.io/{bucket_name}/{key}?key={write_key}"

    try:
        response = requests.post(url, json=data)
        response.raise_for_status()
        pass_percentage = round((passed_score / total_score * 100), 2) if total_score > 0 else 0.0
        print("Successfully posted scores to kvdb")
        print(f"User: {github_user} (java)")
        print(f"Score: {passed_score}/{total_score} ({pass_percentage}%)")
    except requests.exceptions.RequestException as e:
        print(f"Failed to post to kvdb: {e}")
        sys.exit(1)


def main():
    bucket_name = os.environ.get("BUCKET_NAME")
    write_key = os.environ.get("WRITE_KEY")
    github_user = os.environ.get("GITHUB_USER")
    reports_dir = os.environ.get("SUREFIRE_REPORTS_DIR", "target/surefire-reports")
    dry_run = os.environ.get("DRY_RUN", "false").lower() == "true"

    global TEST_SCORES
    TEST_SCORES = load_test_scores()

    print(f"Parsing Surefire reports from {reports_dir}...")
    passed_score, failed_score, total_score, failed_tests = parse_surefire_reports(reports_dir)

    print("\nTest Score Summary:")
    print(f"  Passed Score: {passed_score}")
    print(f"  Total Possible Score: {total_score}")
    pct = round((passed_score / total_score * 100), 2) if total_score > 0 else 0.0
    print(f"  Pass Percentage: {pct}%")
    if failed_tests:
        print(f"  Failed tests: {', '.join(failed_tests)}")

    if dry_run:
        print("\nDRY RUN: Skipping kvdb post")
        print(f"  Would post: user={github_user}-java, passed_score={passed_score}")
    else:
        if not bucket_name or not write_key or not github_user:
            print("Error: BUCKET_NAME, WRITE_KEY, and GITHUB_USER must be set")
            sys.exit(1)

        print("\nPosting scores to kvdb...")
        post_to_kvdb(bucket_name, write_key, github_user, passed_score, total_score)

    print("\nDone!")


if __name__ == "__main__":
    main()
