import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.util.Printer;

final class ResourceMarkerAudit implements Opcodes {
    public static void main(String[] args) throws Exception {
        Map<String,ClassNode> classes=IndyPass.read(Path.of(args[0]),false);
        Map<String,List<String>> reads=new LinkedHashMap<>(),writes=new LinkedHashMap<>();
        for(ClassNode cls:classes.values())for(MethodNode method:cls.methods) {
            AbstractInsnNode[] insns=method.instructions.toArray();
            for(int i=0;i<insns.length;i++) if(insns[i] instanceof FieldInsnNode field && (field.getOpcode()==GETSTATIC || field.getOpcode()==PUTSTATIC) && field.desc.length()==1) {
                String key=field.owner+"."+field.name+":"+field.desc;
                String context=cls.name+"."+method.name+method.desc+"@"+i;
                if(field.getOpcode()==PUTSTATIC) {
                    StringBuilder detail=new StringBuilder(context);
                    for(int j=Math.max(0,i-12);j<Math.min(insns.length,i+5);j++) {
                        AbstractInsnNode n=insns[j]; if(n.getOpcode()<0)continue;
                        detail.append("\n ").append(j).append(' ').append(Printer.OPCODES[n.getOpcode()]);
                        if(n instanceof LdcInsnNode x)detail.append(' ').append(x.cst);
                        if(n instanceof VarInsnNode x)detail.append(' ').append(x.var);
                        if(n instanceof MethodInsnNode x)detail.append(' ').append(x.owner).append('.').append(x.name).append(x.desc);
                        if(n instanceof FieldInsnNode x)detail.append(' ').append(x.owner).append('.').append(x.name).append(':').append(x.desc);
                    }
                    writes.computeIfAbsent(key,k->new ArrayList<>()).add(detail.toString());
                }else reads.computeIfAbsent(key,k->new ArrayList<>()).add(context);
            }
        }
        List<String> report=new ArrayList<>();
        for(var e:reads.entrySet()) {
            List<String> ws=writes.getOrDefault(e.getKey(),List.of());
            report.add("FIELD "+e.getKey()+" reads="+e.getValue().size()+" writes="+ws.size());report.addAll(ws);
        }
        Files.write(Path.of(args[1]),report);
        System.out.println("Read fields="+reads.size()+" written fields="+writes.size()+" neverwritten="+reads.keySet().stream().filter(k->!writes.containsKey(k)).count());
    }
}
