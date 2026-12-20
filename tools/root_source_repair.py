"""Mechanical Procyon repairs limited to the root agent's source packages."""
import pathlib
import re

ROOT = pathlib.Path(__file__).resolve().parents[1]
SOURCE = ROOT / 'src/main/java'

def owned(path):
    rel = path.relative_to(SOURCE).as_posix()
    return (rel.startswith('blockdelta/client/animation/') or
            rel.startswith('blockdelta/client/') and rel.count('/') == 2 or
            rel == 'blockdelta/client/screen/DisclaimerScreen.java')

def main():
    log = (ROOT / 'analysis/compile-root.log').read_text('utf-8', errors='replace')
    fixes = {}
    for name, line, member in re.findall(r'([^\r\n]+\.java):(\d+): error: (\w+) has private access in \w+', log):
        path = pathlib.Path(name)
        if owned(path):
            fixes.setdefault(path, {}).setdefault(int(line) - 1, set()).add(member)
    for path in SOURCE.rglob('*.java'):
        if not owned(path):
            continue
        text = path.read_text('utf-8')
        lines = text.splitlines(keepends=True)
        for line, members in fixes.get(path, {}).items():
            if line < len(lines):
                for member in members:
                    lines[line] = re.sub(r'\.' + member + r'\b(?!\s*\()', '.' + member + '()', lines[line])
        text = ''.join(lines)
        text = re.sub(r'\((Map|HashMap|Collection|List|Set)<[^()<>]*\b[KEVTRU]\b[^()<>]*>\)', r'(\1)', text)
        text = text.replace('Map<Object, Object>', 'Map').replace('List<Object>', 'List')
        path.write_text(text, 'utf-8')

if __name__ == '__main__':
    main()
