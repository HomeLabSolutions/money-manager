import json
import io
from argparse import Namespace
from contextlib import redirect_stdout
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

from baseline_profile_artifact import PROFILE_FILES, apply_profile_artifact, pack_profiles
from compare_startup_benchmark import METRIC, TEST_CLASS
from startup_baseline import PROTOCOL
from startup_benchmark import measure, prepare_profiles, sha256


class BaselineProfileArtifactTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.profiles = self.root / "generated"
        self.profiles.mkdir()
        for name in PROFILE_FILES:
            (self.profiles / name).write_text("HSPLcom/example/MainActivity;->onCreate()V\n")
        self.source_sha = "a" * 40
        self.artifact = self.root / "artifact"

    def test_gate_receives_the_same_profiles_and_source_as_the_release(self):
        metadata = pack_profiles(self.source_sha, self.profiles, self.artifact)
        checkout, output = self.root / "checkout", self.root / "output"
        output.mkdir()
        copied = prepare_profiles(self.artifact, checkout, output, "candidate", self.source_sha)
        self.assertEqual(copied, metadata)
        for name in PROFILE_FILES:
            expected = (self.profiles / name).read_bytes()
            self.assertEqual((checkout / "app/src/main/generated/baselineProfiles" / name).read_bytes(), expected)
            self.assertEqual((output / "candidate-profile" / name).read_bytes(), expected)

    def test_profiles_for_another_source_revision_are_rejected(self):
        pack_profiles(self.source_sha, self.profiles, self.artifact)
        with self.assertRaisesRegex(ValueError, "source SHA"):
            apply_profile_artifact(self.artifact, self.root / "destination", "b" * 40)
        self.assertFalse((self.root / "destination").exists())

    def test_modified_profile_is_rejected_before_copying(self):
        pack_profiles(self.source_sha, self.profiles, self.artifact)
        (self.artifact / "startup-prof.txt").write_text("modified profile")
        with self.assertRaisesRegex(ValueError, "digest mismatch"):
            apply_profile_artifact(self.artifact, self.root / "destination", self.source_sha)
        self.assertFalse((self.root / "destination").exists())

    def test_missing_or_empty_startup_profile_blocks_the_snapshot(self):
        (self.profiles / "startup-prof.txt").write_text("")
        with self.assertRaisesRegex(ValueError, "missing or empty"):
            pack_profiles(self.source_sha, self.profiles, self.artifact)
        (self.profiles / "startup-prof.txt").unlink()
        with self.assertRaisesRegex(ValueError, "missing or empty"):
            pack_profiles(self.source_sha, self.profiles, self.artifact)

    def test_incomplete_metadata_is_rejected(self):
        pack_profiles(self.source_sha, self.profiles, self.artifact)
        metadata = json.loads((self.artifact / "metadata.json").read_text())
        del metadata["files"]["startup-prof.txt"]
        (self.artifact / "metadata.json").write_text(json.dumps(metadata))
        with self.assertRaisesRegex(ValueError, "digest mismatch"):
            apply_profile_artifact(self.artifact, self.root / "destination", self.source_sha)

    def measure_pair(self, candidate_median):
        output = self.root / "gate"
        output.mkdir()
        profile = pack_profiles(self.source_sha, self.profiles, output / "candidate-profile")
        (output / "baseline.apk").write_bytes(b"published release")
        (output / "candidate.apk").write_bytes(b"release candidate")
        (output / "startup-test.apk").write_bytes(b"Partial Require harness")
        metadata = {
            "protocol": PROTOCOL, "baselineSha": "b" * 40,
            "candidateSha": self.source_sha, "baselineProfile": profile,
            "baselineApkSha256": sha256(output / "baseline.apk"),
            "candidateApkSha256": sha256(output / "candidate.apk"),
            "testApkSha256": sha256(output / "startup-test.apk"),
        }
        (output / "build-info.json").write_text(json.dumps(metadata))
        measured_apks = []

        def adb_command(parts):
            parts = [str(part) for part in parts]
            self.assertEqual(parts[:3], ["adb", "-s", "test-device"])
            if "getprop" in parts:
                return "29" if parts[-1] == "ro.build.version.sdk" else "test"
            if "settings" in parts:
                return "0"
            if "install" in parts and "-t" not in parts:
                measured_apks.append(Path(parts[-1]).name)
            if "clear" in parts:
                return "Success"
            if "pull" in parts:
                destination = Path(parts[-1])
                median = 100.0 if destination.name.startswith("baseline-") else candidate_median
                report = {"benchmarks": [{"className": TEST_CLASS, "name": "coldStartup",
                                         "metrics": {METRIC: {"runs": [median] * 10}}}]}
                (destination / "test-benchmarkData.json").write_text(json.dumps(report))
            return ""

        args = Namespace(output=output, rounds=2, iterations=10, device="test-device")
        instrument = Namespace(returncode=0, stdout="OK (1 test)", stderr="")
        with patch("startup_benchmark.command", side_effect=adb_command), \
                patch("startup_benchmark.subprocess.run", return_value=instrument), \
                redirect_stdout(io.StringIO()):
            measure(args)
        self.assertEqual(measured_apks, ["baseline.apk", "candidate.apk", "candidate.apk", "baseline.apk"])
        return json.loads((output / "comparison.json").read_text())

    def test_gate_compares_fresh_measurements_and_saves_both_results(self):
        result = self.measure_pair(104.0)
        self.assertTrue(result["passed"])
        self.assertEqual(result["baseline"]["medianMs"], 100.0)
        self.assertEqual(result["candidate"]["medianMs"], 104.0)
        self.assertEqual(result["baseline"]["sampleCount"], 20)
        self.assertEqual(result["candidate"]["sampleCount"], 20)
        self.assertEqual(result["protocol"]["compilationMode"], "Partial")
        self.assertEqual(result["protocol"]["baselineProfileMode"], "Require")
        self.assertEqual(result["baselineProfile"]["sourceSha"], self.source_sha)

    def test_regressing_pair_blocks_but_saves_the_comparison(self):
        with self.assertRaisesRegex(ValueError, "more than 5%"):
            self.measure_pair(106.0)
        result = json.loads((self.root / "gate/comparison.json").read_text())
        self.assertFalse(result["passed"])


if __name__ == "__main__":
    unittest.main()
