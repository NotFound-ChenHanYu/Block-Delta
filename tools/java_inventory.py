"""Read class metadata directly from the original ZIP without loading sample code."""
import collections
import json
import pathlib
import struct
import zipfile

ROOT = pathlib.Path(__file__).resolve().parents[1]
SAMPLE = ROOT.parent / 'blockdelta-fabric-26.3-1.1-windows-x86_64.jar'
OUT = ROOT / 'analysis' / 'java'
OUT.mkdir(parents=True, exist_ok=True)

class Reader:
    def __init__(self, data): self.data, self.pos = data, 0
    def take(self, n):
        value = self.data[self.pos:self.pos+n]; self.pos += n; return value
    def u1(self): return self.take(1)[0]
    def u2(self): return struct.unpack('>H',self.take(2))[0]
    def u4(self): return struct.unpack('>I',self.take(4))[0]

def parse(data):
    r = Reader(data)
    assert r.u4() == 0xcafebabe
    minor, major = r.u2(), r.u2()
    cp = [None] * r.u2()
    i = 1
    while i < len(cp):
        tag = r.u1()
        if tag == 1: value = r.take(r.u2()).decode('utf-8','replace')
        elif tag in (3,4): value = r.take(4).hex()
        elif tag in (5,6): value = r.take(8).hex()
        elif tag in (7,8,16,19,20): value = r.u2()
        elif tag in (9,10,11,12,17,18): value = [r.u2(),r.u2()]
        elif tag == 15: value = [r.u1(),r.u2()]
        else: raise ValueError(tag)
        cp[i] = (tag,value)
        if tag in (5,6): i += 1
        i += 1
    def utf(i): return cp[i][1] if i else None
    def clazz(i): return utf(utf(i)) if i else None
    def attrs():
        res = []
        for _ in range(r.u2()):
            name, length = utf(r.u2()), r.u4()
            res.append((name,r.take(length)))
        return res
    access, name, superclass = r.u2(), clazz(r.u2()), clazz(r.u2())
    interfaces = [clazz(r.u2()) for _ in range(r.u2())]
    def members():
        res = []
        for _ in range(r.u2()):
            access, name, desc = r.u2(), utf(r.u2()), utf(r.u2())
            at = attrs()
            res.append(dict(access=access, name=name, descriptor=desc,
                            native=bool(access & 0x100), attributes=[a[0] for a in at],
                            code_size=next((struct.unpack('>I',x[4:8])[0] for n,x in at if n=='Code'),0)))
        return res
    fields, methods, at = members(), members(), attrs()
    refs = []
    for entry in cp:
        if entry and entry[0] in (9,10,11):
            ci, ni = entry[1]; nn, nd = cp[ni][1]
            refs.append(dict(kind=entry[0],owner=clazz(ci),name=utf(nn),descriptor=utf(nd)))
    return dict(name=name,superclass=superclass,interfaces=interfaces,access=access,major=major,
                fields=fields,methods=methods,strings=[utf(e[1]) for e in cp if e and e[0]==8],
                utf8=[e[1] for e in cp if e and e[0]==1], references=refs,
                source_file=next((utf(struct.unpack('>H',x)[0]) for n,x in at if n=='SourceFile'),None),
                attributes=[n for n,x in at])

def main():
    classes = []
    with zipfile.ZipFile(SAMPLE) as z, zipfile.ZipFile(OUT/'classes-only.jar','w') as dest:
        for info in z.infolist():
            if info.filename.endswith('.class'):
                data = z.read(info); c = parse(data); classes.append(c); dest.writestr(info.filename,data)
    (OUT/'inventory.json').write_text(json.dumps(classes,ensure_ascii=False,indent=2),encoding='utf-8')
    rows=[]
    for c in classes:
        native=sum(m['native'] for m in c['methods'])
        rows.append(f"{c['name']}\n  extends {c['superclass']} implements {','.join(c['interfaces'])}\n  source {c['source_file']} fields {len(c['fields'])} methods {len(c['methods'])} native {native}\n  strings {c['strings']}\n  member names {[m['name'] for m in c['methods'] if not set(m['name'])<=set('iIlL1')]}\n")
    (OUT/'inventory.txt').write_text('\n'.join(rows),encoding='utf-8')
    print('classes',len(classes),'native methods',sum(m['native'] for c in classes for m in c['methods']))
    print('native classes',[(c['name'],sum(m['native'] for m in c['methods'])) for c in classes if any(m['native'] for m in c['methods'])])
    print('source attributes',collections.Counter(c['source_file'] for c in classes))

if __name__ == '__main__': main()
