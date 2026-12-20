"""Compile/run AssetGeometryProbe against final product classes and actual assets."""
import os
import hashlib
import json
from pathlib import Path
import subprocess

ROOT=Path(__file__).resolve().parents[2]
JDK=Path(os.environ.get('JAVA_HOME',r'C:\Program Files\Java\jdk-25.0.3'))/'bin'
OUT=ROOT/'analysis/asset-geometry-probe-classes'
OUT.mkdir(parents=True,exist_ok=True)
cp=os.pathsep.join([str(ROOT/'build/classes/java/main'),str(ROOT/'src/main/resources'),(ROOT/'analysis/compile-classpath.txt').read_text(encoding='utf-8-sig').strip()])
args=['-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(OUT),str(ROOT/'tools/tests/AssetGeometryProbe.java')]
argfile=OUT/'compile.args'
argfile.write_text('\n'.join('"'+arg.replace('\\','/')+'"' for arg in args),encoding='utf-8')
subprocess.run([str(JDK/'javac.exe'),'@'+str(argfile)],cwd=ROOT,check=True)
result=subprocess.run([str(JDK/'java.exe'),'-Xmx3G','-Djava.awt.headless=true','-cp',str(OUT)+os.pathsep+cp,'AssetGeometryProbe'],cwd=ROOT,capture_output=True)
(ROOT/'analysis/asset-geometry-probe.log').write_bytes(result.stdout+result.stderr)
report_path=ROOT/'analysis/asset-geometry-probe.json'
if report_path.exists():
    report=json.loads(report_path.read_text(encoding='utf-8'))
    report['productClassSha256']={str(path.relative_to(ROOT)).replace('\\','/'):hashlib.file_digest(path.open('rb'),'sha256').hexdigest()
                                for path in sorted((ROOT/'build/classes/java/main/blockdelta').rglob('*.class'))}
    report['probeSourceSha256']=hashlib.file_digest((ROOT/'tools/tests/AssetGeometryProbe.java').open('rb'),'sha256').hexdigest()
    report_path.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
print(result.stdout.decode('utf-8',errors='replace'))
print(result.stderr.decode('utf-8',errors='replace'))
raise SystemExit(result.returncode)
