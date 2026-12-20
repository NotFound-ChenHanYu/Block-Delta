import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import java.util.*;import java.util.zip.*;
public class EnumDispatch {
 static Integer number(AbstractInsnNode n){int o=n.getOpcode();if(o>=3&&o<=8)return o-3;if(n instanceof IntInsnNode i)return i.operand;if(n instanceof LdcInsnNode l&&l.cst instanceof Integer i)return i;return null;}
 public static void main(String[] args)throws Exception{
  Map<String,ClassNode> cs=new HashMap<>();try(ZipFile z=new ZipFile(args[0])){for(var es=z.entries();es.hasMoreElements();){var e=es.nextElement();if(!e.getName().endsWith(".class"))continue;ClassNode c=new ClassNode();new ClassReader(z.getInputStream(e).readAllBytes()).accept(c,0);cs.put(c.name,c);}}
  Map<Integer,String> cases=new TreeMap<>();ClassNode sw=cs.get("iLlLlIi11ILiilIi1l1i/iiIlILlI1lLliiiiLIiI");String en=null;Integer v=null;
  for(MethodNode m:sw.methods)for(AbstractInsnNode i:m.instructions){if(i instanceof FieldInsnNode f&&f.owner.equals("iLlLlIi11ILiilIi1l1i/li1IIl1Ill1I1i1LlIl1"))en=f.name;Integer q=number(i);if(q!=null)v=q;if(i.getOpcode()==79&&en!=null&&v!=null){cases.put(v,en);en=null;v=null;}}
  System.out.println(cases);
  ClassNode c=cs.get("iLlLlIi11ILiilIi1l1i/lliiLilLL1il1liiLli1");for(MethodNode m:c.methods){if(!m.name.equals("i1IiLl1I1Lil11IiILI1"))continue;for(AbstractInsnNode n:m.instructions){if(!(n instanceof TableSwitchInsnNode t))continue;for(int x=0;x<t.labels.size();x++){
   ArrayDeque<AbstractInsnNode> todo=new ArrayDeque<>();Set<AbstractInsnNode> seen=Collections.newSetFromMap(new IdentityHashMap<>());todo.add(t.labels.get(x));Set<String> targets=new LinkedHashSet<>();
   while(!todo.isEmpty()&&seen.size()<700){AbstractInsnNode i=todo.remove();if(i==null||!seen.add(i))continue;if(i instanceof MethodInsnNode call&&call.owner.equals(c.name)&&!call.name.equals(m.name)){targets.add(call.name+call.desc);continue;}int op=i.getOpcode();if(op>=172&&op<=177||op==191)continue;if(i instanceof JumpInsnNode j){todo.add(j.label);if(op==167)continue;}if(i.getNext()!=null)todo.add(i.getNext());}
   System.out.println((t.min+x)+" "+cases.get(t.min+x)+" "+targets);
  }}}
 }
}
