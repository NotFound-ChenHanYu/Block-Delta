"""Replace the last local constant-pool initializers with verified plaintext values."""
import pathlib

ROOT = pathlib.Path(__file__).resolve().parents[1]
SRC = ROOT / 'src/main/java/blockdelta/client'

def main():
    path = SRC / 'InputKeyFilter.java'
    text = path.read_text('utf-8')
    if '        final long n =' in text:
        start = text.index('        final long n =')
        end = text.index('        MEDICAL_SETTING_LABEL =', start)
        text = text[:start] + '        MEDICAL_FILTER_VALUE = 72000;\n' + text[end:]
    path.write_text(text, 'utf-8')
    for name, old, raw, new, value in [
        ('DisclaimerKeyState', 'i1lLlLiLi1ll1Ii1LLi1', 534844245782036510, 'INITIAL_COUNTDOWN_SECONDS', 30),
        ('InputRepeatGate', 'i1lLlLiLi1ll1Ii1LLi1', 5961737317805719612, 'LOW_FPS_THRESHOLD', 60),
    ]:
        assert raw & 0xffffffff == value
        path = SRC / (name + '.java')
        text = path.read_text('utf-8').replace(f'private static final long {old} = {raw}L;', f'private static final int {new} = {value};')
        text = text.replace(f'(int){name}.{old}', f'{name}.{new}')
        path.write_text(text, 'utf-8')
    path = SRC / 'animation/WeaponAssets.java'
    text = path.read_text('utf-8')
    if text.count('i1lLlLiLi1ll1Ii1LLi1') == 1:
        text = text.replace('    public static int i1lLlLiLi1ll1Ii1LLi1;\n', '')
    path.write_text(text, 'utf-8')

if __name__ == '__main__':
    main()
