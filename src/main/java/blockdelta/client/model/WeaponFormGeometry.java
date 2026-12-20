//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

import blockdelta.client.animation.FirstPersonPoseSampler;
import blockdelta.client.animation.PlayerAnimationLibraryHolder;
import blockdelta.client.render.BladeSweep;
import blockdelta.client.render.WeaponDisplayState;
import blockdelta.client.render.WeaponRenderIdentity;
import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.resources.ProtectedResources;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class WeaponFormGeometry {
  private static final float INVENTORY_DEPTH_MARGIN = 0.01f;
  private static final float SQRT_HALF = 0.70710677f;
  private static final Map<WeaponRenderIdentity, Matrix4f> matrixByWeaponRenderIdentity;
  private static final Map<WeaponDefinition, BladeSweep> bladeSweepByWeaponDefinition;
  private static final Map<WeaponRenderIdentity, List<RenderMesh>> meshByWeaponRenderIdentity;
  private static final float DISPLAY_MODEL_SCALE = 2.1f;

  private static BladeSweep sweepForWeapon(final WeaponDefinition key) {
    return WeaponFormGeometry.bladeSweepByWeaponDefinition.computeIfAbsent(
        key, WeaponFormGeometry::loadBladeSweep);
  }

  public static Matrix4f identityTransform() {
    return (((new Matrix4f()).translation(0.5f, 0.5f, 0.5f)).rotateZ(3.1415927f)).scale(2.1f);
  }

  private WeaponFormGeometry() {}

  private static Vector3f interpolateVector(
      final Vector3f vector3f,
      final Vector3f vector3f2,
      final Vector3f vector3f3,
      final Vector3f vector3f4) {
    final float dot = (vector3f).dot((Vector3fc) vector3f2);
    final float dot2 = (vector3f).dot((Vector3fc) vector3f3);
    return (vector3f)
        .set(
            (dot - dot2) * WeaponFormGeometry.SQRT_HALF,
            (dot + dot2) * WeaponFormGeometry.SQRT_HALF,
            (vector3f).dot((Vector3fc) vector3f4));
  }

  private static List<RenderMesh> meshesForIdentity(
      final WeaponRenderIdentity weaponRenderIdentity) {
    final BladeSweep sweepForWeapon = sweepForWeapon((weaponRenderIdentity).weapon());
    final Vector3f normalize = (new Vector3f((Vector3fc) (sweepForWeapon).direction())).normalize();
    final Vector3f sub =
        (new Vector3f((Vector3fc) (sweepForWeapon).front()))
            .sub(
                (Vector3fc)
                    (new Vector3f((Vector3fc) normalize))
                        .mul(((sweepForWeapon).front()).dot((Vector3fc) normalize)));
    if ((sub).lengthSquared() < 1.0E-6f) {
      throw new IllegalArgumentException("展示正面与长轴不能平行");
    }
    (sub).normalize();
    final Vector3f normalize2 =
        ((new Vector3f((Vector3fc) normalize)).cross((Vector3fc) sub)).normalize();
    final List<RenderMesh> list =
        FirstPersonPoseSampler.meshesForClip(
                (weaponRenderIdentity).weapon(), (weaponRenderIdentity).form())
            .stream()
            .filter(renderMesh2 -> !sweepForWeapon.excluded().contains((renderMesh2).material()))
            .toList();
    if (list.isEmpty()) {
      throw new IllegalArgumentException("武器展示没有可用几何");
    }
    final Vector3f vector3f = new Vector3f(Float.POSITIVE_INFINITY);
    final Vector3f vector3f2 = new Vector3f(Float.NEGATIVE_INFINITY);
    final Vector3f vector3f3 = new Vector3f();
    final Iterator<RenderMesh> iterator = list.iterator();
    while (iterator.hasNext()) {
      final float[] normals = (iterator.next()).positions();
      for (int i = 0; i < normals.length; i += 3) {
        interpolateVector(
            (vector3f3).set(normals[i], normals[i + 1], normals[i + 2]),
            normalize2,
            normalize,
            sub);
        (vector3f).min((Vector3fc) vector3f3);
        (vector3f2).max((Vector3fc) vector3f3);
      }
    }
    final float max = Math.max((vector3f2).x - (vector3f).x, (vector3f2).y - (vector3f).y);
    if (Float.isFinite(max) && max >= 1.0E-6f) {
      final float n = 0.88f / max / 2.1f;
      final Vector3f mul =
          ((new Vector3f((Vector3fc) vector3f)).add((Vector3fc) vector3f2)).mul(0.5f);
      final float n2 = ((vector3f2).z - (vector3f).z) * 0.5f * n + 0.01f;
      final ArrayList<RenderMesh> list2 = new ArrayList<RenderMesh>();
      final Iterator<RenderMesh> iterator2 = list.iterator();
      while (iterator2.hasNext()) {
        final RenderMesh renderMesh = iterator2.next();
        final float[] normals2 = (renderMesh).positions();
        final float[] positions = (renderMesh).normals();
        for (int j = 0; j < normals2.length; j += 3) {
          interpolateVector(
              (vector3f3).set(normals2[j], normals2[j + 1], normals2[j + 2]),
              normalize2,
              normalize,
              sub);
          ((vector3f3).sub((Vector3fc) mul)).mul(n);
          final Vector3f vector3f4 = vector3f3;
          (vector3f4).z += n2;
          normals2[j] = -(vector3f3).x;
          normals2[j + 1] = -(vector3f3).y;
          normals2[j + 2] = (vector3f3).z;
          (interpolateVector(
                  (vector3f3).set(positions[j], positions[j + 1], positions[j + 2]),
                  normalize2,
                  normalize,
                  sub))
              .normalize();
          positions[j] = -(vector3f3).x;
          positions[j + 1] = -(vector3f3).y;
          positions[j + 2] = (vector3f3).z;
        }
        list2.add(
            RenderMesh.create(
                (renderMesh).material(),
                normals2,
                positions,
                (renderMesh).textureCoordinates(),
                (renderMesh).indices()));
      }
      return List.copyOf(list2);
    }
    throw new IllegalArgumentException("武器展示尺寸无效");
  }

  public static List<RenderMesh> meshesForForm(final WeaponDefinition weapon, final String s) {
    return WeaponFormGeometry.meshByWeaponRenderIdentity.computeIfAbsent(
        new WeaponRenderIdentity(weapon, (displayState(weapon, s, true)).form()),
        WeaponFormGeometry::meshesForIdentity);
  }

  private static Vector3f parseVector(final JsonArray jsonArray) {
    if (jsonArray == null || (jsonArray).size() != 3) {
      throw new IllegalArgumentException("展示轴需要三个分量");
    }
    final Vector3f vector3f =
        new Vector3f(
            ((jsonArray).get(0)).getAsFloat(),
            ((jsonArray).get(1)).getAsFloat(),
            ((jsonArray).get(2)).getAsFloat());
    if ((vector3f).isFinite() && (vector3f).lengthSquared() >= 1.0E-6f) {
      return vector3f;
    }
    throw new IllegalArgumentException("展示轴无效");
  }

  public static WeaponDisplayState displayState(
      final WeaponDefinition weaponDefinition, final String s, final boolean presentation) {
    String displayForm = (weaponDefinition).displayForm(s);
    if (presentation) {
      final String form = (sweepForWeapon(weaponDefinition)).form();
      if (!(form).isEmpty()) {
        displayForm = form;
      }
    }
    return new WeaponDisplayState(displayForm, presentation);
  }

  private static BladeSweep loadBladeSweep(final WeaponDefinition weaponDefinition) {
    try (final InputStream open =
        ProtectedResources.open(
            (Class) WeaponFormGeometry.class, weaponDefinition.resourcePath() + "display.json")) {
      if (open == null) {
        final BladeSweep bladeSweep =
            new BladeSweep(
                "", new Vector3f(0.0f, -1.0f, 0.0f), new Vector3f(1.0f, 0.0f, 0.0f), Set.of());
        if (open != null) {
          open.close();
        }
        return bladeSweep;
      }
      final JsonObject asJsonObject =
          JsonParser.parseReader((Reader) new InputStreamReader(open, StandardCharsets.UTF_8))
              .getAsJsonObject();
      final String form = asJsonObject.has("form") ? asJsonObject.get("form").getAsString() : "";
      if (!form.isEmpty() && !weaponDefinition.forms().contains(form)) {
        throw new IOException("未知展示形态：" + form);
      }
      final HashSet coll = new HashSet();
      if (asJsonObject.has("excludeMaterials")) {
        final Iterator iterator = asJsonObject.getAsJsonArray("excludeMaterials").iterator();
        while (iterator.hasNext()) {
          final String asString = ((JsonElement) iterator.next()).getAsString();
          weaponDefinition.materials().material(asString);
          coll.add(asString);
        }
      }
      return new BladeSweep(
          form,
          parseVector(asJsonObject.getAsJsonArray("direction")),
          parseVector(asJsonObject.getAsJsonArray("front")),
          Set.copyOf(coll));
    } catch (final IOException cause) {
      throw new IllegalStateException(
          "武器展示读取失败：" + weaponDefinition.itemIdentifier(), (Throwable) cause);
    }
  }

  public static Matrix4f formTransform(final WeaponDefinition weapon, final String s) {
    return new Matrix4f(
        (Matrix4fc)
            WeaponFormGeometry.matrixByWeaponRenderIdentity.computeIfAbsent(
                new WeaponRenderIdentity(weapon, (weapon).displayForm(s)),
                weaponRenderIdentity -> {
                  final Matrix4f matrix4f =
                      new Matrix4f()
                          .translation(0.0f, -0.0625f, 0.0625f)
                          .rotateY(-1.5707964f)
                          .scale(1.68f);
                  return (((((new Matrix4f()).translation(0.5f, 0.5f, 0.5f))
                                  .mul((Matrix4fc) (matrix4f).invert()))
                              .rotateY(3.1415927f))
                          .rotateX(1.5707964f))
                      .mul(
                          (Matrix4fc)
                              (PlayerAnimationLibraryHolder.animationLibrary)
                                  .handMountTransform(
                                      ((weaponRenderIdentity).weapon()).itemIdentifier(),
                                      (weaponRenderIdentity).form()));
                }));
  }

  static {
    bladeSweepByWeaponDefinition = new ConcurrentHashMap<WeaponDefinition, BladeSweep>();
    meshByWeaponRenderIdentity = new ConcurrentHashMap<WeaponRenderIdentity, List<RenderMesh>>();
    matrixByWeaponRenderIdentity = new ConcurrentHashMap<WeaponRenderIdentity, Matrix4f>();
  }
}
