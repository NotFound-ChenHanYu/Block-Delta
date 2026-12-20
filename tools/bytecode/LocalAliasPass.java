import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Remove spill aliases inside basic blocks; preserve every evaluated side effect. */
public final class LocalAliasPass implements Opcodes {
    static int process(String owner,MethodNode m)throws Exception{
        if(m.instructions.size()==0)return 0;m.maxStack=Math.max(512,m.maxStack);
        AbstractInsnNode[] ns=m.instructions.toArray();Frame<SourceValue>[] fs=new Analyzer<>(new SourceInterpreter()).analyze(owner,m);IdentityHashMap<AbstractInsnNode,Integer> ix=new IdentityHashMap<>();int[] block=new int[ns.length];int b=0;
        for(int j=0;j<ns.length;j++){if(ns[j] instanceof LabelNode)b++;block[j]=b;ix.put(ns[j],j);if(ns[j] instanceof JumpInsnNode||ns[j] instanceof LookupSwitchInsnNode||ns[j] instanceof TableSwitchInsnNode)b++;}
        int changed=0;
        for(int j=0;j<ns.length;j++)if(ns[j] instanceof VarInsnNode load&&load.getOpcode()>=ILOAD&&load.getOpcode()<=ALOAD&&fs[j]!=null){
            SourceValue value=fs[j].getLocal(load.var);if(value==null||value.insns.size()!=1)continue;AbstractInsnNode def=value.insns.iterator().next();Integer di=ix.get(def);if(!(def instanceof VarInsnNode store)||di==null||block[di]!=block[j]||store.getOpcode()<ISTORE||store.getOpcode()>ASTORE||fs[di]==null)continue;
            SourceValue input=fs[di].getStack(fs[di].getStackSize()-1);if(input.insns.size()!=1)continue;AbstractInsnNode producer=input.insns.iterator().next();Integer pi=ix.get(producer);if(pi==null||block[pi]!=block[j])continue;
            boolean safe=ConstantPass.literal(producer);
            if(producer instanceof VarInsnNode original&&original.getOpcode()==load.getOpcode()&&original.var!=load.var){safe=true;for(int k=pi+1;k<j;k++){AbstractInsnNode n=ns[k];if(n instanceof VarInsnNode v&&v.var==original.var&&v.getOpcode()>=ISTORE&&v.getOpcode()<=ASTORE||n instanceof IincInsnNode inc&&inc.var==original.var)safe=false;}}
            if(safe){m.instructions.set(load,producer.clone(new HashMap<>()));changed++;}
        }
        Set<Integer> read=new HashSet<>();for(AbstractInsnNode n:m.instructions){if(n instanceof VarInsnNode v&&v.getOpcode()>=ILOAD&&v.getOpcode()<=ALOAD)read.add(v.var);if(n instanceof IincInsnNode v)read.add(v.var);}
        for(AbstractInsnNode n:m.instructions.toArray())if(n instanceof VarInsnNode v&&v.getOpcode()>=ISTORE&&v.getOpcode()<=ASTORE&&!read.contains(v.var)){m.instructions.set(n,new InsnNode(v.getOpcode()==LSTORE||v.getOpcode()==DSTORE?POP2:POP));changed++;}
        boolean again=true;while(again){again=false;for(AbstractInsnNode n:m.instructions.toArray())if(n.getOpcode()==POP||n.getOpcode()==POP2){AbstractInsnNode p=ConstantPass.previous(n);if(p==null)continue;boolean pure=ConstantPass.literal(p)||p instanceof VarInsnNode v&&v.getOpcode()>=ILOAD&&v.getOpcode()<=ALOAD;int size=p instanceof LdcInsnNode x&&(x.cst instanceof Long||x.cst instanceof Double)||p.getOpcode()==LCONST_0||p.getOpcode()==LCONST_1||p.getOpcode()==DCONST_0||p.getOpcode()==DCONST_1||p.getOpcode()==LLOAD||p.getOpcode()==DLOAD?2:1;if(pure&&size==(n.getOpcode()==POP2?2:1)){m.instructions.remove(p);m.instructions.remove(n);changed++;again=true;}}}
        return changed;
    }
    public static void main(String[] args)throws Exception{
        Map<String,ClassNode> cs=IndyPass.read(Path.of(args[0]),false);List<String> errors=new ArrayList<>();int total=0;
        for(int round=0;round<12;round++){int changes=0;for(ClassNode c:cs.values())for(MethodNode m:c.methods)try{changes+=process(c.name,m);}catch(Throwable ex){errors.add(c.name+"."+m.name+m.desc+" "+ex);}total+=changes;if(changes==0)break;}
        try(ZipOutputStream out=new ZipOutputStream(Files.newOutputStream(Path.of(args[1])))){for(ClassNode c:cs.values()){ClassWriter w=new ClassWriter(0);c.accept(w);out.putNextEntry(new ZipEntry(c.name+".class"));out.write(w.toByteArray());out.closeEntry();}}
        Files.write(Path.of(args[1]+".errors.txt"),errors);System.out.println("Simplified "+total+" spill aliases/dead stores; errors "+errors.size());
    }
}
