import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.util.*;

/** Offline class inspection. Never defines or initializes inspected classes. */
public final class Inspect {
    public static void main(String[] args) throws Exception {
        try (ZipFile zip = new ZipFile(args[0])) {
            byte[] data = zip.getInputStream(zip.getEntry(args[1] + ".class")).readAllBytes();
            ClassNode c = new ClassNode(); new ClassReader(data).accept(c, 0);
            System.out.println("CLASS " + c.name + " RECORD " + (c.recordComponents==null?"none":c.recordComponents.stream().map(x->x.name+":"+x.descriptor).toList()));
            for(FieldNode f:c.fields)System.out.println("FIELD "+f.name+":"+f.desc);
            for (MethodNode m : c.methods) {
                if (args.length > 2 && !m.name.equals(args[2])) continue;
                System.out.println("METHOD " + c.name + "." + m.name + m.desc);
                Textifier t = new Textifier(); m.accept(new TraceMethodVisitor(t));
                PrintWriter writer = new PrintWriter(System.out, true); t.print(writer); writer.flush();
            }
        }
    }
}
