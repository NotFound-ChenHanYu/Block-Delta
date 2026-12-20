import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/** Extract metadata without loading sample classes. */
public final class JavaMemberHints {
    static String q(String s) {
        if(s==null)return "null";
        StringBuilder b=new StringBuilder("\"");
        for(char c:s.toCharArray())switch(c){
            case '"' -> b.append("\\\"");case '\\'->b.append("\\\\");case '\n'->b.append("\\n");
            case '\r'->b.append("\\r");case '\t'->b.append("\\t");
            default -> {if(c<32)b.append(String.format("\\u%04x",(int)c));else b.append(c);}
        }
        return b.append('"').toString();
    }
    static String list(Collection<String> xs){return "["+String.join(",",xs.stream().map(JavaMemberHints::q).toList())+"]";}
    public static void main(String[] args)throws Exception{
        List<String> result=new ArrayList<>();
        try(ZipFile zip=new ZipFile(args[0])){
            for(var entries=zip.entries();entries.hasMoreElements();){
                var entry=entries.nextElement();if(!entry.getName().endsWith(".class"))continue;
                ClassNode cn=new ClassNode();new ClassReader(zip.getInputStream(entry).readAllBytes()).accept(cn,0);
                List<String> fields=new ArrayList<>(),methods=new ArrayList<>();
                for(FieldNode f:cn.fields)fields.add("{\"name\":"+q(f.name)+",\"desc\":"+q(f.desc)+",\"access\":"+f.access+",\"signature\":"+q(f.signature)+"}");
                for(MethodNode m:cn.methods){
                    List<String> reads=new ArrayList<>(),writes=new ArrayList<>(),calls=new ArrayList<>(),strings=new ArrayList<>(),types=new ArrayList<>(),ops=new ArrayList<>();
                    for(AbstractInsnNode insn:m.instructions){
                        if(insn.getOpcode()<0)continue;
                        ops.add(Integer.toString(insn.getOpcode()));
                        if(insn instanceof FieldInsnNode f){String v=f.owner+"."+f.name+":"+f.desc;if(f.getOpcode()==Opcodes.GETFIELD||f.getOpcode()==Opcodes.GETSTATIC)reads.add(v);else writes.add(v);}
                        if(insn instanceof MethodInsnNode c)calls.add(c.owner+"."+c.name+c.desc);
                        if(insn instanceof InvokeDynamicInsnNode c)calls.add("indy:"+c.name+c.desc+" bootstrap:"+c.bsm.getOwner()+"."+c.bsm.getName());
                        if(insn instanceof LdcInsnNode l&&l.cst instanceof String s)strings.add(s);
                        if(insn instanceof TypeInsnNode t)types.add(t.desc);
                    }
                    methods.add("{\"name\":"+q(m.name)+",\"desc\":"+q(m.desc)+",\"access\":"+m.access+",\"signature\":"+q(m.signature)+",\"reads\":"+list(reads)+",\"writes\":"+list(writes)+",\"calls\":"+list(calls)+",\"strings\":"+list(strings)+",\"types\":"+list(types)+",\"ops\":["+String.join(",",ops)+"]}");
                }
                result.add("{\"name\":"+q(cn.name)+",\"super\":"+q(cn.superName)+",\"interfaces\":"+list(cn.interfaces)+",\"access\":"+cn.access+",\"fields\":["+String.join(",",fields)+"],\"methods\":["+String.join(",",methods)+"]}");
            }
        }
        Files.writeString(Path.of(args[1]),"["+String.join(",\n",result)+"]");
        System.out.println("Extracted "+result.size()+" classes -> "+args[1]);
    }
}
