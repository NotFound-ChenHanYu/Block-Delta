"""Stage Procyon output and repair mechanically identifiable Java syntax artifacts."""
import pathlib
import re

ROOT = pathlib.Path(__file__).resolve().parents[1]

def repair_text(text):
    text = re.sub(r'(?m)^record ', 'public record ', text)
    # Procyon sometimes gives a multi-catch variable the textual union type suffix.
    bad_catches = re.findall(r'catch\s*\(final\s+([A-Z][\w.$]*(?:\s*\|\s*[A-Z][\w.$]*)*)\s+([a-z]\w*)(\s*\|[^)]*)\)', text)
    for types, variable, suffix in bad_catches:
        text = text.replace(variable + suffix, variable)
    # Casts to the very class containing this receiver carry no information.
    match = re.search(r'(?:class|record|enum)\s+(\w+)', text)
    if match:
        text = text.replace('((' + match.group(1) + ')this)', 'this')
    text = re.sub(r'\(String\)("(?:\\.|[^"\\])*")', r'\1', text)
    return text

def main():
    source = ROOT / 'analysis/java/final-procyon-source'
    target = ROOT / 'src/main/java'
    count = 0
    for path in source.rglob('*.java'):
        destination = target / path.relative_to(source)
        destination.parent.mkdir(parents=True, exist_ok=True)
        destination.write_text(repair_text(path.read_text('utf-8')), 'utf-8')
        count += 1
    print('Staged Java sources:', count)

if __name__ == '__main__':
    main()
