import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Proved constant evaluation and branch simplification; no inspected class execution. */
public final class ConstantPass implements Opcodes {
    static final Object UNKNOWN=new Object();
    record CV(BasicValue basic,Object constant) implements Value { public int getSize(){return basic.getSize();} }
    static class CI extends Interpreter<CV> {
        final BasicInterpreter b=new BasicInterpreter(); final MiniVM vm;
        final Map<String,Object> invariantFields=new HashMap<>();
        final Map<String,Object> memo=new HashMap<>();
        CI(MiniVM vm){super(ASM9);this.vm=vm;
            Set<String> written=new HashSet<>();for(ClassNode c:vm.classes.values())for(MethodNode m:c.methods)for(AbstractInsnNode n:m.instructions)if(n instanceof FieldInsnNode x&&n.getOpcode()==PUTSTATIC)written.add(x.owner+"."+x.name);
            for(ClassNode c:vm.classes.values())for(FieldNode f:c.fields)if((f.access&ACC_STATIC)!=0&&!written.contains(c.name+"."+f.name)){
                Object v=f.value;Type t=Type.getType(f.desc);if(v==null)v=switch(t.getSort()){case Type.BOOLEAN,Type.BYTE,Type.CHAR,Type.SHORT,Type.INT->0;case Type.LONG->0L;case Type.FLOAT->0f;case Type.DOUBLE->0d;default->UNKNOWN;};
                if(v!=UNKNOWN)invariantFields.put(c.name+"."+f.name,v);
            }
        }
        CV wrap(BasicValue x,Object v){return x==null?null:new CV(x,v);}
        public CV newValue(Type t){return wrap(b.newValue(t),UNKNOWN);}
        public CV newOperation(AbstractInsnNode n)throws AnalyzerException {
            Object v=UNKNOWN;int o=n.getOpcode();
            if(n instanceof LdcInsnNode x && !(x.cst instanceof Type)&&!(x.cst instanceof Handle)&&!(x.cst instanceof ConstantDynamic))v=x.cst;
            else if(o>=ICONST_M1&&o<=ICONST_5)v=o-ICONST_0;
            else if(o==LCONST_0||o==LCONST_1)v=(long)(o-LCONST_0);
            else if(o>=FCONST_0&&o<=FCONST_2)v=(float)(o-FCONST_0);
            else if(o==DCONST_0||o==DCONST_1)v=(double)(o-DCONST_0);
            else if(n instanceof IntInsnNode x && (o==BIPUSH||o==SIPUSH))v=x.operand;
            else if(o==ACONST_NULL)v=null;
            else if(n instanceof FieldInsnNode x&&o==GETSTATIC)v=invariantFields.getOrDefault(x.owner+"."+x.name,UNKNOWN);
            return wrap(b.newOperation(n),v);
        }
        public CV copyOperation(AbstractInsnNode n,CV v)throws AnalyzerException {return v;}
        public CV unaryOperation(AbstractInsnNode n,CV a)throws AnalyzerException {
            BasicValue r=b.unaryOperation(n,a.basic);Object v=UNKNOWN,x=a.constant;
            if(x!=UNKNOWN) try{v=switch(n.getOpcode()) {
                case INEG -> -MiniVM.i(x);case LNEG -> -MiniVM.l(x);case FNEG -> -MiniVM.f(x);case DNEG -> -MiniVM.d(x);
                case I2L,F2L,D2L -> MiniVM.l(x);case I2F,L2F,D2F -> MiniVM.f(x);case I2D,L2D,F2D -> MiniVM.d(x);
                case L2I,F2I,D2I -> MiniVM.i(x);case I2B -> (int)(byte)MiniVM.i(x);case I2C -> (int)(char)MiniVM.i(x);case I2S -> (int)(short)MiniVM.i(x);
                case CHECKCAST -> x;default -> UNKNOWN;};}catch(Throwable ex){}
            return wrap(r,v);
        }
        public CV binaryOperation(AbstractInsnNode n,CV a,CV c)throws AnalyzerException {
            BasicValue r=b.binaryOperation(n,a.basic,c.basic);Object v=UNKNOWN,x=a.constant,y=c.constant;
            if(x!=UNKNOWN&&y!=UNKNOWN)try{v=switch(n.getOpcode()) {
                case IADD -> MiniVM.i(x)+MiniVM.i(y);case ISUB -> MiniVM.i(x)-MiniVM.i(y);case IMUL -> MiniVM.i(x)*MiniVM.i(y);case IDIV -> MiniVM.i(x)/MiniVM.i(y);case IREM -> MiniVM.i(x)%MiniVM.i(y);
                case IAND -> MiniVM.i(x)&MiniVM.i(y);case IOR -> MiniVM.i(x)|MiniVM.i(y);case IXOR -> MiniVM.i(x)^MiniVM.i(y);case ISHL -> MiniVM.i(x)<<MiniVM.i(y);case ISHR -> MiniVM.i(x)>>MiniVM.i(y);case IUSHR -> MiniVM.i(x)>>>MiniVM.i(y);
                case LADD -> MiniVM.l(x)+MiniVM.l(y);case LSUB -> MiniVM.l(x)-MiniVM.l(y);case LMUL -> MiniVM.l(x)*MiniVM.l(y);case LDIV -> MiniVM.l(x)/MiniVM.l(y);case LREM -> MiniVM.l(x)%MiniVM.l(y);
                case LAND -> MiniVM.l(x)&MiniVM.l(y);case LOR -> MiniVM.l(x)|MiniVM.l(y);case LXOR -> MiniVM.l(x)^MiniVM.l(y);case LSHL -> MiniVM.l(x)<<MiniVM.i(y);case LSHR -> MiniVM.l(x)>>MiniVM.i(y);case LUSHR -> MiniVM.l(x)>>>MiniVM.i(y);
                case LCMP -> Long.compare(MiniVM.l(x),MiniVM.l(y));default -> UNKNOWN;};}catch(Throwable ex){}
            return wrap(r,v);
        }
        public CV ternaryOperation(AbstractInsnNode n,CV a,CV c,CV d)throws AnalyzerException{return wrap(b.ternaryOperation(n,a.basic,c.basic,d.basic),UNKNOWN);}
        public CV naryOperation(AbstractInsnNode n,List<? extends CV> args)throws AnalyzerException {
            BasicValue r=b.naryOperation(n,args.stream().map(CV::basic).toList());Object v=UNKNOWN;
            if(n instanceof MethodInsnNode x && evaluable(x,vm)&&args.stream().noneMatch(a->a.constant()==UNKNOWN)) {
                Object[] av=args.stream().map(CV::constant).toArray();String key=x.owner+"."+x.name+x.desc+Arrays.deepToString(av);
                if(memo.containsKey(key))v=memo.get(key);else{
                    try{if(vm.classes.containsKey(x.owner))v=vm.invoke(x.owner,x.name,x.desc,av);else{Object receiver=x.getOpcode()==INVOKESTATIC?null:av[0];Object[] parameters=x.getOpcode()==INVOKESTATIC?av:Arrays.copyOfRange(av,1,av.length);v=vm.call(x,receiver,parameters);}if(!(v instanceof String||v instanceof Number||v instanceof Character||v instanceof Boolean))v=UNKNOWN;}catch(Throwable ex){}
                    memo.put(key,v);
                }
            }
            return wrap(r,v);
        }
        public void returnOperation(AbstractInsnNode n,CV a,CV expected)throws AnalyzerException{b.returnOperation(n,a.basic,expected.basic);}
        public CV merge(CV a,CV c){return new CV(b.merge(a.basic,c.basic),Objects.equals(a.constant,c.constant)?a.constant:UNKNOWN);}
    }
    static boolean helper(String d){return d.equals("(II)Ljava/lang/String;")||d.equals("(IJ)I")||d.equals("(IJ)J")||d.equals("(IJ)F")||d.equals("(IJ)D")||d.equals("(C)Ljava/lang/Object;")||d.equals("(I)Ljava/lang/String;");}
    static boolean evaluable(MethodInsnNode x,MiniVM vm){
        if(x.getOpcode()==INVOKESTATIC&&vm.classes.containsKey(x.owner)&&helper(x.desc))return true;
        Type returned=Type.getReturnType(x.desc);
        // LDC represents primitives and strings; boxed references must retain their boxing calls.
        if(returned.getSort()==Type.OBJECT&&!returned.equals(Type.getType(String.class)))return false;
        if(returned.getSort()==Type.ARRAY||returned.getSort()==Type.VOID)return false;
        if(x.name.equals("getBoolean")||x.name.equals("getInteger")||x.name.equals("getLong")||x.name.equals("random"))return false;
        return MiniVM.ALLOWED.contains(x.owner)&&!x.name.equals("<init>");
    }
    static AbstractInsnNode previous(AbstractInsnNode n){do{n=n.getPrevious();}while(n!=null&&n.getOpcode()<0);return n;}
    static boolean literal(AbstractInsnNode n){return n!=null&&(n instanceof LdcInsnNode||n.getOpcode()>=ACONST_NULL&&n.getOpcode()<=SIPUSH);}
    static void pops(InsnList out,Type[] args){for(int k=args.length-1;k>=0;k--)out.add(new InsnNode(args[k].getSize()==2?POP2:POP));}
    static void ldc(InsnList out,Object v){if(v==null)out.add(new InsnNode(ACONST_NULL));else out.add(new LdcInsnNode(v instanceof Character c?(int)c:v instanceof Boolean b?(b?1:0):v));}
    static int process(String owner,MethodNode m,CI ci,List<String> events)throws Exception {
        if(m.instructions.size()==0)return 0;
        m.maxStack=Math.max(m.maxStack,256);
        Frame<CV>[] fs=new Analyzer<>(ci).analyze(owner,m);AbstractInsnNode[] ns=m.instructions.toArray();int changes=0;
        for(int k=0;k<ns.length;k++) {
            AbstractInsnNode n=ns[k];Frame<CV> f=fs[k];if(f==null)continue;
            if(n instanceof FieldInsnNode x&&n.getOpcode()==GETSTATIC&&ci.invariantFields.containsKey(x.owner+"."+x.name)){
                InsnList out=new InsnList();ldc(out,ci.invariantFields.get(x.owner+"."+x.name));m.instructions.insertBefore(n,out);m.instructions.remove(n);changes++;
            } else if(n instanceof MethodInsnNode x && evaluable(x,ci.vm)) {
                Type[] ts=Type.getArgumentTypes(x.desc);int receiver=x.getOpcode()==INVOKESTATIC?0:1;List<CV> av=new ArrayList<>();for(int j=f.getStackSize()-ts.length-receiver;j<f.getStackSize();j++)av.add(f.getStack(j));
                CV result=ci.naryOperation(n,av);if(result!=null&&result.constant!=UNKNOWN){InsnList repl=new InsnList();pops(repl,ts);if(receiver!=0)repl.add(new InsnNode(POP));ldc(repl,result.constant);m.instructions.insertBefore(n,repl);m.instructions.remove(n);events.add(owner+"\t"+m.name+m.desc+"\t"+x.name+x.desc+"\t"+String.valueOf(result.constant).replace("\n","\\n").replace("\t","\\t"));changes++;}
            } else if((n.getOpcode()>=IADD&&n.getOpcode()<=LXOR)||(n.getOpcode()>=I2L&&n.getOpcode()<=LCMP)) {
                int op=n.getOpcode(),sz=f.getStackSize();CV result=null;boolean unary=(op>=INEG&&op<=DNEG)||(op>=I2L&&op<=I2S);
                try{result=unary?ci.unaryOperation(n,f.getStack(sz-1)):ci.binaryOperation(n,f.getStack(sz-2),f.getStack(sz-1));}catch(Throwable ex){}
                if(result!=null&&result.constant!=UNKNOWN) {InsnList out=new InsnList();int num=unary?1:2;for(int j=0;j<num;j++)out.add(new InsnNode(f.getStack(sz-1-j).getSize()==2?POP2:POP));ldc(out,result.constant);m.instructions.insertBefore(n,out);m.instructions.remove(n);changes++;}
            } else if(n instanceof JumpInsnNode x && n.getOpcode()!=GOTO && n.getOpcode()!=JSR) {
                int op=n.getOpcode(),sz=f.getStackSize();Object a=f.getStack(sz-1).constant;Boolean take=null;int num=1;
                if(op>=IF_ICMPEQ&&op<=IF_ACMPNE){Object b=f.getStack(sz-2).constant;num=2;if(a!=UNKNOWN&&b!=UNKNOWN){if(op==IF_ACMPEQ||op==IF_ACMPNE){if(a==null||b==null)take=(a==b)==(op==IF_ACMPEQ);}else{int ai=MiniVM.i(b),bi=MiniVM.i(a);take=switch(op){case IF_ICMPEQ->ai==bi;case IF_ICMPNE->ai!=bi;case IF_ICMPLT->ai<bi;case IF_ICMPGE->ai>=bi;case IF_ICMPGT->ai>bi;default->ai<=bi;};}}}
                else if(a!=UNKNOWN){if(op==IFNULL||op==IFNONNULL)take=(a==null)==(op==IFNULL);else {int ai=MiniVM.i(a);take=switch(op){case IFEQ->ai==0;case IFNE->ai!=0;case IFLT->ai<0;case IFGE->ai>=0;case IFGT->ai>0;case IFLE->ai<=0;default->null;};}}
                if(take!=null){InsnList out=new InsnList();for(int j=0;j<num;j++)out.add(new InsnNode(POP));if(take)out.add(new JumpInsnNode(GOTO,x.label));m.instructions.insertBefore(n,out);m.instructions.remove(n);changes++;}
            }
        }
        boolean again=true;
        while(again){again=false;for(AbstractInsnNode n:m.instructions.toArray())if(n.getOpcode()==POP||n.getOpcode()==POP2){AbstractInsnNode p=previous(n);if(literal(p)){int psz=p instanceof LdcInsnNode x&&(x.cst instanceof Long||x.cst instanceof Double)?2:p.getOpcode()==LCONST_0||p.getOpcode()==LCONST_1||p.getOpcode()==DCONST_0||p.getOpcode()==DCONST_1?2:1;if(psz==(n.getOpcode()==POP2?2:1)){m.instructions.remove(p);m.instructions.remove(n);again=true;}}}}
        return changes;
    }
    public static void main(String[] args)throws Exception {
        Map<String,ClassNode> classes=new LinkedHashMap<>();try(ZipFile z=new ZipFile(args[0])){for(ZipEntry e:Collections.list(z.entries()))if(e.getName().endsWith(".class")){ClassNode c=new ClassNode();new ClassReader(z.getInputStream(e).readAllBytes()).accept(c,0);classes.put(c.name,c);}}
        MiniVM vm=new MiniVM(classes);CI ci=new CI(vm);List<String> events=new ArrayList<>(),errors=new ArrayList<>();int total=0;
        for(ClassNode c:classes.values()) {vm.steps=0;vm.initialize(c.name);}
        for(ClassNode c:classes.values()){int count=0;for(MethodNode m:c.methods){if(helper(m.desc))continue;try{count+=process(c.name,m,ci,events);}catch(Throwable ex){errors.add(c.name+"."+m.name+m.desc+"\t"+ex);}}total+=count;System.out.println(c.name+" "+count);}
        try(ZipOutputStream out=new ZipOutputStream(Files.newOutputStream(Path.of(args[1])))) {for(ClassNode c:classes.values()){ClassWriter w=new ClassWriter(0);c.accept(w);out.putNextEntry(new ZipEntry(c.name+".class"));out.write(w.toByteArray());out.closeEntry();}}
        Path report=Path.of(args[2]);Files.createDirectories(report);Files.write(report.resolve("constant-replacements.tsv"),events);Files.write(report.resolve("constant-errors.txt"),errors);Files.write(report.resolve("vm-initialization-stops.txt"),vm.initializationStops.entrySet().stream().map(Object::toString).toList());
        Files.write(report.resolve("vm-fields.txt"),vm.fields.entrySet().stream().filter(e->e.getValue()!=null).map(e->e.getKey()+" "+e.getValue().getClass().getName()+" "+(e.getValue() instanceof Object[] a?Arrays.toString(a):e.getValue() instanceof long[] a?Arrays.toString(a):e.getValue())).toList());
        System.out.println("Replacements "+total+"; analysis errors "+errors.size());
    }
}
