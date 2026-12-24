"""Check every module of the selected Maven builds before publishing snapshots."""

import os
from pathlib import Path
import xml.etree.ElementTree as ET

VERSIONS = {
    "master": "4.1.0-SNAPSHOT",
    "modbcum_update": "4.2.0-SNAPSHOT",
    "restlet-free-reporters": "4.3.0-SNAPSHOT",
}


def check(directory, expected):
    path = directory / "pom.xml"
    pom = ET.parse(path).getroot()
    version = pom.findtext("{*}version") or pom.findtext("{*}parent/{*}version")
    if version != expected:
        raise SystemExit(f"{path} has version {version}, expected {expected}")
    for module in pom.findall("{*}modules/{*}module"):
        check(directory / module.text, expected)


branch = os.environ.get("GITHUB_BASE_REF") or os.environ["GITHUB_REF_NAME"]
if os.environ["GITHUB_REF_TYPE"] != "branch" or branch not in VERSIONS:
    raise SystemExit("Unsupported Git ref")

check(Path("ambit2-all"), VERSIONS[branch])
if branch != "restlet-free-reporters":
    check(Path("ambit2-apps"), VERSIONS[branch])
