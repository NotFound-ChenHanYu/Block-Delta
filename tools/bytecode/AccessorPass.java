import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Collapse synthetic field thunks into actual field operations. */
public final class AccessorPass implements Opcodes {
    static String key(String o,String n,String d){return o+"."+n+d;}
    public static void main(String[] args)throws Exception {
        Map<String,ClassNode> cs=new LinkedHashMap<>();try(ZipFile z=new ZipFile(args[0])){for(ZipEntry e:Collections.list(z.entries()))if(e.getName().endsWith(".class")){ClassNode c=new ClassNode();new ClassReader(z.getInputStream(e).readAllBytes()).accept(c,0);cs.put(c.name,c);}}
        Map<String,FieldInsnNode> accessors=new HashMap<>();Set<String> identities=new HashSet<>();
        Map<String,MethodNode> forwarders=new HashMap<>();
        for(ClassNode c:cs.values())for(MethodNode m:c.methods)if((m.access&ACC_STATIC)!=0&&!m.name.equals("<clinit>")){
            List<AbstractInsnNode> ops=new ArrayList<>();for(AbstractInsnNode n:m.instructions)if(n.getOpcode()>=0)ops.add(n);
            if((m.access&ACC_SYNTHETIC)!=0&&ops.size()<=32&&!ops.isEmpty()&&m.tryCatchBlocks.isEmpty()&&ops.get(ops.size()-1).getOpcode()>=IRETURN&&ops.get(ops.size()-1).getOpcode()<=RETURN){
                boolean simple=true;for(int j=0;j<ops.size()-1;j++){AbstractInsnNode n=ops.get(j);if(n instanceof JumpInsnNode||n instanceof TableSwitchInsnNode||n instanceof LookupSwitchInsnNode||n instanceof InvokeDynamicInsnNode||n.getOpcode()>=IRETURN&&n.getOpcode()<=RETURN||n.getOpcode()==ATHROW||n.getOpcode()==MONITORENTER||n.getOpcode()==MONITOREXIT)simple=false;if(n instanceof MethodInsnNode x&&x.getOpcode()==INVOKESPECIAL&&!x.name.equals("<init>")&&!x.owner.equals(c.name))simple=false;}
                if(simple)forwarders.put(key(c.name,m.name,m.desc),m);
            }
            if(ops.size()==2&&ops.get(0) instanceof VarInsnNode v&&v.var==0&&ops.get(1).getOpcode()==ARETURN&&m.desc.equals("(Ljava/lang/Throwable;)Ljava/lang/Throwable;"))identities.add(key(c.name,m.name,m.desc));
            if(ops.size()<2||ops.size()>5)continue;
            if(!(ops.get(ops.size()-2) instanceof FieldInsnNode field))continue;
            int ret=ops.get(ops.size()-1).getOpcode();if(ret!=RETURN&&(ret<IRETURN||ret>ARETURN))continue;
            Type[] params=Type.getArgumentTypes(m.desc);if(params.length!=ops.size()-2)continue;
            int slot=0;boolean good=true;for(int j=0;j<params.length;j++){if(!(ops.get(j) instanceof VarInsnNode v)||v.var!=slot||v.getOpcode()!=params[j].getOpcode(ILOAD))good=false;slot+=params[j].getSize();}
            if(good)accessors.put(key(c.name,m.name,m.desc),field);
        }
        int replacements=0;List<String> report=new ArrayList<>();
        for(ClassNode c:cs.values())for(MethodNode m:c.methods)for(AbstractInsnNode n:m.instructions.toArray())if(n instanceof MethodInsnNode x&&x.getOpcode()==INVOKESTATIC){
            String k=key(x.owner,x.name,x.desc);FieldInsnNode f=accessors.get(k);
            if(f!=null){m.instructions.set(n,new FieldInsnNode(f.getOpcode(),f.owner,f.name,f.desc));replacements++;report.add(k+"\t"+f.owner+"."+f.name+f.desc);
                if(!c.name.equals(f.owner)&&cs.containsKey(f.owner))for(FieldNode decl:cs.get(f.owner).fields)if(decl.name.equals(f.name)&&decl.desc.equals(f.desc))decl.access=(decl.access&~(ACC_PRIVATE|ACC_PROTECTED))|ACC_PUBLIC;
            }else if(identities.contains(k)){m.instructions.remove(n);replacements++;}
            else if(forwarders.containsKey(k)&&!k.equals(key(c.name,m.name,m.desc))){
                MethodNode target=forwarders.get(k);Type[] params=Type.getArgumentTypes(target.desc);int base=m.maxLocals;int[] locals=new int[target.maxLocals];for(int j=0;j<locals.length;j++)locals[j]=base+j;m.maxLocals+=Math.max(target.maxLocals,1);
                InsnList body=new InsnList();int slot=0;int[] slots=new int[params.length];for(int j=0;j<params.length;j++){slots[j]=slot;slot+=params[j].getSize();}for(int j=params.length-1;j>=0;j--)body.add(new VarInsnNode(params[j].getOpcode(ISTORE),base+slots[j]));
                for(AbstractInsnNode node:target.instructions){if(node.getOpcode()<0||node.getOpcode()>=IRETURN&&node.getOpcode()<=RETURN)continue;AbstractInsnNode copy=node.clone(new HashMap<>());if(copy instanceof VarInsnNode v)v.var=locals[v.var];if(copy instanceof IincInsnNode v)v.var=locals[v.var];
                    if(copy instanceof FieldInsnNode field&&cs.containsKey(field.owner)&&!field.owner.equals(c.name))for(FieldNode decl:cs.get(field.owner).fields)if(decl.name.equals(field.name)&&decl.desc.equals(field.desc))decl.access=(decl.access&~(ACC_PRIVATE|ACC_PROTECTED))|ACC_PUBLIC;
                    if(copy instanceof MethodInsnNode call&&cs.containsKey(call.owner)&&!call.owner.equals(c.name))for(MethodNode decl:cs.get(call.owner).methods)if(decl.name.equals(call.name)&&decl.desc.equals(call.desc)){decl.access=(decl.access&~(ACC_PRIVATE|ACC_PROTECTED))|ACC_PUBLIC;if(call.getOpcode()==INVOKESPECIAL&&!call.name.equals("<init>"))call.setOpcode(INVOKEVIRTUAL);}
                    body.add(copy);
                }
                m.instructions.insertBefore(n,body);m.instructions.remove(n);replacements++;report.add("inline-forwarder\t"+k);
            }
        }
        Set<String> used=new HashSet<>();for(ClassNode c:cs.values())for(MethodNode m:c.methods)for(AbstractInsnNode n:m.instructions){if(n instanceof MethodInsnNode x)used.add(key(x.owner,x.name,x.desc));for(Handle h:CleanPass.handles(n))used.add(key(h.getOwner(),h.getName(),h.getDesc()));}
        int removed=0;for(ClassNode c:cs.values())for(MethodNode m:new ArrayList<>(c.methods)){String k=key(c.name,m.name,m.desc);if((accessors.containsKey(k)||identities.contains(k)||forwarders.containsKey(k))&&!used.contains(k)&&(m.access&ACC_SYNTHETIC)!=0){c.methods.remove(m);removed++;}}
        try(ZipOutputStream out=new ZipOutputStream(Files.newOutputStream(Path.of(args[1])))){for(ClassNode c:cs.values()){ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);out.putNextEntry(new ZipEntry(c.name+".class"));out.write(w.toByteArray());out.closeEntry();}}
        Files.write(Path.of(args[1]+".accessors.tsv"),report);System.out.println("Inlined "+replacements+" accesses, removed "+removed+" synthetic methods");
    }
}
