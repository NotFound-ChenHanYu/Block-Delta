//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import blockdelta.client.model.ModelJsonKeys;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class ReflectivePlayerPoseAdapter {
  private final Set<Object> unsupportedModels;
  private final Map<Object, ReflectiveSkeletonPoseSolver> reflectiveSkeletonPoseSolverByName;
  private final ModelJsonKeys modelJsonKeys;
  private boolean compatibilityDisabled;
  public static final Matrix4f matrix;

  public PoseFrame applyPose(
      final Object o, final PlayerPose playerPose, final Quaternionf quaternionf, final boolean b) {
    if (this.compatibilityDisabled || o == null || (this.unsupportedModels).contains(o)) {
      return null;
    }
    try {
      ReflectiveSkeletonPoseSolver reflectiveSkeletonPoseSolver =
          (this.reflectiveSkeletonPoseSolverByName).get(o);
      if (reflectiveSkeletonPoseSolver == null) {
        reflectiveSkeletonPoseSolver = new ReflectiveSkeletonPoseSolver(o, this.modelJsonKeys);
        (this.reflectiveSkeletonPoseSolverByName).put(o, reflectiveSkeletonPoseSolver);
      }
      return (reflectiveSkeletonPoseSolver).solvePose(o, playerPose, quaternionf, b);
    } catch (final IllegalArgumentException | ClassCastException ex) {
      (this.reflectiveSkeletonPoseSolverByName).remove(o);
      if ((this.unsupportedModels).add(o)) {
        (System.getLogger("Block Delta"))
            .log(
                System.Logger.Level.DEBUG,
                "Keeping original player-model animation for an unsupported skeleton",
                (Throwable) ex);
      }
      return null;
    } catch (final ReflectiveOperationException | LinkageError reflectiveOperationException) {
      this.logFailure(reflectiveOperationException);
      return null;
    }
  }

  static {
    matrix = ((new Matrix4f()).translation(0.0f, 1.501f, 0.0f)).scale(-1.0f, -1.0f, 1.0f);
  }

  public Object modelForEntity(final Object obj) {
    try {
      return (((Class<?>) obj.getClass())
              .getMethod((this.modelJsonKeys).entity(), (Class<?>[]) new Class[0]))
          .invoke(obj, new Object[0]);
    } catch (final ReflectiveOperationException | LinkageError reflectiveOperationException) {
      this.logFailure(reflectiveOperationException);
      return null;
    }
  }

  public ReflectivePlayerPoseAdapter(final ModelJsonKeys modelJsonKeys) {
    this.reflectiveSkeletonPoseSolverByName =
        new WeakHashMap<Object, ReflectiveSkeletonPoseSolver>();
    this.unsupportedModels =
        Collections.newSetFromMap((Map<Object, Boolean>) (Map) new WeakHashMap<Object, Boolean>());
    this.modelJsonKeys = modelJsonKeys;
  }

  public PoseFrame applyReflectivePose(
      final Object obj,
      final PlayerPose playerPose,
      final Quaternionf quaternionf,
      final boolean b) {
    if (this.compatibilityDisabled) {
      return null;
    }
    try {
      return this.applyPose(
          (((Class<?>) obj.getClass())
                  .getMethod((this.modelJsonKeys).model(), (Class<?>[]) new Class[0]))
              .invoke(obj, new Object[0]),
          playerPose,
          quaternionf,
          b);
    } catch (final ReflectiveOperationException | LinkageError reflectiveOperationException) {
      this.logFailure(reflectiveOperationException);
      return null;
    }
  }

  public PoseFrame applyDefaultPose(
      final Object o, final PlayerPose playerPose, final Quaternionf quaternionf) {
    return this.applyPose(o, playerPose, quaternionf, false);
  }

  public PoseFrame applyWeaponPose(
      final Object o, final PlayerPose playerPose, final Quaternionf quaternionf) {
    return this.applyReflectivePose(o, playerPose, quaternionf, false);
  }

  private void logFailure(final Throwable t) {
    if (this.compatibilityDisabled) {
      return;
    }
    this.compatibilityDisabled = true;
    (System.getLogger("Block Delta"))
        .log(
            System.Logger.Level.WARNING,
            "Optional player-model animation adapter is unavailable for this model version",
            t);
  }
}
