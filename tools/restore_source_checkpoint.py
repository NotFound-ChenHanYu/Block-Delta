"""Restore only Java files from the saved reconstruction checkpoint."""
import pathlib
import zipfile

ROOT = pathlib.Path(__file__).resolve().parents[1]
TARGET = (ROOT / 'src/main/java').resolve()

def main():
    with zipfile.ZipFile(ROOT / 'analysis/java/source-before-semantic-polish.zip') as archive:
        members = archive.namelist()
        for name in members:
            destination = (TARGET / name).resolve()
            if not destination.is_relative_to(TARGET) or not name.endswith('.java'):
                raise ValueError(name)
        for path in TARGET.rglob('*.java'):
            if not path.resolve().is_relative_to(TARGET):
                raise ValueError(path)
            path.unlink()
        for name in members:
            destination = TARGET / name
            destination.parent.mkdir(parents=True, exist_ok=True)
            destination.write_bytes(archive.read(name))
    print('Restored Java checkpoint:', len(members))

if __name__ == '__main__':
    main()
