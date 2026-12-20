"""Compile/run the metadata-only ASM Mixin audit; inspected classes never execute."""
import argparse
import os
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[1]
JDK = Path(r"C:\Program Files\Java\jdk-25.0.3\bin")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--classes", default="analysis/compile-renamed")
    options = parser.parse_args()
    classpath = (ROOT / "analysis/compile-classpath.txt").read_text(encoding="utf-8-sig").strip()
    libraries = [path for path in classpath.split(os.pathsep)
                 if Path(path).name.startswith(("asm-", "asm-tree-", "asm-util-", "gson-", "sponge-mixin-"))]
    output = ROOT / "analysis/java/mixin-verifier-tool"
    output.mkdir(parents=True, exist_ok=True)
    tool_classpath = os.pathsep.join(libraries)
    subprocess.run([str(JDK / "javac.exe"), "-proc:none", "-encoding", "UTF-8", "-cp", tool_classpath,
                    "-d", str(output), str(ROOT / "tools/bytecode/VerifyMixins.java")], check=True)
    result = subprocess.run([str(JDK / "java.exe"), "-cp", str(output) + os.pathsep + tool_classpath,
                             "VerifyMixins", str(ROOT), str(ROOT / options.classes)],
                            capture_output=True)
    (ROOT / "analysis/java/mixin-target-verification.log").write_bytes(result.stdout + result.stderr)
    print(result.stdout.decode("utf-8", errors="replace"))
    if result.stderr:
        print(result.stderr.decode("utf-8", errors="replace"))
    raise SystemExit(result.returncode)


if __name__ == "__main__":
    main()
