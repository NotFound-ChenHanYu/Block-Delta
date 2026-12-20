import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Prove mutually guarded zero markers by induction over every method.
 * Assume initial zero, simplify constant branches, then require every reachable
 * store to the marker group to store zero. Any unknown/nonzero store rejects
 * the entire group and produces no output JAR.
 */
final class MarkerPass implements Opcodes {
    public static void main(String[] args) throws Exception {
        Map<String,ClassNode> classes=IndyPass.read(Path.of(args[0]),false);
        Map<String,FieldNode> candidates=new LinkedHashMap<>();
        for(ClassNode cls:classes.values())for(FieldNode field:cls.fields) {
            if((field.access&ACC_STATIC)!=0 && field.desc.equals("I") && field.name.equals("i1lLlLiLi1ll1Ii1LLi1") && (field.value==null || field.value.equals(0))) candidates.put(cls.name+"."+field.name,field);
        }
        MiniVM vm=new MiniVM(classes);
        ConstantPass.CI interpreter=new ConstantPass.CI(vm);
        for(String key:candidates.keySet())interpreter.invariantFields.put(key,0);
        List<String> report=new ArrayList<>(),events=new ArrayList<>(),errors=new ArrayList<>();
        report.add("Candidate zero marker group: "+candidates.keySet());
        int branches=0;
        for(int pass=0;pass<4;pass++) {
            int changed=0;
            for(ClassNode cls:classes.values())for(MethodNode method:cls.methods) {
                if(method.instructions.size()==0)continue;
                method.maxStack=Math.max(method.maxStack,256);
                try {changed+=ConstantPass.process(cls.name,method,interpreter,events);}
                catch(Throwable ex){errors.add(cls.name+"."+method.name+method.desc+" "+ex);}
            }
            report.add("Simplification pass "+pass+": "+changed);branches+=changed;
            if(changed==0)break;
        }
        int unreachableWrites=0, zeroWrites=0;boolean proved=errors.isEmpty();
        for(ClassNode cls:classes.values())for(MethodNode method:cls.methods) {
            if(method.instructions.size()==0)continue;
            Frame<ConstantPass.CV>[] frames;
            try {frames=new Analyzer<>(interpreter).analyze(cls.name,method);}
            catch(Throwable ex){errors.add(cls.name+"."+method.name+method.desc+" "+ex);proved=false;continue;}
            AbstractInsnNode[] instructions=method.instructions.toArray();
            for(int i=0;i<instructions.length;i++) if(instructions[i] instanceof FieldInsnNode field && field.getOpcode()==PUTSTATIC && candidates.containsKey(field.owner+"."+field.name)) {
                Frame<ConstantPass.CV> frame=frames[i];
                String where=cls.name+"."+method.name+method.desc+"@"+i+" -> "+field.owner+"."+field.name;
                if(frame==null){report.add("UNREACHABLE WRITE "+where);unreachableWrites++;}
                else {
                    Object value=frame.getStack(frame.getStackSize()-1).constant();
                    if(value instanceof Integer integer && integer==0){report.add("ZERO WRITE "+where);zeroWrites++;}
                    else {report.add("REJECTED WRITE "+where+" value="+value);proved=false;}
                }
            }
        }
        report.add("Group proved="+proved+" unreachableWrites="+unreachableWrites+" zeroWrites="+zeroWrites+" analyzerErrors="+errors.size());
        report.addAll(errors);
        Path reportFile=Path.of(args[2]);Files.createDirectories(reportFile.getParent());Files.write(reportFile,report);
        System.out.println(report.get(report.size()-1));
        if(!proved)throw new IllegalStateException("Marker group proof failed; no output written");
        int reads=0;
        for(ClassNode cls:classes.values())for(MethodNode method:cls.methods)for(AbstractInsnNode insn:method.instructions.toArray()) {
            if(insn instanceof FieldInsnNode field && field.getOpcode()==GETSTATIC && candidates.containsKey(field.owner+"."+field.name)) {method.instructions.set(field,new InsnNode(ICONST_0));reads++;}
        }
        try(ZipOutputStream output=new ZipOutputStream(Files.newOutputStream(Path.of(args[1])))) {
            for(ClassNode cls:classes.values()){ClassWriter writer=new ClassWriter(0);cls.accept(writer);output.putNextEntry(new ZipEntry(cls.name+".class"));output.write(writer.toByteArray());output.closeEntry();}
        }
        System.out.println("Proved "+candidates.size()+" zero markers; replaced "+reads+" reads; simplified "+branches+" branches/calls");
    }
}
