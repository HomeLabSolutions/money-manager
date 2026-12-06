"""Read the source revision of the last published release for a paired benchmark."""

import argparse
import json
from pathlib import Path
import re

PROTOCOL = {
    "startupMode": "COLD", "compilationMode": "Partial",
    "baselineProfileMode": "Require", "scenario": "signed-out",
}


def published_source(release):
    source = release.get("sourceSha") if isinstance(release, dict) else None
    if not isinstance(source, str) or not re.fullmatch(r"[a-f0-9]{40}", source):
        raise ValueError("Expected a full published release source SHA")
    return source


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--release", required=True, type=Path)
    parser.add_argument("--output", required=True, type=Path)
    args = parser.parse_args()
    try:
        source = published_source(json.loads(args.release.read_text()))
        with args.output.open("a") as stream:
            stream.write(f"baseline_ref={source}\n")
    except (OSError, ValueError) as error:
        parser.exit(1, f"Invalid published release: {error}\n")


if __name__ == "__main__":
    main()
