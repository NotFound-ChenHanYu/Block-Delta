import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Restore direct field/method instructions from the long-key indy table.
 * Arguments: original.jar input.jar output.jar report-directory [dependency.jar...]
 */
final class IndyPass implements Opcodes {
    static Map<String,ClassNode> read(Path file, boolean metadata) throws Exception {
        Map<String,ClassNode> result = new LinkedHashMap<>();
        try (ZipFile jar = new ZipFile(file.toFile())) {
            for (ZipEntry entry : Collections.list(jar.entries())) {
                if (!entry.getName().endsWith(".class") || entry.getName().startsWith("META-INF/versions/")) continue;
                ClassNode cls = new ClassNode();
                new ClassReader(jar.getInputStream(entry).readAllBytes()).accept(cls, metadata ? ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES : 0);
                result.put(cls.name,cls);
            }
        }
        return result;
    }
    static boolean reference(Type type) { return type.getSort()==Type.OBJECT || type.getSort()==Type.ARRAY; }
    static void adapt(InsnList out, Type source, Type target) {
        if (source.equals(target)) return;
        if (reference(source) && reference(target)) {
            if (!target.equals(Type.getType(Object.class))) out.add(new TypeInsnNode(CHECKCAST,target.getInternalName()));
            return;
        }
        if (reference(source) || reference(target)) throw new IllegalArgumentException("Boxing/unboxing conversion requires explicit proof: " + source + " -> " + target);
        int from=source.getSort(), to=target.getSort();
        if(from==Type.VOID || to==Type.VOID) throw new IllegalArgumentException("Void adaptation");
        if(from>=Type.BOOLEAN && from<=Type.INT) from=Type.INT;
        int categoryTo=to>=Type.BOOLEAN && to<=Type.INT ? Type.INT : to;
        if(from!=categoryTo) {
            int opcode=switch(from) {
                case Type.INT -> categoryTo==Type.LONG?I2L:categoryTo==Type.FLOAT?I2F:I2D;
                case Type.LONG -> categoryTo==Type.INT?L2I:categoryTo==Type.FLOAT?L2F:L2D;
                case Type.FLOAT -> categoryTo==Type.INT?F2I:categoryTo==Type.LONG?F2L:F2D;
                case Type.DOUBLE -> categoryTo==Type.INT?D2I:categoryTo==Type.LONG?D2L:D2F;
                default -> throw new IllegalArgumentException("Unexpected conversion");
            };
            out.add(new InsnNode(opcode));
        }
        if(to==Type.BOOLEAN) { out.add(new InsnNode(ICONST_1)); out.add(new InsnNode(IAND)); }
        else if(to==Type.BYTE) out.add(new InsnNode(I2B));
        else if(to==Type.SHORT) out.add(new InsnNode(I2S));
        else if(to==Type.CHAR) out.add(new InsnNode(I2C));
    }
    static InsnList direct(MethodNode method, int localBase, InvokeDynamicInsnNode indy, ResourceIndyResolver.Target target) {
        Type[] source=Type.getArgumentTypes(indy.desc);
        if(source.length==0 || !source[source.length-1].equals(Type.LONG_TYPE)) throw new IllegalArgumentException("Missing trailing long");
        List<Type> actual=new ArrayList<>();
        Type targetReturn;
        int opcode=target.opcode();
        if(opcode==GETFIELD || opcode==PUTFIELD || opcode==INVOKEVIRTUAL || opcode==INVOKEINTERFACE || opcode==INVOKESPECIAL) actual.add(Type.getObjectType(target.owner()));
        if(opcode==PUTFIELD || opcode==PUTSTATIC) { actual.add(Type.getType(target.descriptor())); targetReturn=Type.VOID_TYPE; }
        else if(opcode==GETFIELD || opcode==GETSTATIC) targetReturn=Type.getType(target.descriptor());
        else { actual.addAll(Arrays.asList(Type.getArgumentTypes(target.descriptor()))); targetReturn=Type.getReturnType(target.descriptor()); }
        if(actual.size()!=source.length-1) throw new IllegalArgumentException("Parameter count mismatch: " + indy.desc + " -> " + target);
        InsnList out=new InsnList();
        out.add(new InsnNode(POP2));
        int[] locals=new int[actual.size()];int nextLocal=localBase;
        for(int i=0;i<actual.size();i++){locals[i]=nextLocal;nextLocal+=source[i].getSize();}
        for(int i=actual.size()-1;i>=0;i--) out.add(new VarInsnNode(source[i].getOpcode(ISTORE),locals[i]));
        for(int i=0;i<actual.size();i++) {out.add(new VarInsnNode(source[i].getOpcode(ILOAD),locals[i]));adapt(out,source[i],actual.get(i));}
        if(opcode>=GETSTATIC && opcode<=PUTFIELD) out.add(new FieldInsnNode(opcode,target.owner(),target.name(),target.descriptor()));
        else out.add(new MethodInsnNode(opcode,target.owner(),target.name(),target.descriptor(),target.ownerIsInterface()));
        Type expectedReturn=Type.getReturnType(indy.desc);
        if(expectedReturn.getSort()==Type.VOID && targetReturn.getSort()!=Type.VOID) out.add(new InsnNode(targetReturn.getSize()==2?POP2:POP));
        else if(targetReturn.getSort()==Type.VOID && expectedReturn.getSort()!=Type.VOID) throw new IllegalArgumentException("Missing return value");
        else if(expectedReturn.getSort()!=Type.VOID) adapt(out,targetReturn,expectedReturn);
        method.maxLocals=Math.max(method.maxLocals,nextLocal);
        return out;
    }
    public static void main(String[] args) throws Exception {
        Map<String,ClassNode> original=read(Path.of(args[0]),false);
        Map<String,ClassNode> input=read(Path.of(args[1]),false);
        Map<String,ClassNode> metadata=new LinkedHashMap<>(original);
        for(int i=4;i<args.length;i++) metadata.putAll(read(Path.of(args[i]),true));
        MiniVM vm=new MiniVM(original);
        ResourceIndyResolver resolver=new ResourceIndyResolver(vm,metadata);
        if(vm.initializationStops.containsKey(ResourceIndyResolver.BOOTSTRAP)) throw new IllegalStateException(vm.initializationStops.toString());
        ConstantPass.CI interpreter=new ConstantPass.CI(vm);
        List<String> events=new ArrayList<>(),errors=new ArrayList<>(),unresolved=new ArrayList<>();
        int total=0;
        for(ClassNode cls:input.values()) {
            int count=0;
            for(MethodNode method:cls.methods) {
                if(method.instructions.size()==0)continue;
                AbstractInsnNode[] instructions=method.instructions.toArray();
                Frame<ConstantPass.CV>[] frames;
                try {frames=new Analyzer<>(interpreter).analyze(cls.name,method);}
                catch(Throwable ex){errors.add(cls.name+"."+method.name+method.desc+"\t"+ex);continue;}
                int localBase=method.maxLocals;
                for(int i=0;i<instructions.length;i++) {
                    if(!(instructions[i] instanceof InvokeDynamicInsnNode indy) || !indy.bsm.getOwner().equals(ResourceIndyResolver.BOOTSTRAP))continue;
                    Frame<ConstantPass.CV> frame=frames[i];
                    Object key=ConstantPass.UNKNOWN;
                    if(frame!=null) key=frame.getStack(frame.getStackSize()-1).constant();
                    else {
                        AbstractInsnNode previous=indy.getPrevious();
                        while(previous!=null && previous.getOpcode()<0)previous=previous.getPrevious();
                        if(previous instanceof LdcInsnNode literal && literal.cst instanceof Long) key=literal.cst;
                        else continue;
                    }
                    if(!(key instanceof Long)){unresolved.add(cls.name+"."+method.name+method.desc+"\t"+i+"\tunknown long key");continue;}
                    try {
                        ResourceIndyResolver.Target target=resolver.resolve(indy.name,(Long)key);
                        InsnList replacement=direct(method,localBase,indy,target);
                        method.instructions.insertBefore(indy,replacement);method.instructions.remove(indy);
                        events.add(cls.name+"\t"+method.name+method.desc+"\t"+i+"\t"+key+"\t"+target.text());count++;
                    } catch(Throwable ex){errors.add(cls.name+"."+method.name+method.desc+"\t"+i+"\t"+ex);}
                }
            }
            total+=count;
            if(count>0)System.out.println(cls.name+" "+count);
        }
        try(ZipOutputStream out=new ZipOutputStream(Files.newOutputStream(Path.of(args[2])))) {
            for(ClassNode cls:input.values()) {ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);cls.accept(writer);out.putNextEntry(new ZipEntry(cls.name+".class"));out.write(writer.toByteArray());out.closeEntry();}
        }
        Path report=Path.of(args[3]);Files.createDirectories(report);
        Files.write(report.resolve("indy-replacements.tsv"),events);
        Files.write(report.resolve("indy-errors.txt"),errors);
        Files.write(report.resolve("indy-unresolved.txt"),unresolved);
        System.out.println("Indy replacements="+total+" errors="+errors.size()+" unresolved="+unresolved.size());
    }
}
