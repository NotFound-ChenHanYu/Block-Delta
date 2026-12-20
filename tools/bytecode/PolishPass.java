import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Restore source-level constant fields and the actual enum ordinal declaration order. */
public final class PolishPass implements Opcodes {
    public static void main(String[] args)throws Exception {
        Map<String,ClassNode> cs=IndyPass.read(Path.of(args[0]),false);ConstantPass.CI ci=new ConstantPass.CI(new MiniVM(cs));List<String> report=new ArrayList<>();
        for(ClassNode c:cs.values()) {
            Map<String,List<Object>> writes=new HashMap<>();Map<String,List<AbstractInsnNode>> sites=new HashMap<>();Map<String,MethodNode> siteOwners=new HashMap<>();Map<String,Integer> ordinals=new HashMap<>();
            for(MethodNode m:c.methods){if(m.instructions.size()==0)continue;m.maxStack=Math.max(512,m.maxStack);Frame<ConstantPass.CV>[] fs=new Analyzer<>(ci).analyze(c.name,m);AbstractInsnNode[] ns=m.instructions.toArray();for(int k=0;k<ns.length;k++){
                AbstractInsnNode n=ns[k];Frame<ConstantPass.CV> f=fs[k];if(f==null)continue;
                if(n instanceof FieldInsnNode x&&x.owner.equals(c.name)&&n.getOpcode()==PUTSTATIC){Object value=m.name.equals("<clinit>")?f.getStack(f.getStackSize()-1).constant():ConstantPass.UNKNOWN;writes.computeIfAbsent(x.name,j->new ArrayList<>()).add(value);sites.computeIfAbsent(x.name,j->new ArrayList<>()).add(n);siteOwners.put(x.name,m);}
                if((c.access&ACC_ENUM)!=0&&n instanceof MethodInsnNode x&&x.owner.equals(c.name)&&x.name.equals("<init>")){Type[] ts=Type.getArgumentTypes(x.desc);if(ts.length>=2&&ts[0].equals(Type.getType(String.class))&&ts[1].equals(Type.INT_TYPE)){Object name=f.getStack(f.getStackSize()-ts.length).constant(),ordinal=f.getStack(f.getStackSize()-ts.length+1).constant();if(name instanceof String sn&&ordinal instanceof Integer in)ordinals.put(sn,in);}}
            }}
            for(FieldNode field:c.fields)if((field.access&(ACC_STATIC|ACC_FINAL))==(ACC_STATIC|ACC_FINAL)&&Type.getType(field.desc).getSort()<=Type.DOUBLE&&writes.containsKey(field.name)){
                List<Object> vs=writes.get(field.name);Object value=vs.get(0);if(value==ConstantPass.UNKNOWN||value==null||vs.stream().anyMatch(v->!Objects.equals(v,value)))continue;
                field.value=value;for(AbstractInsnNode n:sites.get(field.name)){MethodNode m=siteOwners.get(field.name);m.instructions.set(n,new InsnNode(Type.getType(field.desc).getSize()==2?POP2:POP));}report.add("constant-field\t"+c.name+"."+field.name+"\t"+value);
            }
            if((c.access&ACC_ENUM)!=0){List<FieldNode> enums=c.fields.stream().filter(f->(f.access&ACC_ENUM)!=0).toList();if(enums.stream().allMatch(f->ordinals.containsKey(f.name))){List<FieldNode> ordered=new ArrayList<>(enums);ordered.sort(Comparator.comparingInt(f->ordinals.get(f.name)));for(FieldNode f:c.fields)if((f.access&ACC_ENUM)==0)ordered.add(f);c.fields=ordered;report.add("enum-order\t"+c.name+"\t"+ordinals);}else report.add("enum-order-unresolved\t"+c.name+"\t"+ordinals);}
        }
        try(ZipOutputStream out=new ZipOutputStream(Files.newOutputStream(Path.of(args[1])))){for(ClassNode c:cs.values()){ClassWriter w=new ClassWriter(0);c.accept(w);out.putNextEntry(new ZipEntry(c.name+".class"));out.write(w.toByteArray());out.closeEntry();}}
        Files.write(Path.of(args[1]+".polish.tsv"),report);System.out.println("Polished "+report.size()+" constant fields/enum declarations");
    }
}
