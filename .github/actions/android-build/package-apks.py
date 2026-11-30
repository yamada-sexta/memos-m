"""Stage a signed, complete set of APKs and the corresponding R8 mapping."""

import argparse
import gzip
import json
import os
from pathlib import Path
import shutil
import subprocess
from zipfile import ZipFile

ABIS = {"arm64-v8a", "armeabi-v7a", "x86", "x86_64"}
OUTPUT_DIR = Path("app/build/outputs")
ASSET_DIR = Path("release-assets")


def package(variant, prefix):
    apk_dir = OUTPUT_DIR / "apk" / variant
    metadata = json.loads((apk_dir / "output-metadata.json").read_text())
    apks = {}
    for output in metadata["elements"]:
        filters = output["filters"]
        if not filters:
            abi = "universal"
        elif len(filters) == 1 and filters[0]["filterType"] == "ABI":
            abi = filters[0]["identifier"]
        else:
            raise ValueError(f"Unexpected APK filters: {filters}")

        if abi in apks:
            raise ValueError(f"Duplicate APK output for {abi}")
        apks[abi] = apk_dir / output["outputFile"]

    if apks.keys() != ABIS | {"universal"}:
        raise ValueError(f"Unexpected APK outputs: {sorted(apks)}")

    build_tools = Path(os.environ["ANDROID_HOME"]) / "build-tools"
    signers = list(build_tools.glob("*/apksigner"))
    if not signers:
        raise ValueError(f"apksigner not found in {build_tools}")
    apksigner = max(signers, key=lambda path: tuple(map(int, path.parent.name.split("-")[0].split("."))))

    mapping = OUTPUT_DIR / "mapping" / variant / "mapping.txt"
    if mapping.stat().st_size == 0:
        raise ValueError(f"R8 mapping is empty: {mapping}")

    ASSET_DIR.mkdir()
    for abi, apk in apks.items():
        with ZipFile(apk) as archive:
            native_abis = {
                entry[1]
                for name in archive.namelist()
                if len(entry := name.split("/")) == 3 and entry[0] == "lib" and entry[2].endswith(".so")
            }
        expected_abis = ABIS if abi == "universal" else {abi}
        if native_abis != expected_abis:
            raise ValueError(f"{apk.name} has {sorted(native_abis)}, expected {sorted(expected_abis)}")

        subprocess.run([str(apksigner), "verify", str(apk)], check=True)
        asset = ASSET_DIR / f"{prefix}-{abi}.apk"
        shutil.copyfile(apk, asset)
        print(f"{asset.name}: {asset.stat().st_size / (1024 * 1024):.2f} MiB")

    with mapping.open("rb") as source, gzip.open(ASSET_DIR / f"{prefix}-mapping.txt.gz", "wb") as archive:
        shutil.copyfileobj(source, archive)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("variant", choices=["canary", "insider"])
    parser.add_argument("prefix")
    args = parser.parse_args()
    package(args.variant, args.prefix)
