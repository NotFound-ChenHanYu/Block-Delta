import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import javax.lang.model.element.*;
import javax.lang.model.type.*;
import javax.lang.model.util.*;
import javax.tools.*;
import com.sun.source.tree.*;
import com.sun.source.util.*;

/** Use javac symbol bindings for simultaneous semantic renaming and safe redundant-cast cleanup. */
public final class SourcePolish {
    record Edit(int start,int end,String text) {}
    record Rename(String kind,String owner,String oldName,String descriptor,String newName) {}
    static final Map<String,String> classNames=new HashMap<>();
    static final List<Rename> renames=new ArrayList<>();
    static Trees trees; static Types types; static Elements elements;
    static String descriptor(TypeMirror t){
        return switch(t.getKind()){
            case BOOLEAN->"Z";case BYTE->"B";case CHAR->"C";case SHORT->"S";case INT->"I";case LONG->"J";case FLOAT->"F";case DOUBLE->"D";case VOID->"V";
            case ARRAY->"["+descriptor(((ArrayType)t).getComponentType());
            case DECLARED->"L"+elements.getBinaryName((TypeElement)((DeclaredType)t).asElement()).toString().replace('.','/')+";";
            case TYPEVAR,WILDCARD,INTERSECTION->descriptor(types.erasure(t));default->"?";
        };
    }
    static String elementDescriptor(Element e){if(e instanceof ExecutableElement method)return "("+String.join("",method.getParameters().stream().map(p->descriptor(p.asType())).toList())+")"+descriptor(method.getReturnType());return descriptor(e.asType());}
    static String replacement(Element e){
        if(e==null||!(e.getEnclosingElement() instanceof TypeElement owner))return null;
        String kind=e instanceof ExecutableElement?"method":e.getKind()==ElementKind.FIELD||e.getKind()==ElementKind.ENUM_CONSTANT?"field":"";
        for(Rename r:renames)if(r.kind.equals(kind)&&r.owner.equals(owner.getQualifiedName().toString())&&r.oldName.equals(e.getSimpleName().toString())&&(r.descriptor.isEmpty()||r.descriptor.equals(elementDescriptor(e))))return r.newName;
        return null;
    }
    public static void main(String[] args)throws Exception {
        Path root=Path.of(args[0]).toAbsolutePath().normalize();String cp=Files.readString(Path.of(args[1]));
        if(!args[2].equals("-"))for(String row:Files.readAllLines(Path.of(args[2]))){String[] p=row.split("\t",-1);if(p.length<5)continue;if(p[0].equals("class"))classNames.put(p[1].replace('/','.'),p[4].replace('/','.'));else renames.add(new Rename(p[0],p[1].replace('/','.'),p[2],p[3],p[4]));}
        boolean clean=args.length>3&&args[3].equals("clean");
        JavaCompiler compiler=ToolProvider.getSystemJavaCompiler();DiagnosticCollector<JavaFileObject> diagnostics=new DiagnosticCollector<>();StandardJavaFileManager fm=compiler.getStandardFileManager(diagnostics,null,java.nio.charset.StandardCharsets.UTF_8);
        List<Path> paths;try(var stream=Files.walk(root)){paths=stream.filter(p->p.toString().endsWith(".java")).toList();}
        JavacTask task=(JavacTask)compiler.getTask(null,fm,diagnostics,List.of("-proc:none","-classpath",cp,"-encoding","UTF-8"),null,fm.getJavaFileObjectsFromPaths(paths));
        List<CompilationUnitTree> units=new ArrayList<>();task.parse().forEach(units::add);task.analyze();
        long errors=diagnostics.getDiagnostics().stream().filter(d->d.getKind()==Diagnostic.Kind.ERROR).count();if(errors!=0){for(var d:diagnostics.getDiagnostics())if(d.getKind()==Diagnostic.Kind.ERROR)System.err.println(d);throw new IllegalStateException("Source binding requires a successful compile; errors="+errors);}
        trees=Trees.instance(task);types=task.getTypes();elements=task.getElements();int total=0;
        for(CompilationUnitTree unit:units){Path path=Path.of(unit.getSourceFile().toUri()).toAbsolutePath().normalize();String text=Files.readString(path);List<Edit> edits=new ArrayList<>();Map<Integer,Edit> unique=new HashMap<>();SourcePositions positions=trees.getSourcePositions();
            class Visitor extends TreePathScanner<Void,Void>{
                void edit(int start,int end,String value){if(start<0||end>text.length()||start>end)return;if(text.substring(start,end).equals(value))return;Edit change=new Edit(start,end,value);Edit previous=unique.putIfAbsent(start,change);if(previous==null)edits.add(change);else if(!previous.equals(change))throw new IllegalStateException("Conflicting source edits "+path+" "+previous+" "+change);}
                int start(Tree t){return (int)positions.getStartPosition(unit,t);}int end(Tree t){return (int)positions.getEndPosition(unit,t);}
                void suffix(Tree tree,Element element){String value=replacement(element);if(value!=null){String old=element.getSimpleName().toString();int finish=end(tree);if(finish>=old.length()&&text.substring(finish-old.length(),finish).equals(old))edit(finish-old.length(),finish,value);}}
                @Override public Void visitIdentifier(IdentifierTree node,Void p){Element e=trees.getElement(getCurrentPath());if(e instanceof TypeElement type){String name=classNames.get(type.getQualifiedName().toString());if(name!=null)edit(start(node),end(node),name);}else suffix(node,e);return super.visitIdentifier(node,p);}
                @Override public Void visitMemberSelect(MemberSelectTree node,Void p){Element e=trees.getElement(getCurrentPath());if(e instanceof TypeElement type){String name=classNames.get(type.getQualifiedName().toString());if(name!=null){edit(start(node),end(node),name);return null;}}suffix(node,e);return super.visitMemberSelect(node,p);}
                @Override public Void visitMemberReference(MemberReferenceTree node,Void p){suffix(node,trees.getElement(getCurrentPath()));return super.visitMemberReference(node,p);}
                @Override public Void visitMethod(MethodTree node,Void p){Element e=trees.getElement(getCurrentPath());String name=replacement(e);String old=node.getName().toString();
                    if(e instanceof ExecutableElement method&&method.getKind()==ElementKind.CONSTRUCTOR&&method.getEnclosingElement() instanceof TypeElement type&&classNames.containsKey(type.getQualifiedName().toString())){old=type.getSimpleName().toString();String fq=classNames.get(type.getQualifiedName().toString());name=fq.substring(fq.lastIndexOf('.')+1);}
                    if(name!=null&&start(node)>=0){int limit=node.getBody()!=null?start(node.getBody()):end(node);if(!node.getParameters().isEmpty())limit=start(node.getParameters().get(0));String header=text.substring(start(node),Math.max(start(node),limit));Matcher match=Pattern.compile("\\b"+Pattern.quote(old)+"\\s*\\(").matcher(header);int at=-1;while(match.find())at=match.start();if(at>=0)edit(start(node)+at,start(node)+at+old.length(),name);}
                    return super.visitMethod(node,p);
                }
                @Override public Void visitVariable(VariableTree node,Void p){Element e=trees.getElement(getCurrentPath());String name=replacement(e);if(name!=null&&start(node)>=0){int begin=node.getType()!=null?end(node.getType()):start(node),finish=node.getInitializer()!=null?start(node.getInitializer()):end(node);if(begin>=0&&finish>=begin){Matcher match=Pattern.compile("\\b"+Pattern.quote(node.getName().toString())+"\\b").matcher(text.substring(begin,finish));if(match.find())edit(begin+match.start(),begin+match.end(),name);}}return super.visitVariable(node,p);}
                @Override public Void visitClass(ClassTree node,Void p){Element e=trees.getElement(getCurrentPath());if(e instanceof TypeElement type&&classNames.containsKey(type.getQualifiedName().toString())&&start(node)>=0){String fq=classNames.get(type.getQualifiedName().toString());String name=fq.substring(fq.lastIndexOf('.')+1);int finish=node.getMembers().isEmpty()?end(node):Math.min(end(node),start(node)+1500);Matcher match=Pattern.compile("\\b(?:class|record|enum|interface)\\s+("+Pattern.quote(type.getSimpleName().toString())+")\\b").matcher(text.substring(start(node),finish));if(match.find())edit(start(node)+match.start(1),start(node)+match.end(1),name);}
                    return super.visitClass(node,p);
                }
                @Override public Void visitTypeCast(TypeCastTree node,Void p){if(clean){TypeMirror actual=trees.getTypeMirror(new TreePath(getCurrentPath(),node.getExpression())),target=trees.getTypeMirror(new TreePath(getCurrentPath(),node.getType()));if(actual!=null&&target!=null&&types.isSameType(actual,target))edit(start(node),start(node.getExpression()),"");}return super.visitTypeCast(node,p);}
                @Override public Void visitParenthesized(ParenthesizedTree node,Void p){Tree parent=getCurrentPath().getParentPath()==null?null:getCurrentPath().getParentPath().getLeaf();boolean required=parent instanceof IfTree||parent instanceof WhileLoopTree||parent instanceof DoWhileLoopTree||parent instanceof SwitchTree||parent instanceof SwitchExpressionTree||parent instanceof SynchronizedTree;if(clean&&!required&&Set.of(Tree.Kind.IDENTIFIER,Tree.Kind.MEMBER_SELECT,Tree.Kind.METHOD_INVOCATION,Tree.Kind.NEW_CLASS,Tree.Kind.ARRAY_ACCESS,Tree.Kind.STRING_LITERAL,Tree.Kind.BOOLEAN_LITERAL,Tree.Kind.INT_LITERAL,Tree.Kind.LONG_LITERAL,Tree.Kind.FLOAT_LITERAL,Tree.Kind.DOUBLE_LITERAL).contains(node.getExpression().getKind())){edit(start(node),start(node)+1,"");edit(end(node)-1,end(node),"");}return super.visitParenthesized(node,p);}
            }
            new Visitor().scan(unit,null);
            Path output=path;String oldPackage=unit.getPackageName()==null?"":unit.getPackageName().toString();for(Tree declaration:unit.getTypeDecls())if(declaration instanceof ClassTree cls){String fq=oldPackage+"."+cls.getSimpleName();String target=classNames.get(fq);if(target!=null){String targetPackage=target.substring(0,target.lastIndexOf('.'));Tree packageName=unit.getPackageName();int a=(int)positions.getStartPosition(unit,packageName),b=(int)positions.getEndPosition(unit,packageName);edits.add(new Edit(a,b,targetPackage));output=root.resolve(target.replace('.','/')+".java").normalize();if(!output.startsWith(root))throw new IllegalStateException("Output outside source root");break;}}
            edits.sort(Comparator.comparingInt(Edit::start).reversed());int last=text.length()+1;StringBuilder result=new StringBuilder(text);for(Edit edit:edits){if(edit.end>last)throw new IllegalStateException("Overlapping edits "+path+" "+edit);result.replace(edit.start,edit.end,edit.text);last=edit.start;}Files.createDirectories(output.getParent());Files.writeString(output,result.toString());if(!output.equals(path))Files.delete(path);total+=edits.size();
        }
        fm.close();System.out.println("Applied "+total+" bound source edits to "+units.size()+" files");
    }
}
