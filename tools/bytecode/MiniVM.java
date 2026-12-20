import java.lang.reflect.Array;
import java.nio.charset.*;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Bounded offline interpreter for constant decryptors; inspected classes are never loaded.
 * JDK operations are restricted to strings, arithmetic, collections and cryptography.
 */
public final class MiniVM implements Opcodes {
    final Map<String, ClassNode> classes;
    public final Map<String,Object> fields = new HashMap<>();
    public final Map<String,String> initializationStops = new LinkedHashMap<>();
    public final Map<String,AbstractInsnNode> lastConstantStore = new HashMap<>();
    public final Map<String,List<AbstractInsnNode>> initializationTrace = new HashMap<>();
    public final Map<String,Object[]> initializationLocals = new HashMap<>();
    final Set<String> initialized = new HashSet<>();
    int depth, steps;
    static final int LIMIT = 10_000_000;
    static final Set<String> ALLOWED = Set.of("java/lang/String", "java/lang/StringBuilder", "java/lang/StringBuffer",
        "java/lang/Integer", "java/lang/Long", "java/lang/Short", "java/lang/Byte", "java/lang/Character", "java/lang/Boolean",
        "java/lang/Float", "java/lang/Double", "java/lang/Void", "java/lang/Math", "java/lang/StrictMath", "java/lang/Object",
        "java/util/Arrays", "java/util/Base64", "java/util/Base64$Decoder", "java/util/Base64$Encoder", "java/util/Objects",
        "java/util/HashMap", "java/util/LinkedHashMap", "java/util/Map", "java/util/List", "java/util/ArrayList",
        "java/util/Collections", "java/util/concurrent/ConcurrentHashMap", "java/util/Set", "java/util/HashSet",
        "java/nio/ByteBuffer", "java/nio/ByteOrder", "java/nio/charset/Charset", "java/nio/charset/StandardCharsets",
        "javax/crypto/Cipher", "javax/crypto/SecretKeyFactory", "javax/crypto/spec/DESKeySpec",
        "javax/crypto/spec/SecretKeySpec", "javax/crypto/spec/IvParameterSpec", "javax/crypto/spec/GCMParameterSpec",
        "java/security/MessageDigest", "java/lang/ref/SoftReference", "java/lang/ref/WeakReference");
    public static final class Stop extends RuntimeException { Stop(String s) {super(s);} }
    static final class Pending { final String name; Object value; Pending(String n){name=n;} }
    static Object un(Object x) { return x instanceof Pending p ? p.value : x; }
    static int i(Object x) { x=un(x); return x instanceof Character c?c:x instanceof Boolean b?(b?1:0):((Number)x).intValue(); }
    static long l(Object x){return ((Number)un(x)).longValue();}
    static float f(Object x){return ((Number)un(x)).floatValue();}
    static double d(Object x){return ((Number)un(x)).doubleValue();}
    static int size(Object x){return x instanceof Long || x instanceof Double ? 2 : 1;}
    static Object pop(ArrayList<Object>s){return s.remove(s.size()-1);}
    static void push(ArrayList<Object>s,Object v){s.add(v);}
    public MiniVM(Map<String,ClassNode> classes){this.classes=classes;}
    public void initialize(String owner) {
        if(!initialized.add(owner)) return;
        ClassNode c=classes.get(owner); if(c==null) throw new Stop("unknown class "+owner);
        for(FieldNode fn:c.fields) {Object value=fn.value;if(value==null)value=switch(Type.getType(fn.desc).getSort()){case Type.BOOLEAN,Type.BYTE,Type.CHAR,Type.SHORT,Type.INT->0;case Type.LONG->0L;case Type.FLOAT->0f;case Type.DOUBLE->0d;default->null;};fields.put(owner+"."+fn.name,value);}
        MethodNode m=c.methods.stream().filter(x->x.name.equals("<clinit>")).findFirst().orElse(null);
        if(m!=null) try { run(owner,m,new Object[0]); } catch(Throwable ex) { initializationStops.put(owner,ex.toString()); }
    }
    public Object invoke(String owner,String name,String desc,Object... args) {
        if(depth==0) steps=0;
        initialize(owner);
        MethodNode m=classes.get(owner).methods.stream().filter(x->x.name.equals(name)&&x.desc.equals(desc)).findFirst().orElseThrow(()->new Stop("unknown method "+owner+"."+name+desc));
        if((m.access&ACC_NATIVE)!=0) throw new Stop("native method "+owner+"."+name);
        if(++depth>40){depth--; throw new Stop("recursion limit");}
        try {return run(owner,m,args);} finally {depth--;}
    }
    static Class<?> jdkType(Type t) throws Exception {
        return switch(t.getSort()) {
            case Type.VOID -> void.class; case Type.BOOLEAN -> boolean.class; case Type.BYTE -> byte.class;
            case Type.CHAR -> char.class; case Type.SHORT -> short.class; case Type.INT -> int.class;
            case Type.LONG -> long.class; case Type.FLOAT -> float.class; case Type.DOUBLE -> double.class;
            case Type.ARRAY -> Class.forName(t.getDescriptor().replace('/','.'));
            default -> { if(!ALLOWED.contains(t.getInternalName()) && !t.getInternalName().equals("java/security/Key") && !t.getInternalName().equals("javax/crypto/SecretKey") && !t.getInternalName().equals("java/security/spec/AlgorithmParameterSpec") && !t.getInternalName().equals("java/security/spec/KeySpec")) throw new Stop("JDK type not allowed "+t); yield Class.forName(t.getClassName()); }
        };
    }
    static Object convert(Object v,Class<?> p) {v=un(v); if(p==boolean.class)return i(v)!=0; if(p==char.class)return (char)i(v); if(p==byte.class)return (byte)i(v); if(p==short.class)return (short)i(v); if(p==int.class)return i(v); if(p==long.class)return l(v); if(p==float.class)return f(v); if(p==double.class)return d(v); return v;}
    Object call(MethodInsnNode n, Object receiver, Object[] argv) throws Exception {
        if(classes.containsKey(n.owner)) {
            if(n.getOpcode()!=INVOKESTATIC)throw new Stop("instance sample call "+n.owner+"."+n.name);
            return invoke(n.owner,n.name,n.desc,argv);
        }
        if(n.owner.equals("java/lang/System") && n.name.equals("arraycopy")) {System.arraycopy(un(argv[0]),i(argv[1]),un(argv[2]),i(argv[3]),i(argv[4]));return null;}
        if(!ALLOWED.contains(n.owner))throw new Stop("external call "+n.owner+"."+n.name+n.desc);
        Class<?> cl=Class.forName(n.owner.replace('/','.'));
        Type[] ts=Type.getArgumentTypes(n.desc); Class<?>[] params=new Class<?>[ts.length];
        for(int k=0;k<ts.length;k++){params[k]=jdkType(ts[k]);argv[k]=convert(argv[k],params[k]);}
        if(n.name.equals("<init>")) {Pending p=(Pending)receiver; p.value=cl.getConstructor(params).newInstance(argv);return null;}
        return cl.getMethod(n.name,params).invoke(un(receiver),argv);
    }
    Object run(String owner,MethodNode m,Object[] args) {
        AbstractInsnNode[] ins=m.instructions.toArray(); IdentityHashMap<AbstractInsnNode,Integer> indices=new IdentityHashMap<>();
        for(int k=0;k<ins.length;k++)indices.put(ins[k],k);
        Object[] locals=new Object[Math.max(m.maxLocals,32)];int slot=0;
        if((m.access&ACC_STATIC)==0)throw new Stop("instance method");
        Type[] ats=Type.getArgumentTypes(m.desc);for(int k=0;k<args.length;k++){locals[slot]=args[k];slot+=ats[k].getSize();}
        ArrayList<Object> s=new ArrayList<>();
        for(int pc=0;pc<ins.length;pc++) {
            if(++steps>LIMIT)throw new Stop("instruction limit "+owner+"."+m.name);
            AbstractInsnNode n=ins[pc];int op=n.getOpcode();
            if(m.name.equals("<clinit>"))initializationTrace.computeIfAbsent(owner,k->new ArrayList<>()).add(n);
            if(op<0)continue;
            try {
            switch(op) {
                case NOP -> {} case ACONST_NULL -> push(s,null);
                case ICONST_M1,ICONST_0,ICONST_1,ICONST_2,ICONST_3,ICONST_4,ICONST_5 -> push(s,op-ICONST_0);
                case LCONST_0,LCONST_1 -> push(s,(long)(op-LCONST_0));
                case FCONST_0,FCONST_1,FCONST_2 -> push(s,(float)(op-FCONST_0));
                case DCONST_0,DCONST_1 -> push(s,(double)(op-DCONST_0));
                case BIPUSH,SIPUSH -> push(s,((IntInsnNode)n).operand);
                case LDC -> {Object v=((LdcInsnNode)n).cst;if(v instanceof Type)throw new Stop("class literal");push(s,v);}
                case ILOAD,LLOAD,FLOAD,DLOAD,ALOAD -> push(s,locals[((VarInsnNode)n).var]);
                case ISTORE,LSTORE,FSTORE,DSTORE,ASTORE -> locals[((VarInsnNode)n).var]=pop(s);
                case IINC -> {IincInsnNode x=(IincInsnNode)n;locals[x.var]=i(locals[x.var])+x.incr;}
                case POP -> pop(s); case POP2 -> {Object a=pop(s);if(size(a)==1)pop(s);}
                case DUP -> push(s,s.get(s.size()-1));
                case DUP_X1 -> {Object a=pop(s),b=pop(s);push(s,a);push(s,b);push(s,a);}
                case DUP_X2 -> {Object a=pop(s),b=pop(s);if(size(b)==2){push(s,a);push(s,b);push(s,a);}else{Object c=pop(s);push(s,a);push(s,c);push(s,b);push(s,a);}}
                case DUP2 -> {Object a=pop(s);if(size(a)==2){push(s,a);push(s,a);}else{Object b=pop(s);push(s,b);push(s,a);push(s,b);push(s,a);}}
                case DUP2_X1 -> {Object a=pop(s),b=pop(s);if(size(a)==2){push(s,a);push(s,b);push(s,a);}else{Object c=pop(s);push(s,b);push(s,a);push(s,c);push(s,b);push(s,a);}}
                case DUP2_X2 -> {Object a=pop(s),b=pop(s);if(size(a)==2){if(size(b)==2){push(s,a);push(s,b);push(s,a);}else{Object c=pop(s);push(s,a);push(s,c);push(s,b);push(s,a);}}else{Object c=pop(s);if(size(c)==2){push(s,b);push(s,a);push(s,c);push(s,b);push(s,a);}else{Object e=pop(s);push(s,b);push(s,a);push(s,e);push(s,c);push(s,b);push(s,a);}}}
                case SWAP -> {Object a=pop(s),b=pop(s);push(s,a);push(s,b);}
                case IADD,ISUB,IMUL,IDIV,IREM,IAND,IOR,IXOR,ISHL,ISHR,IUSHR -> {int b=i(pop(s)),a=i(pop(s));push(s,switch(op){case IADD->a+b;case ISUB->a-b;case IMUL->a*b;case IDIV->a/b;case IREM->a%b;case IAND->a&b;case IOR->a|b;case IXOR->a^b;case ISHL->a<<b;case ISHR->a>>b;default->a>>>b;});}
                case LADD,LSUB,LMUL,LDIV,LREM,LAND,LOR,LXOR -> {long b=l(pop(s)),a=l(pop(s));push(s,switch(op){case LADD->a+b;case LSUB->a-b;case LMUL->a*b;case LDIV->a/b;case LREM->a%b;case LAND->a&b;case LOR->a|b;default->a^b;});}
                case LSHL,LSHR,LUSHR -> {int b=i(pop(s));long a=l(pop(s));push(s,op==LSHL?a<<b:op==LSHR?a>>b:a>>>b);}
                case FADD,FSUB,FMUL,FDIV,FREM -> {float b=f(pop(s)),a=f(pop(s));push(s,op==FADD?a+b:op==FSUB?a-b:op==FMUL?a*b:op==FDIV?a/b:a%b);}
                case DADD,DSUB,DMUL,DDIV,DREM -> {double b=d(pop(s)),a=d(pop(s));push(s,op==DADD?a+b:op==DSUB?a-b:op==DMUL?a*b:op==DDIV?a/b:a%b);}
                case INEG -> push(s,-i(pop(s)));case LNEG -> push(s,-l(pop(s)));case FNEG -> push(s,-f(pop(s)));case DNEG -> push(s,-d(pop(s)));
                case I2L,F2L,D2L -> push(s,l(pop(s)));case I2F,L2F,D2F -> push(s,f(pop(s)));case I2D,L2D,F2D -> push(s,d(pop(s)));
                case L2I,F2I,D2I -> push(s,i(pop(s)));case I2B -> push(s,(int)(byte)i(pop(s)));case I2C -> push(s,(int)(char)i(pop(s)));case I2S -> push(s,(int)(short)i(pop(s)));
                case LCMP -> {long b=l(pop(s)),a=l(pop(s));push(s,Long.compare(a,b));}
                case FCMPL,FCMPG,DCMPL,DCMPG -> {double b=d(pop(s)),a=d(pop(s));push(s,Double.isNaN(a)||Double.isNaN(b)?(op==FCMPL||op==DCMPL?-1:1):Double.compare(a,b));}
                case GOTO -> pc=indices.get(((JumpInsnNode)n).label)-1;
                case IFEQ,IFNE,IFLT,IFGE,IFGT,IFLE -> {int a=i(pop(s));boolean yes=switch(op){case IFEQ->a==0;case IFNE->a!=0;case IFLT->a<0;case IFGE->a>=0;case IFGT->a>0;default->a<=0;};if(yes)pc=indices.get(((JumpInsnNode)n).label)-1;}
                case IF_ICMPEQ,IF_ICMPNE,IF_ICMPLT,IF_ICMPGE,IF_ICMPGT,IF_ICMPLE -> {int b=i(pop(s)),a=i(pop(s));boolean yes=switch(op){case IF_ICMPEQ->a==b;case IF_ICMPNE->a!=b;case IF_ICMPLT->a<b;case IF_ICMPGE->a>=b;case IF_ICMPGT->a>b;default->a<=b;};if(yes)pc=indices.get(((JumpInsnNode)n).label)-1;}
                case IF_ACMPEQ,IF_ACMPNE -> {Object b=un(pop(s)),a=un(pop(s));if((a==b)==(op==IF_ACMPEQ))pc=indices.get(((JumpInsnNode)n).label)-1;}
                case IFNULL,IFNONNULL -> {if((un(pop(s))==null)==(op==IFNULL))pc=indices.get(((JumpInsnNode)n).label)-1;}
                case TABLESWITCH -> {int k=i(pop(s));TableSwitchInsnNode x=(TableSwitchInsnNode)n;pc=indices.get(k>=x.min&&k<=x.max?x.labels.get(k-x.min):x.dflt)-1;}
                case LOOKUPSWITCH -> {int k=i(pop(s));LookupSwitchInsnNode x=(LookupSwitchInsnNode)n;int j=x.keys.indexOf(k);pc=indices.get(j<0?x.dflt:x.labels.get(j))-1;}
                case NEW -> {String cl=((TypeInsnNode)n).desc;if(!ALLOWED.contains(cl))throw new Stop("new "+cl);push(s,new Pending(cl));}
                case NEWARRAY -> {int len=i(pop(s));int typ=((IntInsnNode)n).operand;push(s,switch(typ){case T_BOOLEAN->new boolean[len];case T_BYTE->new byte[len];case T_CHAR->new char[len];case T_SHORT->new short[len];case T_INT->new int[len];case T_LONG->new long[len];case T_FLOAT->new float[len];default->new double[len];});}
                case ANEWARRAY -> {int len=i(pop(s));String ty=((TypeInsnNode)n).desc;Class<?> ct=ALLOWED.contains(ty)?Class.forName(ty.replace('/','.')):Object.class;push(s,Array.newInstance(ct,len));}
                case ARRAYLENGTH -> push(s,Array.getLength(un(pop(s))));
                case IALOAD,LALOAD,FALOAD,DALOAD,AALOAD,BALOAD,CALOAD,SALOAD -> {int ix=i(pop(s));Object arr=un(pop(s));Object v=Array.get(arr,ix);if(v instanceof Byte||v instanceof Short||v instanceof Character||v instanceof Boolean)v=i(v);push(s,v);}
                case IASTORE,LASTORE,FASTORE,DASTORE,AASTORE,BASTORE,CASTORE,SASTORE -> {Object v=pop(s);int ix=i(pop(s));Object ar=un(pop(s));Array.set(ar,ix,convert(v,ar.getClass().getComponentType()));}
                case GETSTATIC -> {FieldInsnNode x=(FieldInsnNode)n;if(classes.containsKey(x.owner)){initialize(x.owner);push(s,fields.get(x.owner+"."+x.name));}else{if(!ALLOWED.contains(x.owner))throw new Stop("getstatic "+x.owner+"."+x.name);push(s,Class.forName(x.owner.replace('/','.')).getField(x.name).get(null));}}
                case PUTSTATIC -> {FieldInsnNode x=(FieldInsnNode)n;if(!x.owner.equals(owner))throw new Stop("cross-class store");fields.put(owner+"."+x.name,un(pop(s)));if(m.name.equals("<clinit>")&&s.isEmpty())lastConstantStore.put(owner,n);}
                case CHECKCAST -> {} case INSTANCEOF -> {Object a=un(pop(s));String cl=((TypeInsnNode)n).desc;if(!ALLOWED.contains(cl))throw new Stop("instanceof "+cl);push(s,Class.forName(cl.replace('/','.')).isInstance(a)?1:0);}
                case INVOKESTATIC,INVOKEVIRTUAL,INVOKESPECIAL,INVOKEINTERFACE -> {MethodInsnNode x=(MethodInsnNode)n;Type[] ts=Type.getArgumentTypes(x.desc);Object[] av=new Object[ts.length];for(int k=av.length-1;k>=0;k--)av[k]=pop(s);Object rec=op==INVOKESTATIC?null:pop(s);Object v=call(x,rec,av);if(Type.getReturnType(x.desc).getSort()!=Type.VOID)push(s,v);}
                case MONITORENTER,MONITOREXIT -> pop(s);
                case IRETURN,LRETURN,FRETURN,DRETURN,ARETURN -> {return un(pop(s));}case RETURN -> {return null;}
                default -> throw new Stop("unsupported opcode "+op);
            }
            } catch(Stop ex){if(m.name.equals("<clinit>"))initializationLocals.put(owner,locals.clone());throw ex;} catch(Throwable ex){if(m.name.equals("<clinit>"))initializationLocals.put(owner,locals.clone());throw new Stop(owner+"."+m.name+" at "+pc+" op "+op+": "+ex);}
        }
        return null;
    }
}
