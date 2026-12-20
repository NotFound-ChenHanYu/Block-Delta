"""Convert only javac-diagnosed private record field reads to component accessors."""
import argparse
import pathlib
import re

ROOT = pathlib.Path(__file__).resolve().parents[1]

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('log')
    parser.add_argument('--exclude', action='append', default=[])
    args = parser.parse_args()
    lines = pathlib.Path(args.log).read_text('utf-8', errors='replace').splitlines()
    fixes = {}
    for i, header in enumerate(lines[:-2]):
        match = re.match(r'(.+\.java):(\d+): error: (\w+) has private access in \w+', header)
        if not match:
            continue
        path, line, field = pathlib.Path(match[1]), int(match[2]) - 1, match[3]
        if path.name in args.exclude:
            continue
        original = lines[i + 1]
        column = lines[i + 2].find('^')
        candidates = [m for m in re.finditer(r'\.' + re.escape(field) + r'\b(?!\s*\()', original)]
        if not candidates or column < 0:
            continue
        chosen = min(candidates, key=lambda m: abs(m.start() + 1 - column))
        if abs(chosen.start() + 1 - column) > len(field):
            continue
        fixes.setdefault(path, {}).setdefault(line, (original, set()))[1].add(chosen.end())
    changed = 0
    for path, rows in fixes.items():
        source = path.read_text('utf-8').splitlines(keepends=True)
        for line, (expected, columns) in rows.items():
            if line >= len(source) or source[line].rstrip('\r\n') != expected:
                continue
            for column in sorted(columns, reverse=True):
                source[line] = source[line][:column] + '()' + source[line][column:]
                changed += 1
        path.write_text(''.join(source), 'utf-8')
    print('Record reads repaired:', changed)

if __name__ == '__main__':
    main()
