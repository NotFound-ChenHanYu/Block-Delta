import pathlib,subprocess,re,collections
root=pathlib.Path(__file__).resolve().parents[1]
out=root/'analysis/java/compile-common';out.mkdir(parents=True,exist_ok=True)
empty=out/'empty-source';empty.mkdir(exist_ok=True)
cp=(root/'analysis/compile-classpath.txt').read_text(encoding='utf-8').strip()+';'+str(root/'analysis/java/final-readable-verified.jar')
files=list((root/'src/main/java/blockdelta/common').rglob('*.java'))+[root/'src/main/java/blockdelta/client/BlockDeltaModMenu.java',root/'src/main/java/blockdelta/resources/ProtectedResources.java']
args=['-J-Duser.language=en','-J-Duser.country=US','-proc:none','-encoding','UTF-8','--release','25','-Xmaxerrs','1000','-sourcepath',str(empty),'-d',str(out),'-cp',cp,*map(str,files)]
a=out/'args.txt';a.write_text('\n'.join('"'+v.replace('\\','/')+'"' for v in args if not v.startswith('-J')),encoding='utf-8')
r=subprocess.run([r'C:\Program Files\Java\jdk-25.0.3\bin\javac.exe','-J-Duser.language=en','-J-Duser.country=US','@'+str(a)],stdout=subprocess.PIPE,stderr=subprocess.STDOUT)
s=r.stdout.decode('utf-8',errors='replace')
(root/'analysis/java/compile-common.log').write_text(s,encoding='utf-8')
print('Exit:',r.returncode)
print(s)
