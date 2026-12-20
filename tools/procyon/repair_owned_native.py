"""Normalize Procyon type casts and flattened record access in owned packages."""
from pathlib import Path
import re

ROOT=Path(__file__).resolve().parents[2]
SRC=ROOT/'src/main/java'
OWN=[p for package in ('model','render','sound') for p in (SRC/'blockdelta/client'/package).rglob('*.java')]

def generic_casts(text):
    # These are casts, not declarations. Removing the artificial parameterized
    # cast lets javac use the declared receiver type rather than Object/K/V.
    pattern=re.compile(r'\((?:java\.util\.(?:stream\.)?)?(?:Map|HashMap|LinkedHashMap|IdentityHashMap|List|ArrayList|Set|HashSet|Collection|Iterator|Iterable|Stream|Optional|Class|EnumMap|ArrayDeque|Function|Supplier)\s*<')
    while True:
        changed=False
        for match in list(pattern.finditer(text))[::-1]:
            i=match.end();depth=1
            while i<len(text) and depth:
                if text[i]=='<':depth+=1
                elif text[i]=='>':depth-=1
                i+=1
            if depth==0 and i<len(text) and text[i]==')':
                text=text[:match.start()]+text[i+1:];changed=True
        if not changed:return text

def record_cast_access(text, record_fields):
    # Match the complete balanced cast receiver ((RecordType)expression).
    for name,fields in record_fields.items():
        pattern=re.compile(r'\(\('+re.escape(name)+r'\)')
        for match in list(pattern.finditer(text))[::-1]:
            depth=1;i=match.end()
            while i<len(text) and depth:
                if text[i]=='(':depth+=1
                elif text[i]==')':depth-=1
                i+=1
            if i>=len(text) or text[i]!='.':continue
            field=re.match(r'([A-Za-z_$][\w$]*)',text[i+1:])
            if field and field.group() in fields:
                end=i+1+len(field.group())
                if re.match(r'\s*\(',text[end:]):continue
                text=text[:end]+'()'+text[end:]
    return text

def main():
    record_fields={}
    for path in SRC.rglob('*.java'):
        text=path.read_text(encoding='utf8')
        match=re.search(r'\brecord\s+(\w+)\s*\(([^)]*)\)',text,re.S)
        if match:
            fields=re.findall(r'([A-Za-z_$][\w$]*)\s*(?:,|$)',match.group(2).strip())
            record_fields[match.group(1)]=fields
    for path in OWN:
        text=path.read_text(encoding='utf8');new=record_cast_access(generic_casts(text),record_fields)
        for name,fields in record_fields.items():
            variables=set(re.findall(r'\b'+re.escape(name)+r'\s+([A-Za-z_$][\w$]*)',new))
            for variable in variables:
                for field in fields:
                    new=re.sub(r'\b'+re.escape(variable)+r'\.'+re.escape(field)+r'\b(?!\s*\()',variable+'.'+field+'()',new)
        if new!=text:path.write_text(new,encoding='utf8')
    print('Normalized',len(OWN),'owned source files and',len(record_fields),'record schemas')

if __name__=='__main__':main()
