import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

final class ResourceIndyProbe {
    public static void main(String[] args) throws Exception {
        Map<String,ClassNode> classes = new LinkedHashMap<>();
        try (ZipFile jar = new ZipFile(args[0])) {
            for (ZipEntry entry : Collections.list(jar.entries())) {
                if (!entry.getName().endsWith(".class")) continue;
                ClassNode cls = new ClassNode();
                new ClassReader(jar.getInputStream(entry).readAllBytes()).accept(cls,0);
                classes.put(cls.name,cls);
            }
        }
        MiniVM vm = new MiniVM(classes);
        ResourceIndyResolver resolver = new ResourceIndyResolver(vm,classes);
        System.out.println("initializationStops=" + vm.initializationStops);
        System.out.println("Object=" + resolver.typeDescriptor(1207698452692090L));
        int resolved = 0;
        for (ClassNode cls : classes.values()) for (MethodNode method : cls.methods) {
            for (AbstractInsnNode instruction : method.instructions) {
                if (!(instruction instanceof InvokeDynamicInsnNode indy) || !indy.bsm.getOwner().equals(ResourceIndyResolver.BOOTSTRAP)) continue;
                AbstractInsnNode prev = instruction.getPrevious();
                while (prev != null && prev.getOpcode() < 0) prev=prev.getPrevious();
                if (prev instanceof LdcInsnNode ldc && ldc.cst instanceof Long key) {
                    try {
                        System.out.println(cls.name + "." + method.name + "\t" + indy.name + "\t" + key + "\t" + resolver.resolve(indy.name,key).text());
                        resolved++;
                    } catch (Exception ex) { System.out.println("FAIL=" + ex); }
                    if (resolved >= 30) return;
                }
            }
        }
        System.out.println("resolved=" + resolved);
    }
}
