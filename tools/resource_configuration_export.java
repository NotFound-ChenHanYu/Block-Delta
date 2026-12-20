import java.nio.file.*;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

final class ConfigurationExport {
    static String q(String s){return "\""+s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","\\r").replace("\t","\\t")+"\"";}
    public static void main(String[] args)throws Exception {
        ClassNode cls=new ClassNode();new ClassReader(Files.readAllBytes(Path.of(args[0]))).accept(cls,0);
        List<String> methods=new ArrayList<>();
        for(MethodNode m:cls.methods) {
            AbstractInsnNode[] ins=m.instructions.toArray();Map<AbstractInsnNode,Integer> indices=new IdentityHashMap<>();for(int i=0;i<ins.length;i++)indices.put(ins[i],i);
            List<String> output=new ArrayList<>();
            for(AbstractInsnNode n:ins) {
                List<String> p=new ArrayList<>();p.add("\"op\":"+n.getOpcode());
                if(n instanceof VarInsnNode x)p.add("\"var\":"+x.var);
                if(n instanceof IntInsnNode x)p.add("\"value\":"+x.operand);
                if(n instanceof LdcInsnNode x){p.add("\"value\":"+(x.cst instanceof Number?x.cst:q(x.cst.toString())));p.add("\"constantType\":"+q(x.cst.getClass().getSimpleName()));}
                if(n instanceof IincInsnNode x){p.add("\"var\":"+x.var);p.add("\"increment\":"+x.incr);}
                if(n instanceof JumpInsnNode x)p.add("\"target\":"+indices.get(x.label));
                if(n instanceof FieldInsnNode x){p.add("\"owner\":"+q(x.owner));p.add("\"name\":"+q(x.name));p.add("\"desc\":"+q(x.desc));}
                if(n instanceof MethodInsnNode x){p.add("\"owner\":"+q(x.owner));p.add("\"name\":"+q(x.name));p.add("\"desc\":"+q(x.desc));}
                if(n instanceof TypeInsnNode x)p.add("\"type\":"+q(x.desc));
                if(n instanceof InvokeDynamicInsnNode x){p.add("\"name\":"+q(x.name));p.add("\"desc\":"+q(x.desc));p.add("\"bootstrap\":"+q(x.bsm.getOwner()));if(x.bsm.getOwner().equals("java/lang/invoke/LambdaMetafactory")){Handle h=(Handle)x.bsmArgs[1];p.add("\"lambda\":"+q(h.getOwner()+"."+h.getName()+h.getDesc()));}else p.add("\"recipe\":"+q(x.bsmArgs[0].toString().replace("\u0001","{arg}")));}
                if(n instanceof TableSwitchInsnNode x){p.add("\"min\":"+x.min);p.add("\"max\":"+x.max);p.add("\"default\":"+indices.get(x.dflt));p.add("\"targets\":"+x.labels.stream().map(indices::get).toList());}
                output.add("{"+String.join(",",p)+"}");
            }
            methods.add(q(m.name+m.desc)+":["+String.join(",",output)+"]");
        }
        Files.writeString(Path.of(args[1]),"{"+String.join(",",methods)+"}");
    }
}
