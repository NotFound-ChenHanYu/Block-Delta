import blockdelta.client.animation.*;
import blockdelta.client.model.*;
import blockdelta.common.config.*;
import blockdelta.common.medical.MedicalItemType;
import blockdelta.common.weapon.*;
import com.google.gson.GsonBuilder;
import java.io.*;
import java.lang.reflect.Field;
import java.nio.file.*;
import java.util.*;
import org.joml.*;

/** Exercises real asset parsers and CPU sampling, with no OpenGL or sample DLL. */
public final class AssetGeometryProbe {
  private static final List<Map<String,Object>> cases = new ArrayList<>();
  private static final Map<String,Long> counts = new TreeMap<>();
  private static int failures;
  @FunctionalInterface interface Check { void run() throws Exception; }
  private static void count(String key, long n) { counts.merge(key,n,Long::sum); }
  private static void check(String id, Check work) {
    Map<String,Object> result = new LinkedHashMap<>(); result.put("id",id);
    long start=System.nanoTime();
    try { work.run(); result.put("status","passed"); }
    catch(Throwable error) {
      failures++;result.put("status","failed");
      StringWriter trace=new StringWriter();error.printStackTrace(new PrintWriter(trace));
      result.put("exception",trace.toString());
      System.err.println("FAIL "+id+": "+error);
    }
    result.put("milliseconds",(System.nanoTime()-start)/1_000_000L);cases.add(result);
  }
  private static Object field(Object owner,String name) throws Exception {
    Field f=owner.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(owner);
  }
  @SuppressWarnings("unchecked") private static Map<String,?> map(Object owner,String name) throws Exception {
    return (Map<String,?>)field(owner,name);
  }
  private static void finite(float[] values,String what) {
    for(float value:values)if(!Float.isFinite(value))throw new AssertionError(what+" contains "+value);
  }
  private static void matrix(Matrix4f matrix) {
    if(matrix==null)throw new AssertionError("null matrix");finite(matrix.get(new float[16]),"matrix");count("matrices",1);
  }
  private static void matrices(Matrix4f[] matrices) { for(Matrix4f m:matrices)matrix(m); }
  private static void mesh(List<RenderMesh> meshes) {
    if(meshes==null||meshes.isEmpty())throw new AssertionError("No render meshes");
    for(RenderMesh m:meshes) {
      float[] p=m.positions(),n=m.normals(),uv=m.textureCoordinates();int[] ix=m.indices();
      if(p.length%3!=0||p.length!=n.length||uv.length!=p.length/3*2)throw new AssertionError("Mesh dimensions");
      finite(p,"position");finite(n,"normal");finite(uv,"UV");
      for(int index:ix)if(index<0||index>=p.length/3)throw new AssertionError("Invalid mesh index "+index);
      count("renderMeshes",1);count("sampledVertices",p.length/3);count("sampledIndices",ix.length);
    }
  }
  private static void hands(FirstPersonHandPose hands) {
    matrix(hands.leftForearm());matrix(hands.rightForearm());matrix(hands.leftWrist());matrix(hands.rightWrist());matrix(hands.knife());
  }
  private static void camera(CameraPose pose) {
    if(!pose.position().isFinite()||!pose.rotation().isFinite())throw new AssertionError("Nonfinite camera");
    count("cameraSamples",1);
  }
  private static void pose(BonePose pose) {
    for(int i=0;i<pose.boneCount();i++)matrix(pose.boneMatrix(i));count("bonePoseSamples",1);
  }
  private static SortedSet<String> assetClips(WeaponAssets assets) throws Exception {
    SortedSet<String> clips=new TreeSet<>();
    for(String name:List.of("bladeBoneTracks","handBoneTracks","transformSampleTrackByName"))clips.addAll(map(assets,name).keySet());
    return clips;
  }
  private static void sampleAssets(WeaponAssets assets,Set<String> extra) throws Exception {
    SortedSet<String> clips=assetClips(assets);clips.addAll(extra);
    String resourceRoot=String.valueOf(field(assets,"resourceRoot"));
    BonePose bind=assets.bindPose();pose(bind);
    mesh(CpuMeshSkinner.skinPrimaryMeshes(assets.primaryMesh(),assets.meshBoneMatrices(assets.primaryMesh(),bind)));
    mesh(CpuMeshSkinner.skinAlternateMeshes(assets.alternateMesh(),assets.meshBoneMatrices(assets.alternateMesh(),bind)));
    for(String clip:clips) {
      check("assetClip/"+resourceRoot+clip,()->{
        double duration=assets.hasHandClip(clip)?assets.clipDuration(clip):1.0;
        for(double time:new double[]{0.0,duration*.5,duration+.001}) {
          BonePose world=assets.sampleHandBones(clip,time,false);pose(world);
          matrices(assets.meshBoneMatrices(assets.primaryMesh(),world));
          if(assets.hasCameraClip(clip)) {
            BonePose blade=assets.sampleBladeBones(clip,time,false);pose(blade);
            matrices(assets.meshBoneMatrices(assets.alternateMesh(),blade));
          }
          if(assets.hasHandClip(clip)) {
            FirstPersonHandPose hand=assets.sampleHands(clip,time,false);hands(hand);
            AnimationSnapshot snapshot=new AnimationSnapshot(clip,time,1L,null,1,1,null,null);
            for(boolean right:new boolean[]{false,true}) {
              Vector3f offset=assets.handCollisionTracks().sampleHandOffset(snapshot,hand,new Vector3f(.2f,.4f,.1f),right);
              if(!offset.isFinite())throw new AssertionError("Nonfinite hand collision offset");
            }
          }
          camera(assets.sampleCamera(clip,time,false));count("assetClipSamples",1);
        }
        BonePose loop=assets.sampleHandBones(clip,duration+0.25,true);pose(loop);
        mesh(CpuMeshSkinner.skinPrimaryMeshes(assets.primaryMesh(),assets.meshBoneMatrices(assets.primaryMesh(),loop)));
      });
    }
  }
  private static void weapons() {
    for(WeaponDefinition weapon:WeaponRegistry.weapons()) {
      count("weapons",1);
      for(String form:new TreeSet<>(weapon.forms())) {
        count("weaponForms",1);String id=weapon.weaponId()+"/"+form;
        check("weaponDisplayCold/"+id,()->mesh(weapon.meshesForForm(form)));
        check("weaponLoadAndSample/"+id,()->{
          WeaponAssets assets=weapon.assetsForForm(form);
          sampleAssets(assets,weapon.animationForForm(form).clips().keySet());
          mesh(weapon.meshesForForm(form));
          for(RenderQuality quality:RenderQuality.values()) {
            ConfigurationStore.currentConfiguration=ConfigurationStore.defaultConfiguration.withRenderQuality(quality);
            BonePose pose=assets.sampleHandBones("idle",.1,true);
            mesh(CpuMeshSkinner.skinAlternateMeshes(assets.primaryMesh(),assets.meshBoneMatrices(assets.primaryMesh(),pose)));
            BonePose blade=assets.sampleBladeBones("idle",.1,true);
            mesh(CpuMeshSkinner.skinAlternateMeshes(assets.alternateMesh(),assets.meshBoneMatrices(assets.alternateMesh(),blade)));
            count("weaponQualitySamples",1);
          }
          ConfigurationStore.currentConfiguration=ConfigurationStore.defaultConfiguration;
        });
      }
      check("weaponMeshSequence/"+weapon.weaponId(),()->{
        WeaponMeshSequence sequence=WeaponMeshSequence.forWeapon(weapon);
        ConfigurationStore.currentConfiguration=ConfigurationStore.defaultConfiguration.withRenderQuality(RenderQuality.VERY_HIGH);
        for(Object value:map(sequence,"weaponAnimationAssetsByName").values()) {
          WeaponAnimationAssets prop=(WeaponAnimationAssets)value;count("propAssets",1);
          sampleAssets(prop.assets(),prop.clips().keySet());
          for(var entry:prop.clips().entrySet()) {
            double middle=(entry.getValue().start()+entry.getValue().end())*.5;
            for(String form:new TreeSet<>(weapon.forms())) {
              for(float blend:new float[]{1.0f,.5f}) {
                AnimationSnapshot snapshot=new AnimationSnapshot(entry.getKey(),middle,2L,
                    new ClipTransition(entry.getKey(),middle),blend,1,null,null);
                List<RenderMesh> sampled=sequence.sampleMeshes(weapon,form,snapshot);
                if(!sampled.isEmpty())mesh(sampled);
                count("propSequenceSamples",1);
              }
            }
          }
        }
        ConfigurationStore.currentConfiguration=ConfigurationStore.defaultConfiguration;
      });
      System.out.println("PROBED weapon "+weapon.weaponId());
    }
  }
  private static void medical() {
    for(MedicalItemType type:MedicalItemType.values())check("medical/"+type.itemId(),()->{
      MedicalAnimationAssets assets=MedicalAnimationAssets.forMedicalItem(type);count("medicalTypes",1);
      matrix(assets.displayTransform());
      for(RenderQuality quality:RenderQuality.values()) {
        ConfigurationStore.currentConfiguration=ConfigurationStore.defaultConfiguration.withRenderQuality(quality);
        mesh(assets.staticMeshes());count("medicalQualitySamples",1);
      }
      ConfigurationStore.currentConfiguration=ConfigurationStore.defaultConfiguration;
      WeaponAssets first=(WeaponAssets)field(assets,"firstPersonAssets");
      WeaponAssets third=(WeaponAssets)field(assets,"thirdPersonAssets");
      WeaponAssets display=(WeaponAssets)field(assets,"displayAssets");
      sampleAssets(first,Set.of());sampleAssets(third,Set.of());sampleAssets(display,Set.of());
      for(String clip:assetClips(first)) {
        for(double time:new double[]{0,.25,1.0,5.0}) {
          BonePose pose=assets.sampleBonePose(clip,time,clip.endsWith("loop"));pose(pose);
          mesh(assets.meshesForPose(pose));
          if(first.hasHandClip(clip))hands(assets.sampleHands(clip,time,false));
          mesh(assets.meshesAt(clip,time));count("medicalClipSamples",1);
        }
      }
      for(String clip:List.of("medical_equip","medical_idle","prone_medical_equip","prone_medical_idle"))mesh(assets.meshesAt(clip,.1));
      System.out.println("PROBED medical "+type.itemId());
    });
  }
  private static void players() {
    check("playerMotionLibrary",()->{
      PlayerAnimationLibrary library=new PlayerAnimationLibrary();
      for(String clip:map(library,"scalarSampleTrackByName").keySet()) {
        double duration=library.duration(clip);
        for(double time:new double[]{0,duration*.5,duration+.001}) {
          matrices(library.boneMatrices(library.sample(clip,time,false)));count("playerClipSamples",1);
        }
      }
      count("playerClips",library.clipCount());
    });
  }
  public static void main(String[] args) throws Exception {
    long start=System.nanoTime();
    check("initializeWeaponRegistryAndConfiguration",()->{
      if(WeaponRegistry.weapons().size()!=19)throw new AssertionError("Expected 19 weapons");
      ConfigurationStore.currentConfiguration=ConfigurationStore.defaultConfiguration;
    });
    if(failures==0){weapons();medical();players();}
    Map<String,Object> report=new LinkedHashMap<>();report.put("status",failures==0?"passed":"failed");
    report.put("scope","Real plaintext binary/JSON asset parsing, JOML transforms and CPU mesh skinning; no OpenGL, sample native DLL, Fabric callbacks or game world.");
    report.put("milliseconds",(System.nanoTime()-start)/1_000_000L);report.put("failures",failures);report.put("counters",counts);report.put("cases",cases);
    Path output=Path.of(args.length==0?"analysis/asset-geometry-probe.json":args[0]);Files.createDirectories(output.toAbsolutePath().getParent());
    Files.writeString(output,new GsonBuilder().setPrettyPrinting().create().toJson(report)+"\n");
    System.out.println("ASSET PROBE "+report.get("status")+" cases="+cases.size()+" failures="+failures+" "+counts);
    if(failures!=0)System.exit(1);
  }
}
