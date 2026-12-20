import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Repair only Code.max_stack using offline ASM frame analysis. */
final class ResourceMaxStack {
    public static void main(String[] args) throws Exception {
        Map<String,ClassNode> classes=IndyPass.read(Path.of(args[0]),false);
        List<String> report=new ArrayList<>();int changed=0;
        for(ClassNode cls:classes.values())for(MethodNode method:cls.methods) {
            if(method.instructions.size()==0)continue;
            int previous=method.maxStack;method.maxStack=Math.max(previous,512);
            Frame<BasicValue>[] frames=new Analyzer<>(new BasicInterpreter()).analyze(cls.name,method);
            int required=0;
            for(Frame<BasicValue> frame:frames) {
                if(frame==null)continue;int slots=0;
                for(int i=0;i<frame.getStackSize();i++)slots+=frame.getStack(i).getSize();
                required=Math.max(required,slots);
            }
            method.maxStack=Math.max(previous,required);
            if(method.maxStack!=previous){changed++;report.add(cls.name+"."+method.name+method.desc+"\t"+previous+" -> "+method.maxStack);}
        }
        try(ZipOutputStream output=new ZipOutputStream(Files.newOutputStream(Path.of(args[1])))) {
            for(ClassNode cls:classes.values()){ClassWriter writer=new ClassWriter(0);cls.accept(writer);output.putNextEntry(new ZipEntry(cls.name+".class"));output.write(writer.toByteArray());output.closeEntry();}
        }
        Files.write(Path.of(args[2]),report);System.out.println("Repaired max_stack in "+changed+" methods");
    }
}
