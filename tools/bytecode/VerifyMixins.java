import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import java.util.regex.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import com.google.gson.*;
import org.spongepowered.asm.mixin.injection.selectors.ITargetSelector;
import org.spongepowered.asm.mixin.injection.selectors.ElementNode;
import org.spongepowered.asm.mixin.injection.struct.MemberInfo;

/** Read-only inspection of rebuilt Mixin annotations against dependency class bytes.
 * Never defines, initializes or transforms a sample or Minecraft class.
 */
public final class VerifyMixins implements Opcodes {
    static final String MIXIN="Lorg/spongepowered/asm/mixin/Mixin;";
    static final String SHADOW="Lorg/spongepowered/asm/mixin/Shadow;";
    static final String ACCESSOR="Lorg/spongepowered/asm/mixin/gen/Accessor;";
    static final String INVOKER="Lorg/spongepowered/asm/mixin/gen/Invoker;";
    final Map<String,ClassNode> cache=new HashMap<>();
    final Map<String,String> origins=new HashMap<>();
    final List<ZipFile> libraries=new ArrayList<>();
    final List<Path> directories=new ArrayList<>();
    final List<Map<String,Object>> checks=new ArrayList<>();
    final Set<String> active=new HashSet<>();
    final Map<String,String> configuredBy=new LinkedHashMap<>();
    int mixinCount, injectorCount, shadowCount;
    static List<AnnotationNode> annotations(List<AnnotationNode> a,List<AnnotationNode> b){List<AnnotationNode> r=new ArrayList<>();if(a!=null)r.addAll(a);if(b!=null)r.addAll(b);return r;}
    static Object value(AnnotationNode a,String key,Object fallback){if(a.values!=null)for(int i=0;i<a.values.size();i+=2)if(a.values.get(i).equals(key))return a.values.get(i+1);return fallback;}
    static List<?> list(Object x){return x instanceof List<?> l?l:List.of(x);}
    static AnnotationNode annotation(List<AnnotationNode> a,String desc){return a.stream().filter(x->x.desc.equals(desc)).findFirst().orElse(null);}
    void check(String mixin,String target,String kind,String member,String status,String detail,Object evidence){
        Map<String,Object> row=new LinkedHashMap<>();row.put("mixin",mixin);row.put("configured",active.contains(mixin));row.put("target",target);row.put("kind",kind);row.put("member",member);row.put("status",status);row.put("detail",detail);if(evidence!=null)row.put("evidence",evidence);checks.add(row);
    }
    ClassNode read(String name)throws IOException {
        if(cache.containsKey(name))return cache.get(name);
        byte[] bytes=null;String origin=null;
        for(Path directory:directories){Path p=directory.resolve(name+".class");if(Files.exists(p)){bytes=Files.readAllBytes(p);origin=p.toString();break;}}
        if(bytes==null)for(ZipFile z:libraries){ZipEntry e=z.getEntry(name+".class");if(e!=null){bytes=z.getInputStream(e).readAllBytes();origin=z.getName();break;}}
        if(bytes==null&&name.startsWith("java/"))try(InputStream in=ClassLoader.getSystemResourceAsStream(name+".class")){if(in!=null){bytes=in.readAllBytes();origin="JDK runtime image";}}
        ClassNode c=null;if(bytes!=null){c=new ClassNode();new ClassReader(bytes).accept(c,0);origins.put(name,origin);}cache.put(name,c);return c;
    }
    record FoundMethod(String owner,MethodNode method){}
    record FoundField(String owner,FieldNode field){}
    List<FoundMethod> methods(String owner,String name,String desc,Set<String> seen)throws IOException {
        if(owner==null||!seen.add(owner))return List.of();ClassNode c=read(owner);if(c==null)return List.of();List<FoundMethod> found=new ArrayList<>();
        for(MethodNode m:c.methods)if(m.name.equals(name)&&(desc==null||m.desc.equals(desc)))found.add(new FoundMethod(owner,m));
        if(!found.isEmpty()||name.equals("<init>")||name.equals("<clinit>"))return found;
        found.addAll(methods(c.superName,name,desc,seen));for(String parent:c.interfaces)found.addAll(methods(parent,name,desc,seen));return found;
    }
    FoundField field(String owner,String name,String desc,Set<String> seen)throws IOException {
        if(owner==null||!seen.add(owner))return null;ClassNode c=read(owner);if(c==null)return null;
        for(FieldNode f:c.fields)if(f.name.equals(name)&&(desc==null||f.desc.equals(desc)))return new FoundField(owner,f);
        FoundField inherited=field(c.superName,name,desc,seen);if(inherited!=null)return inherited;for(String parent:c.interfaces){inherited=field(parent,name,desc,seen);if(inherited!=null)return inherited;}return null;
    }
    List<String> hierarchy(String owner)throws IOException {
        List<String> chain=new ArrayList<>();Set<String> seen=new HashSet<>();while(owner!=null&&seen.add(owner)){chain.add(owner);ClassNode node=read(owner);owner=node==null?null:node.superName;}return chain;
    }
    static String[] selector(String selector){if(selector.startsWith("L")&&selector.contains(";"))selector=selector.substring(selector.indexOf(';')+1);int at=selector.indexOf('(');return at<0?new String[]{selector,null}:new String[]{selector.substring(0,at),selector.substring(at)};}
    List<FoundMethod> injectionTargets(String owner,String selection)throws IOException {
        ClassNode c=read(owner);if(c==null)return List.of();
        ITargetSelector selector=MemberInfo.parse(selection,null).configure(ITargetSelector.Configure.SELECT_MEMBER);
        List<FoundMethod> result=new ArrayList<>();
        for(MethodNode method:c.methods)if(selector.match(ElementNode.of(c,method)).isExactMatch()){
            result.add(new FoundMethod(owner,method));if(result.size()>=selector.getMaxMatchCount())break;
        }
        return result;
    }
    static boolean typeEqual(Type a,Type b){return a.equals(b);}
    static boolean prefix(Type[] full,Type[] prefix){if(prefix.length>full.length)return false;for(int i=0;i<prefix.length;i++)if(!typeEqual(full[i],prefix[i]))return false;return true;}
    boolean injectSignature(MethodNode handler,MethodNode target){
        Type[] h=Type.getArgumentTypes(handler.desc),t=Type.getArgumentTypes(target.desc);int callback=-1;
        for(int i=0;i<h.length;i++)if(h[i].getDescriptor().equals("Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfo;")||h[i].getDescriptor().equals("Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable;")){callback=i;break;}
        if(callback<0||!Type.getReturnType(handler.desc).equals(Type.VOID_TYPE))return false;
        boolean returns=Type.getReturnType(target.desc).getSort()!=Type.VOID;
        if(returns!=h[callback].getDescriptor().contains("Returnable"))return false;
        if(callback!=0&&(callback!=t.length||!prefix(t,Arrays.copyOf(h,callback))))return false;
        return ((handler.access&ACC_STATIC)!=0)==((target.access&ACC_STATIC)!=0);
    }
    static List<AnnotationNode> ats(AnnotationNode injector){List<AnnotationNode> result=new ArrayList<>();for(Object a:list(value(injector,"at",List.of())))if(a instanceof AnnotationNode node)result.add(node);return result;}
    static String nodeReference(AbstractInsnNode n){if(n instanceof MethodInsnNode x)return "L"+x.owner+";"+x.name+x.desc;if(n instanceof FieldInsnNode x)return "L"+x.owner+";"+x.name+":"+x.desc;return null;}
    static boolean targetMatches(String reference,String requested){return Objects.equals(reference,requested);}
    List<AbstractInsnNode> atMatches(MethodNode method,AnnotationNode at){
        String kind=(String)value(at,"value","");String target=(String)value(at,"target","");int opcode=((Number)value(at,"opcode",-1)).intValue();List<AbstractInsnNode> matches=new ArrayList<>();
        for(AbstractInsnNode n:method.instructions){int op=n.getOpcode();if(op<0)continue;
            boolean match=switch(kind){case "HEAD"->matches.isEmpty();case "RETURN","TAIL"->op>=IRETURN&&op<=RETURN;case "INVOKE","INVOKE_ASSIGN"->n instanceof MethodInsnNode&&targetMatches(nodeReference(n),target);case "FIELD"->n instanceof FieldInsnNode&&targetMatches(nodeReference(n),target);case "NEW"->n instanceof TypeInsnNode x&&op==NEW&&(target.equals(x.desc)||target.equals("L"+x.desc+";"));default->false;};
            if(match&&(opcode<0||op==opcode))matches.add(n);if(kind.equals("HEAD")&&!matches.isEmpty())break;
        }
        if(kind.equals("TAIL")&&!matches.isEmpty())return List.of(matches.getLast());return matches;
    }
    boolean memberReferenceExists(String target)throws IOException {
        Matcher matcher=Pattern.compile("^L([^;]+);([^(:]+)(.*)$").matcher(target);if(!matcher.matches())return false;String owner=matcher.group(1),name=matcher.group(2),suffix=matcher.group(3);
        return suffix.startsWith("(")?!methods(owner,name,suffix,new HashSet<>()).isEmpty():suffix.startsWith(":")&&field(owner,name,suffix.substring(1),new HashSet<>())!=null;
    }
    static String signatureStatus(MethodNode handler,AbstractInsnNode match,String injector){
        Type[] args=Type.getArgumentTypes(handler.desc);Type result=Type.getReturnType(handler.desc);List<Type> expected=new ArrayList<>();Type returns=null;
        if(match instanceof MethodInsnNode call){returns=Type.getReturnType(call.desc);if(injector.endsWith("/Redirect;")){if(call.getOpcode()!=INVOKESTATIC)expected.add(Type.getObjectType(call.owner));expected.addAll(Arrays.asList(Type.getArgumentTypes(call.desc)));}else expected.add(returns);}
        else if(match instanceof FieldInsnNode f){returns=Type.getType(f.desc);if(injector.endsWith("/Redirect;")){if(f.getOpcode()==GETFIELD||f.getOpcode()==PUTFIELD)expected.add(Type.getObjectType(f.owner));if(f.getOpcode()==PUTFIELD||f.getOpcode()==PUTSTATIC){expected.add(returns);returns=Type.VOID_TYPE;}}else expected.add(returns);}
        if(returns==null)return "not_applicable";
        if(!result.equals(returns)||args.length<expected.size())return "mismatch";for(int i=0;i<expected.size();i++)if(!args[i].equals(expected.get(i)))return "mismatch";return "matched";
    }
    void injector(String mixin,String owner,MethodNode handler,AnnotationNode annotation)throws IOException {
        injectorCount++;String annotationName=annotation.desc.substring(annotation.desc.lastIndexOf('/')+1,annotation.desc.length()-1);List<?> selectors=list(value(annotation,"method",List.of()));
        if(selectors.isEmpty()){check(mixin,owner,annotationName,handler.name+handler.desc,"unsupported","No method selector in annotation",null);return;}
        for(Object selected:selectors){String selection=selected.toString();String[] parsed=selector(selection);List<FoundMethod> targets=injectionTargets(owner,selection);
            if(targets.isEmpty()){check(mixin,owner,annotationName,selection,"error","No target method matches selector",null);continue;}
            List<String> candidates=targets.stream().map(x->x.owner+"."+x.method.name+x.method.desc).toList();
            check(mixin,owner,annotationName+" method",selection,"matched","Resolved with installed Mixin MemberInfo SELECT_MEMBER parser and dependency declaration order"+(targets.size()>1?" to multiple overloads":""),candidates);
            for(FoundMethod target:targets){
                if(annotationName.equals("Inject"))check(mixin,owner,"Inject handler",handler.name+handler.desc,injectSignature(handler,target.method)?"matched":"error","Callback argument descriptor/staticness against "+target.owner+"."+target.method.name+target.method.desc,null);
                for(AnnotationNode at:ats(annotation)){
                    String kind=(String)value(at,"value","");String ref=(String)value(at,"target","");int ordinal=((Number)value(at,"ordinal",-1)).intValue();List<AbstractInsnNode> matches=atMatches(target.method,at);
                    boolean supported=Set.of("HEAD","TAIL","RETURN","INVOKE","INVOKE_ASSIGN","FIELD","NEW").contains(kind);
                    String status=!supported?"unsupported":matches.isEmpty()||(ordinal>=0&&ordinal>=matches.size())?"error":"matched";
                    if(!ref.isEmpty()&&!memberReferenceExists(ref))status="error";
                    Map<String,Object> evidence=new LinkedHashMap<>();evidence.put("instructionMatches",matches.size());evidence.put("ordinal",ordinal);evidence.put("method",target.owner+"."+target.method.name+target.method.desc);if(!ref.isEmpty())evidence.put("memberReferenceResolves",memberReferenceExists(ref));
                    check(mixin,owner,"At "+kind,ref.isEmpty()?selection:ref,status,"Instruction scan of actual dependency class bytecode",evidence);
                    if((annotationName.equals("Redirect")||annotationName.equals("ModifyExpressionValue"))&&!matches.isEmpty()){
                        String signature=signatureStatus(handler,matches.get(ordinal<0?0:Math.min(ordinal,matches.size()-1)),annotation.desc);
                        check(mixin,owner,annotationName+" handler",handler.name+handler.desc,signature.equals("matched")?"matched":signature.equals("mismatch")?"error":"unsupported","Handler prefix and return descriptor against matched instruction",null);
                    }
                    if(annotationName.equals("ModifyVariable")){
                        Type[] h=Type.getArgumentTypes(handler.desc);Type result=Type.getReturnType(handler.desc);boolean valid=h.length>=1&&h[0].equals(result)&&Arrays.asList(Type.getArgumentTypes(target.method.desc)).contains(result);
                        check(mixin,owner,"ModifyVariable handler",handler.name+handler.desc,valid?"matched":"error","argsOnly variable type exists in target method arguments",null);
                    }
                }
            }
        }
    }
    void mixin(ClassNode mixin)throws IOException {
        String name=mixin.name;List<AnnotationNode> annotations=annotations(mixin.visibleAnnotations,mixin.invisibleAnnotations);AnnotationNode info=annotation(annotations,MIXIN);if(info==null)return;mixinCount++;
        List<String> targets=new ArrayList<>();for(Object t:list(value(info,"value",List.of())))if(t instanceof Type type)targets.add(type.getInternalName());for(Object t:list(value(info,"targets",List.of())))targets.add(t.toString().replace('.','/'));
        boolean pseudo=annotation(annotations,"Lorg/spongepowered/asm/mixin/Pseudo;")!=null;
        for(String target:targets){ClassNode targetClass=read(target);if(targetClass==null){check(name,target,"class",target,pseudo?"optional_missing":"error","Target class bytes unavailable",null);continue;}
            List<String> hierarchy=hierarchy(target);
            check(name,target,"class",target,"matched","Read actual dependency metadata",Map.of("origin",origins.get(target),"superclass",String.valueOf(targetClass.superName),"pseudo",pseudo,"hierarchy",hierarchy));
            boolean compatible=mixin.superName==null||mixin.superName.equals("java/lang/Object")||hierarchy.subList(1,hierarchy.size()).contains(mixin.superName);
            check(name,target,"Mixin superclass",String.valueOf(mixin.superName),compatible?"matched":"error","Mixin superclass must occur in target superclass chain",hierarchy);
            for(FieldNode f:mixin.fields){AnnotationNode shadow=annotation(annotations(f.visibleAnnotations,f.invisibleAnnotations),SHADOW);if(shadow==null)continue;shadowCount++;FoundField match=field(target,f.name,f.desc,new HashSet<>());boolean valid=match!=null&&((f.access&ACC_STATIC)==(match.field.access&ACC_STATIC));check(name,target,"Shadow field",f.name+":"+f.desc,valid?"matched":"error","Exact field descriptor/staticness with inherited resolution",match==null?null:match.owner);}
            for(MethodNode m:mixin.methods){for(AnnotationNode a:annotations(m.visibleAnnotations,m.invisibleAnnotations)){
                if(a.desc.equals(SHADOW)){shadowCount++;String prefix=(String)value(a,"prefix","shadow$");String method=m.name.startsWith(prefix)?m.name.substring(prefix.length()):m.name;List<FoundMethod> found=methods(target,method,m.desc,new HashSet<>());check(name,target,"Shadow method",method+m.desc,found.isEmpty()?"error":"matched","Exact method descriptor with inherited resolution",found.stream().map(x->x.owner).toList());}
                else if(a.desc.equals(INVOKER)){String method=(String)value(a,"value","");if(method.isEmpty()){method=m.name.replaceFirst("^(call|invoke)","");method=Character.toLowerCase(method.charAt(0))+method.substring(1);}List<FoundMethod> found=methods(target,method,m.desc,new HashSet<>());check(name,target,"Invoker",method+m.desc,found.isEmpty()?"error":"matched","Exact invoker target descriptor with inherited resolution",found.stream().map(x->x.owner).toList());}
                else if(a.desc.equals(ACCESSOR)){String fieldName=(String)value(a,"value","");if(fieldName.isEmpty()){fieldName=m.name.replaceFirst("^(get|set|is)","");fieldName=Character.toLowerCase(fieldName.charAt(0))+fieldName.substring(1);}Type[] args=Type.getArgumentTypes(m.desc);String desc=(args.length==0?Type.getReturnType(m.desc):args[0]).getDescriptor();FoundField found=field(target,fieldName,desc,new HashSet<>());check(name,target,"Accessor",fieldName+":"+desc,found==null?"error":"matched","Exact accessor target descriptor with inherited resolution",found==null?null:found.owner);}
                else if(a.desc.startsWith("Lorg/spongepowered/asm/mixin/injection/")||a.desc.startsWith("Lcom/llamalad7/mixinextras/injector/"))injector(name,target,m,a);
            }}
        }
    }
    public static void main(String[] args)throws Exception {
        VerifyMixins verifier=new VerifyMixins();Path root=Path.of(args[0]),classes=Path.of(args[1]);String classpath=Files.readString(root.resolve("analysis/compile-classpath.txt")).strip();
        for(String item:classpath.split(Pattern.quote(File.pathSeparator))){Path p=Path.of(item);if(Files.isDirectory(p))verifier.directories.add(p);else if(Files.exists(p)&&item.endsWith(".jar"))verifier.libraries.add(new ZipFile(p.toFile()));}
        Gson gson=new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();JsonObject mod=JsonParser.parseString(Files.readString(root.resolve("src/main/resources/fabric.mod.json"))).getAsJsonObject();List<String> configPaths=new ArrayList<>();
        for(JsonElement configuration:mod.getAsJsonArray("mixins")){String filename=configuration.isJsonPrimitive()?configuration.getAsString():configuration.getAsJsonObject().get("config").getAsString();configPaths.add(filename);JsonObject config=JsonParser.parseString(Files.readString(root.resolve("src/main/resources").resolve(filename))).getAsJsonObject();String pkg=config.get("package").getAsString();for(String section:List.of("mixins","client","server"))if(config.has(section))for(JsonElement entry:config.getAsJsonArray(section)){String name=(pkg+"."+entry.getAsString()).replace('.','/');verifier.active.add(name);verifier.configuredBy.put(name,filename+"#"+section);}}
        List<Path> sources;try(var walk=Files.walk(root.resolve("src/main/java/blockdelta/mixin"))){sources=walk.filter(p->p.toString().endsWith(".java")).sorted().toList();}
        for(Path source:sources){String name="blockdelta/mixin/"+source.getFileName().toString().replace(".java","");Path compiled=classes.resolve(name+".class");if(!Files.exists(compiled)){verifier.check(name,"","compiled Mixin",name,"error","Compiled source class unavailable",compiled.toString());continue;}ClassNode node=new ClassNode();new ClassReader(Files.readAllBytes(compiled)).accept(node,0);verifier.mixin(node);}
        Map<String,Object> summary=new LinkedHashMap<>();summary.put("sourceMixins",sources.size());summary.put("inspectedMixins",verifier.mixinCount);summary.put("configuredMixins",verifier.active.size());summary.put("injectorAnnotations",verifier.injectorCount);summary.put("shadowDeclarations",verifier.shadowCount);summary.put("checks",verifier.checks.size());summary.put("errors",verifier.checks.stream().filter(x->x.get("status").equals("error")).count());summary.put("configuredErrors",verifier.checks.stream().filter(x->x.get("status").equals("error")&&Boolean.TRUE.equals(x.get("configured"))).count());summary.put("unsupported",verifier.checks.stream().filter(x->x.get("status").equals("unsupported")).count());
        Map<String,Object> report=new LinkedHashMap<>();report.put("scope","Static metadata and instruction matching against Minecraft 26.3 dependencies; no Mixin transformer or game launch performed.");report.put("compiledClasses",classes.toString());report.put("configurationFiles",configPaths);report.put("configuredBy",verifier.configuredBy);report.put("summary",summary);report.put("checks",verifier.checks);report.put("limitations",List.of("Successful static matching does not prove successful Mixin transformation or runtime operation.","Slice boundaries, local capture frame reconstruction, mixin priority conflicts, runtime remapping and other-mod transformations are not executed by this audit."));
        Path output=root.resolve("analysis/java/mixin-target-verification.json");Files.writeString(output,gson.toJson(report)+"\n");System.out.println(gson.toJson(summary));for(Map<String,Object> check:verifier.checks)if(check.get("status").equals("error"))System.out.println(gson.toJson(check));
        for(ZipFile zip:verifier.libraries)zip.close();
        if(((Number)summary.get("errors")).longValue()>0)System.exit(1);
    }
}
