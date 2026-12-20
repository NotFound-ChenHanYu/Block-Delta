import java.nio.file.*;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Restore lexical basic-block order without changing a method's CFG. */
final class ConfigurationTrace implements Opcodes {
    static final class Block { int number; List<AbstractInsnNode> code=new ArrayList<>(); List<Block> next=new ArrayList<>(); LabelNode label=new LabelNode(); }
    static void visit(Block block,Set<Block> seen,List<Block> order){if(!seen.add(block))return;order.add(block);for(Block n:block.next)visit(n,seen,order);}
    public static void main(String[] args)throws Exception {
        var classes=IndyPass.read(Path.of(args[0]),false);ClassNode cls=classes.get("blockdelta/client/screen/ConfigurationScreen");
        MethodNode m=cls.methods.stream().filter(n->n.name.equals("init")).findFirst().orElseThrow();
        if(!m.tryCatchBlocks.isEmpty())throw new IllegalStateException("Exception ranges require additional preservation");
        AbstractInsnNode[] ins=m.instructions.toArray();Set<AbstractInsnNode> leaders=Collections.newSetFromMap(new IdentityHashMap<>());leaders.add(ins[0]);
        for(int i=0;i<ins.length;i++) {
            AbstractInsnNode n=ins[i];
            if(n instanceof JumpInsnNode j){leaders.add(j.label);if(i+1<ins.length)leaders.add(ins[i+1]);}
            if(n instanceof TableSwitchInsnNode s){leaders.add(s.dflt);leaders.addAll(s.labels);if(i+1<ins.length)leaders.add(ins[i+1]);}
            if(n instanceof LookupSwitchInsnNode s){leaders.add(s.dflt);leaders.addAll(s.labels);if(i+1<ins.length)leaders.add(ins[i+1]);}
            if((n.getOpcode()>=IRETURN&&n.getOpcode()<=RETURN||n.getOpcode()==ATHROW)&&i+1<ins.length)leaders.add(ins[i+1]);
        }
        List<Block> blocks=new ArrayList<>();Map<AbstractInsnNode,Block> mapping=new IdentityHashMap<>();Block b=null;
        for(AbstractInsnNode n:ins){if(b==null||leaders.contains(n)){b=new Block();b.number=blocks.size();blocks.add(b);}mapping.put(n,b);if(!(n instanceof FrameNode)&&!(n instanceof LineNumberNode))b.code.add(n);}
        for(int i=0;i<blocks.size();i++) {
            b=blocks.get(i);AbstractInsnNode last=b.code.get(b.code.size()-1);int op=last.getOpcode();
            if(last instanceof JumpInsnNode j){if(op!=GOTO&&i+1<blocks.size())b.next.add(blocks.get(i+1));b.next.add(mapping.get(j.label));}
            else if(last instanceof TableSwitchInsnNode s){b.next.add(mapping.get(s.dflt));for(LabelNode l:s.labels)b.next.add(mapping.get(l));}
            else if(last instanceof LookupSwitchInsnNode s){b.next.add(mapping.get(s.dflt));for(LabelNode l:s.labels)b.next.add(mapping.get(l));}
            else if(!(op>=IRETURN&&op<=RETURN||op==ATHROW)&&i+1<blocks.size())b.next.add(blocks.get(i+1));
        }
        List<Block> order=new ArrayList<>();visit(blocks.get(0),Collections.newSetFromMap(new IdentityHashMap<>()),order);
        Map<LabelNode,LabelNode> labelCopies=new IdentityHashMap<>();for(AbstractInsnNode n:ins)if(n instanceof LabelNode l)labelCopies.put(l,new LabelNode());
        m.instructions.clear();
        for(int i=0;i<order.size();i++) {
            b=order.get(i);m.instructions.add(b.label);for(AbstractInsnNode n:b.code)m.instructions.add(n.clone(labelCopies));
            AbstractInsnNode last=b.code.get(b.code.size()-1);int op=last.getOpcode();
            boolean falls=!(last instanceof TableSwitchInsnNode||last instanceof LookupSwitchInsnNode||op==GOTO||op>=IRETURN&&op<=RETURN||op==ATHROW);
            if(falls&&!b.next.isEmpty()){Block fall=b.next.get(0);if(i+1==order.size()||order.get(i+1)!=fall)m.instructions.add(new JumpInsnNode(GOTO,fall.label));}
        }
        m.maxStack=512;m.localVariables=null;
        new Analyzer<>(new BasicInterpreter()).analyze(cls.name,m);
        ClassWriter writer=new ClassWriter(0);cls.accept(writer);Files.write(Path.of(args[1]),writer.toByteArray());
        System.out.println("Reordered "+order.size()+" reachable blocks; instructions="+m.instructions.size());
    }
}
