import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Remove decryptor machinery only after all application references have disappeared. */
public final class CleanPass implements Opcodes {
    static String key(String o,String n,String d){return o+"."+n+d;}
    static List<Handle> handles(AbstractInsnNode n){List<Handle> h=new ArrayList<>();if(n instanceof InvokeDynamicInsnNode x){h.add(x.bsm);for(Object a:x.bsmArgs)if(a instanceof Handle v)h.add(v);}if(n instanceof LdcInsnNode x&&x.cst instanceof Handle v)h.add(v);return h;}
    static int prune(String owner,MethodNode m)throws Exception {
        if(m.instructions.size()==0)return 0;
        m.maxStack=Math.max(m.maxStack,256);
        AbstractInsnNode[] ns=m.instructions.toArray();Frame<BasicValue>[] fs=new Analyzer<>(new BasicInterpreter()).analyze(owner,m);int changes=0;
        for(int j=0;j<ns.length;j++)if(fs[j]==null && ns[j].getOpcode()>=0){m.instructions.remove(ns[j]);changes++;}
        for(AbstractInsnNode n:m.instructions.toArray())if(n instanceof FrameNode)m.instructions.remove(n);
        IdentityHashMap<AbstractInsnNode,Integer> index=new IdentityHashMap<>();int p=0;for(AbstractInsnNode n:m.instructions)index.put(n,p++);
        m.tryCatchBlocks.removeIf(t->{Integer a=index.get(t.start),b=index.get(t.end);if(a==null||b==null||a>=b)return true;for(AbstractInsnNode n=t.start;n!=null&&n!=t.end;n=n.getNext())if(n.getOpcode()>=0)return false;return true;});
        if(m.localVariables!=null)m.localVariables.clear();
        // A handler that immediately rethrows the same throwable changes no observable semantics.
        m.tryCatchBlocks.removeIf(t->{AbstractInsnNode n=t.handler.getNext();while(n!=null&&n.getOpcode()<0)n=n.getNext();if(n==null)return false;if(n.getOpcode()==ATHROW)return true;if(!(n instanceof VarInsnNode st)||n.getOpcode()!=ASTORE)return false;int var=st.var;n=n.getNext();while(n!=null&&n.getOpcode()<0)n=n.getNext();if(!(n instanceof VarInsnNode ld)||n.getOpcode()!=ALOAD||ld.var!=var)return false;n=n.getNext();while(n!=null&&n.getOpcode()<0)n=n.getNext();return n!=null&&n.getOpcode()==ATHROW;});
        return changes;
    }
    public static void main(String[] args)throws Exception {
        Map<String,ClassNode> cs=new LinkedHashMap<>();try(ZipFile z=new ZipFile(args[0])){for(ZipEntry e:Collections.list(z.entries()))if(e.getName().endsWith(".class")){ClassNode c=new ClassNode();new ClassReader(z.getInputStream(e).readAllBytes()).accept(c,0);cs.put(c.name,c);}}
        MiniVM vm=new MiniVM(cs);for(ClassNode c:cs.values()){vm.steps=0;vm.initialize(c.name);}
        Set<String> candidates=new HashSet<>();for(ClassNode c:cs.values())for(MethodNode m:c.methods)if(ConstantPass.helper(m.desc)&&(m.access&ACC_PRIVATE)!=0)candidates.add(key(c.name,m.name,m.desc));
        // Static per-class crypto initializer/helper closure.
        boolean again=true;while(again){again=false;for(ClassNode c:cs.values())for(MethodNode m:c.methods)if(candidates.contains(key(c.name,m.name,m.desc)))for(AbstractInsnNode n:m.instructions)if(n instanceof MethodInsnNode x&&x.owner.equals(c.name)&&x.getOpcode()==INVOKESTATIC){MethodNode target=c.methods.stream().filter(a->a.name.equals(x.name)&&a.desc.equals(x.desc)).findFirst().orElse(null);if(target!=null&&(target.access&ACC_PRIVATE)!=0)again|=candidates.add(key(c.name,x.name,x.desc));}}
        // Retain every candidate still used by a real application method.
        again=true;while(again){again=false;for(ClassNode c:cs.values())for(MethodNode m:c.methods)if(!candidates.contains(key(c.name,m.name,m.desc)))for(AbstractInsnNode n:m.instructions){if(n instanceof MethodInsnNode x)again|=candidates.remove(key(x.owner,x.name,x.desc));for(Handle h:handles(n))again|=candidates.remove(key(h.getOwner(),h.getName(),h.getDesc()));}}
        List<String> report=new ArrayList<>(),errors=new ArrayList<>();int methods=0,fields=0,insns=0;
        for(ClassNode c:cs.values()) {
            Set<String> cryptoFields=new HashSet<>(),businessFields=new HashSet<>();
            for(MethodNode m:c.methods)for(AbstractInsnNode n:m.instructions)if(n instanceof FieldInsnNode x&&x.owner.equals(c.name)){if(candidates.contains(key(c.name,m.name,m.desc)))cryptoFields.add(x.name);else if(!m.name.equals("<clinit>"))businessFields.add(x.name);}
            cryptoFields.removeAll(businessFields);
            for(FieldNode f:c.fields)if((f.access&(ACC_PRIVATE|ACC_STATIC))==(ACC_PRIVATE|ACC_STATIC)&&!businessFields.contains(f.name)&&f.name.matches("[iIlL1]{18,24}")&&(f.desc.startsWith("[")||f.desc.equals("Ljava/lang/String;")||f.desc.equals("Ljava/lang/Object;")))cryptoFields.add(f.name);
            MethodNode cl=c.methods.stream().filter(m->m.name.equals("<clinit>")).findFirst().orElse(null);
            if(cl!=null&&!cryptoFields.isEmpty()) {
                List<AbstractInsnNode> trace=vm.initializationTrace.getOrDefault(c.name,List.of());int last=-1;boolean safe=true;
                for(int j=0;j<trace.size();j++)if(trace.get(j) instanceof FieldInsnNode x&&x.getOpcode()==PUTSTATIC&&x.owner.equals(c.name)&&cryptoFields.contains(x.name))last=j;
                for(int j=0;j<=last;j++)if(trace.get(j) instanceof FieldInsnNode x&&x.getOpcode()==PUTSTATIC&&(!x.owner.equals(c.name)||!cryptoFields.contains(x.name)))safe=false;
                if(last>=0&&last+1<trace.size()&&safe){AbstractInsnNode next=trace.get(last+1);LabelNode start=new LabelNode();cl.instructions.insertBefore(next,start);cl.instructions.insert(new JumpInsnNode(GOTO,start));report.add("trim-clinit\t"+c.name+"\t"+last+" interpreted steps");}
            }
            for(MethodNode m:c.methods)try{insns+=prune(c.name,m);}catch(Throwable ex){errors.add(c.name+"."+m.name+m.desc+" "+ex);}
            for(MethodNode m:new ArrayList<>(c.methods))if(candidates.contains(key(c.name,m.name,m.desc))){c.methods.remove(m);methods++;report.add("remove-method\t"+key(c.name,m.name,m.desc));}
            Set<String> liveFields=new HashSet<>();for(MethodNode m:c.methods)for(AbstractInsnNode n:m.instructions)if(n instanceof FieldInsnNode x&&x.owner.equals(c.name))liveFields.add(x.name);
            for(FieldNode f:new ArrayList<>(c.fields))if(cryptoFields.contains(f.name)&&!liveFields.contains(f.name)){c.fields.remove(f);fields++;report.add("remove-field\t"+c.name+"."+f.name);}
        }
        try(ZipOutputStream out=new ZipOutputStream(Files.newOutputStream(Path.of(args[1])))){for(ClassNode c:cs.values()){ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);out.putNextEntry(new ZipEntry(c.name+".class"));out.write(w.toByteArray());out.closeEntry();}}
        Path p=Path.of(args[2]);Files.createDirectories(p);Files.write(p.resolve("cleanup.tsv"),report);Files.write(p.resolve("cleanup-errors.txt"),errors);System.out.println("Removed "+methods+" methods, "+fields+" fields, "+insns+" unreachable instructions; errors "+errors.size());
    }
}
