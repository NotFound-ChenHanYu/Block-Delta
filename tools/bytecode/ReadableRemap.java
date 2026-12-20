import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
import org.objectweb.asm.tree.*;

/** Rename the class graph, signatures, annotation targets, lambda handles and member references together. */
public final class ReadableRemap implements Opcodes {
    static final Map<String,String> names=new HashMap<>(),members=new HashMap<>();
    static final Map<String,ClassNode> classes=new LinkedHashMap<>();
    static String lookup(String owner,String name,String desc,Set<String> seen){
        if(!seen.add(owner))return name;String mapped=members.get(owner+"."+name+desc);if(mapped!=null)return mapped;
        ClassNode c=classes.get(owner);if(c!=null){if(c.superName!=null){String a=lookup(c.superName,name,desc,seen);if(!a.equals(name))return a;}for(String i:c.interfaces){String a=lookup(i,name,desc,seen);if(!a.equals(name))return a;}}
        return name;
    }
    static int widen(int a){return (a&(ACC_PUBLIC|ACC_PRIVATE|ACC_PROTECTED))==0?a|ACC_PUBLIC:a;}
    public static void main(String[] args)throws Exception {
        for(String row:Files.readAllLines(Path.of(args[2]))){if(row.isBlank()||row.startsWith("original\t")||row.startsWith("#"))continue;String[] cols=row.split("\t");names.put(cols[0],cols[1]);}
        if(args.length>3&&Files.exists(Path.of(args[3])))for(String row:Files.readAllLines(Path.of(args[3]))){if(row.isBlank()||row.startsWith("kind\t")||row.startsWith("#"))continue;String[] cols=row.split("\t");if(cols.length>=5)members.put(cols[1]+"."+cols[2]+cols[3],cols[4]);}
        try(ZipFile z=new ZipFile(args[0])){for(ZipEntry e:Collections.list(z.entries()))if(e.getName().endsWith(".class")){ClassNode c=new ClassNode();new ClassReader(z.getInputStream(e).readAllBytes()).accept(c,0);classes.put(c.name,c);}}
        // Flattened semantic packages no longer share the original JVM nestmate privileges.
        for(ClassNode c:classes.values())for(MethodNode m:c.methods)for(AbstractInsnNode n:m.instructions){
            if(n instanceof FieldInsnNode x&&!x.owner.equals(c.name)&&classes.containsKey(x.owner))for(FieldNode f:classes.get(x.owner).fields)if(f.name.equals(x.name)&&f.desc.equals(x.desc))f.access=(f.access&~(ACC_PRIVATE|ACC_PROTECTED))|ACC_PUBLIC;
            if(n instanceof MethodInsnNode x&&!x.owner.equals(c.name)&&classes.containsKey(x.owner))for(MethodNode target:classes.get(x.owner).methods)if(target.name.equals(x.name)&&target.desc.equals(x.desc))target.access=(target.access&~(ACC_PRIVATE|ACC_PROTECTED))|ACC_PUBLIC;
        }
        Remapper r=new Remapper(ASM9){public String map(String n){return names.getOrDefault(n,n);}public String mapMethodName(String o,String n,String d){return lookup(o,n,d,new HashSet<>());}public String mapFieldName(String o,String n,String d){return lookup(o,n,d,new HashSet<>());}public String mapRecordComponentName(String o,String n,String d){return lookup(o,n,d,new HashSet<>());}public Object mapValue(Object value){if(value instanceof String s){String match=names.get(s.replace('.','/'));if(match!=null)return s.indexOf('/')>=0?match:match.replace('/','.');}return super.mapValue(value);}};
        List<String> report=new ArrayList<>();
        try(ZipOutputStream out=new ZipOutputStream(Files.newOutputStream(Path.of(args[1])))){for(ClassNode c:classes.values()){
            if(c.name.startsWith("dev/jnic/")||c.name.startsWith("IiLIL1LiIilLliii1I11/")){report.add("replace-resource-protection\t"+c.name);continue;}
            if(names.getOrDefault(c.name,"").equals("blockdelta/internal/ObfuscatedLinkageBootstrap")){report.add("remove-unused-bootstrap\t"+c.name);continue;}
            c.fields.removeIf(f->f.name.equals("NOTUS_PROTECTION_NOTICE"));
            c.access=widen(c.access);for(FieldNode f:c.fields)f.access=widen(f.access);for(MethodNode m:c.methods){if(!m.name.equals("<clinit>"))m.access=widen(m.access);if(m.localVariables!=null)m.localVariables.clear();m.parameters=null;}
            for(InnerClassNode ic:c.innerClasses)ic.access=widen(ic.access);
            ClassNode target=new ClassNode();c.accept(new ClassRemapper(target,r));target.sourceFile=target.name.substring(target.name.lastIndexOf('/')+1).split("\\$")[0]+".java";
            // Obfuscator flattened nested class binary names but left stale display names.
            target.innerClasses.removeIf(ic->ic.name.startsWith("blockdelta/"));
            target.outerClass=null;target.outerMethod=null;target.outerMethodDesc=null;target.nestHostClass=null;target.nestMembers=null;
            if(target.recordComponents!=null&&!target.recordComponents.isEmpty()){
                String canonical="("+String.join("",target.recordComponents.stream().map(rc->rc.descriptor).toList())+")V";
                for(MethodNode m:target.methods)if(m.name.equals("<init>")&&m.desc.equals(canonical)){
                    m.parameters=new ArrayList<>();for(RecordComponentNode rc:target.recordComponents)m.parameters.add(new ParameterNode(rc.name,0));
                }
            }
            ClassWriter w=new ClassWriter(0);target.accept(w);out.putNextEntry(new ZipEntry(target.name+".class"));out.write(w.toByteArray());out.closeEntry();
        }}
        Files.write(Path.of(args[1]+".remap.txt"),report);System.out.println("Class mappings "+names.size()+", member mappings "+members.size());
    }
}
