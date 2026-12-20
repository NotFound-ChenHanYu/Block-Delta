"""Run javac on all sources or selected packages, without executing the mod."""
import argparse
import os
import pathlib
import shutil
import subprocess

ROOT = pathlib.Path(__file__).resolve().parents[1]

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--scope', action='append', default=[])
    parser.add_argument('--name', default='all')
    parser.add_argument('--against-bytecode', action='store_true')
    args = parser.parse_args()
    source = ROOT / 'src/main/java'
    files = sorted({p for pattern in (args.scope or ['**/*.java']) for p in source.glob(pattern) if p.is_file()})
    files.append(source / 'blockdelta/resources/ProtectedResources.java')
    files = sorted(set(files))
    classpath = (ROOT / 'analysis/compile-classpath.txt').read_text('utf-8')
    if args.against_bytecode:
        classpath += os.pathsep + str(ROOT / 'analysis/java/final-readable-verified.jar')
    output = ROOT / 'analysis' / ('compile-' + args.name)
    output.mkdir(parents=True, exist_ok=True)
    options = ['-encoding', 'UTF-8', '-proc:none', '-Xmaxerrs', '1000', '-Xdiags:verbose',
               '-sourcepath', str(output / 'empty-sourcepath'), '-cp', classpath, '-d', str(output)]
    argument_file = output.with_suffix('.args')
    argument_file.write_text('\n'.join('"' + str(item).replace('\\', '/') + '"' for item in options + files), 'utf-8')
    jdk = os.environ.get('JAVA_HOME')
    compiler = str(pathlib.Path(jdk) / 'bin/javac.exe') if jdk else shutil.which('javac')
    result = subprocess.run([compiler, '-J-Duser.language=en', '-J-Dfile.encoding=UTF-8', '-J-Dstdout.encoding=UTF-8', '-J-Dstderr.encoding=UTF-8', '@' + str(argument_file)], cwd=ROOT, capture_output=True)
    log = output.with_suffix('.log')
    log.write_bytes(result.stdout + result.stderr)
    text = log.read_text('utf-8', errors='replace')
    print(f'{len(files)} source files; {text.count("error:")} compiler errors; log: {log}')
    raise SystemExit(result.returncode)

if __name__ == '__main__':
    main()
