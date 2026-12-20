import java.nio.file.*;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Recover compiler-generated enum switch tables from actual IASTORE values. */
public final class SwitchTableSource implements Opcodes {
    public static void main(String[] args)throws Exception {
        Map<String,ClassNode> cs=IndyPass.read(Path.of(args[0]),false);ConstantPass.CI ci=new ConstantPass.CI(new MiniVM(cs));List<String> mapping=new ArrayList<>();
        for(ClassNode c:cs.values())if(c.name.startsWith("blockdelta/internal/")&&c.name.endsWith("SwitchTable")){
            Map<String,List<String>> stores=new LinkedHashMap<>();Map<String,String> enumTypes=new HashMap<>();
            for(MethodNode m:c.methods){if(!m.name.equals("<clinit>"))continue;m.maxStack=512;AbstractInsnNode[] ns=m.instructions.toArray();Frame<ConstantPass.CV>[] fs=new Analyzer<>(ci).analyze(c.name,m);for(int j=0;j<ns.length;j++)if(ns[j].getOpcode()==IASTORE&&fs[j]!=null){FieldInsnNode array=null,constant=null;for(int k=Math.max(0,j-160);k<j;k++)if(ns[k] instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC){if(f.owner.equals(c.name)&&f.desc.equals("[I"))array=f;else if(cs.containsKey(f.owner) && (cs.get(f.owner).access & ACC_ENUM)!=0)constant=f;}Object value=fs[j].getStack(fs[j].getStackSize()-1).constant(); if(!(value instanceof Integer)){ ci.vm.steps=0; ci.vm.initialize(c.name); Object[] locals=ci.vm.initializationLocals.get(c.name); for(int k=Math.max(0,j-8);k<j;k++)if(ns[k].getOpcode()==LALOAD){Object subscript=fs[k].getStack(fs[k].getStackSize()-1).constant(); for(int p=k-1;p>=Math.max(0,k-4);p--)if(ns[p] instanceof VarInsnNode v && v.getOpcode()==ALOAD && locals!=null && locals[v.var] instanceof long[] table && subscript instanceof Integer index){value=(int)table[index];break;}}}if(array==null||constant==null||!(value instanceof Integer))throw new IllegalStateException("Unresolved enum store "+c.name+" "+j);stores.computeIfAbsent(array.name,k->new ArrayList<>()).add(constant.owner.replace('/','.')+"."+constant.name+".ordinal()] = "+value+";");enumTypes.put(array.name,constant.owner.replace('/','.'));}}
            String simple=c.name.substring(c.name.lastIndexOf('/')+1),semantic=simple.contains("LimbBone")?"INDEX_BY_BONE":simple.contains("Effect")?"INDEX_BY_EFFECT":"INDEX_BY_KIND";StringBuilder source=new StringBuilder("package blockdelta.internal;\n\n/** Compiler enum dispatch table recovered from bytecode. */\npublic final class "+simple+" {\n");
            for(var entry:stores.entrySet()){source.append("    public static final int[] ").append(semantic).append(" = new int[").append(enumTypes.get(entry.getKey())).append(".values().length];\n");mapping.add(c.name.replace('/','.')+"\t"+entry.getKey()+"\t"+semantic);}
            source.append("    static {\n");for(var entry:stores.entrySet())for(String statement:entry.getValue())source.append("        ").append(semantic).append("[").append(statement).append("\n");source.append("    }\n    private "+simple+"() {}\n}\n");Path output=Path.of(args[1]).resolve(c.name+".java");Files.createDirectories(output.getParent());Files.writeString(output,source);System.out.println(simple+" "+stores.values().stream().mapToInt(List::size).sum()+" enum entries");
        }
        Files.write(Path.of(args[2]),mapping);
    }
}
