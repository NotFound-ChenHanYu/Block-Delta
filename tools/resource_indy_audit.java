import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

final class ResourceIndyAudit {
    public static void main(String[] args) throws Exception {
        List<String> remaining = new ArrayList<>(), errors = new ArrayList<>();
        Map<String,Integer> bootstrapCounts = new TreeMap<>();
        int methods = 0;
        try(ZipFile jar=new ZipFile(args[0])) {
            for(ZipEntry entry:Collections.list(jar.entries())) {
                if(!entry.getName().endsWith(".class")) continue;
                ClassNode cls=new ClassNode();new ClassReader(jar.getInputStream(entry).readAllBytes()).accept(cls,0);
                for(MethodNode method:cls.methods) {
                    if(method.instructions.size()==0)continue;methods++;
                    for(AbstractInsnNode insn:method.instructions) {
                        if(insn instanceof InvokeDynamicInsnNode indy) {
                            bootstrapCounts.merge(indy.bsm.getOwner(),1,Integer::sum);
                            if(indy.bsm.getOwner().equals(ResourceIndyResolver.BOOTSTRAP)) remaining.add(cls.name+"."+method.name+method.desc+"\t"+indy.name+indy.desc);
                        }
                    }
                    try{new Analyzer<>(new BasicInterpreter()).analyze(cls.name,method);}
                    catch(Exception ex){errors.add(cls.name+"."+method.name+method.desc+"\t"+ex);}
                }
            }
        }
        Path out=Path.of(args[1]);Files.createDirectories(out);
        Files.write(out.resolve("remaining-custom-indy.txt"),remaining);
        Files.write(out.resolve("basic-analyzer-errors.txt"),errors);
        Files.write(out.resolve("bootstrap-counts.txt"),bootstrapCounts.entrySet().stream().map(Object::toString).toList());
        System.out.println("methods="+methods+" remaining custom indy="+remaining.size()+" ASM analyzer errors="+errors.size()+" bootstraps="+bootstrapCounts);
    }
}
