"""Deterministically resize/transcode the 29 reviewed masters; never modify the originals."""
import csv
import hashlib
import json
from pathlib import Path

from PIL import Image, ImageOps

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "design-assets" / "curated"
DESTINATION = ROOT / "app/src/main/res/drawable-nodpi"


def main():
    with (ROOT / "design-assets/curated-mapping.csv").open(encoding="utf-8", newline="") as stream:
        mapping = list(csv.DictReader(stream))
    assert len(mapping) == 29
    assert len({row["asset_name"] for row in mapping}) == 29
    assert {p.name for p in SOURCE.glob("*.png")} == {row["original_filename"] for row in mapping}
    report = []
    for row in mapping:
        source = SOURCE / row["original_filename"]
        digest = hashlib.sha256(source.read_bytes()).hexdigest()
        output = DESTINATION / (row["asset_name"] + ".webp")
        with Image.open(source) as original:
            image = ImageOps.exif_transpose(original).convert("RGB")
            original_size = image.size
            image.thumbnail((480, 720), Image.Resampling.LANCZOS)
            image.save(output, "WEBP", quality=82, method=6)
            report.append({**row, "original_sha256": digest, "original_size": original_size,
                           "output_size": image.size, "original_bytes": source.stat().st_size,
                           "output_bytes": output.stat().st_size})
        assert hashlib.sha256(source.read_bytes()).hexdigest() == digest
    assert sum(row["output_bytes"] for row in report) < 2_000_000
    (ROOT / "design-assets/curated-asset-report.json").write_text(
        json.dumps(report, indent=2) + "\n", encoding="utf-8")
    print(f"29 originals preserved; {sum(r['original_bytes'] for r in report)} original bytes -> "
          f"{sum(r['output_bytes'] for r in report)} WebP bytes")


if __name__ == "__main__":
    main()
