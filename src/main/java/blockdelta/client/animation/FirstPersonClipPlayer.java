//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.common.weapon.WeaponRegistry;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;

public final class FirstPersonClipPlayer {
  private final FirstPersonHandPose idleHandPose;
  private String requestedClip;
  private boolean initialized;
  private final FirstPersonHandPose movementReferencePose;
  private static final float SHOULDER_ALIGNMENT_COSINE = 0.8660254f;
  private final boolean useProneClips;
  private final WeaponAssets assets;
  private String activeClip;
  private CameraPose cameraPose;
  private final FirstPersonHandPose proneHandPose;
  private final Matrix4f matrix;
  private double clipStartTime;
  private FirstPersonHandPose transitionFromPose;
  private final boolean mirrorHands;

  public CameraPose sampleCamera(final double n) {
    CameraPose cameraPose =
        (this.assets)
            .sampleCamera(
                this.activeClip,
                Math.max(0.0, n - this.clipStartTime),
                !(this.activeClip).endsWith("_enter") && !(this.activeClip).endsWith("_exit"));
    if (this.cameraPose != null) {
      final float n2 = (float) Math.max(0.0, Math.min(1.0, (n - this.clipStartTime) / 0.2));
      cameraPose = (this.cameraPose).interpolate(cameraPose, n2);
      if (n2 >= 1.0f) {
        this.cameraPose = null;
      }
    }
    return cameraPose;
  }

  public FirstPersonClipPlayer(final WeaponDefinition weaponDefinition, final String s) {
    this(
        weaponDefinition.assetsForForm(s),
        weaponDefinition == WeaponRegistry.W06
            && "sheathed".equals(weaponDefinition.displayForm(s)),
        weaponDefinition == WeaponRegistry.W06 && "drawn".equals(weaponDefinition.displayForm(s)));
  }

  private static FirstPersonHandPose transformHands(
      final Matrix4f matrix4f, final FirstPersonHandPose firstPersonHandPose) {
    return new FirstPersonHandPose(
        (new Matrix4f((Matrix4fc) matrix4f)).mul((Matrix4fc) (firstPersonHandPose).knife()),
        (new Matrix4f((Matrix4fc) matrix4f)).mul((Matrix4fc) (firstPersonHandPose).rightWrist()),
        (new Matrix4f((Matrix4fc) matrix4f)).mul((Matrix4fc) (firstPersonHandPose).leftWrist()),
        (new Matrix4f((Matrix4fc) matrix4f)).mul((Matrix4fc) (firstPersonHandPose).rightForearm()),
        (new Matrix4f((Matrix4fc) matrix4f)).mul((Matrix4fc) (firstPersonHandPose).leftForearm()));
  }

  public FirstPersonClipPlayer(final WeaponAssets weaponAssets) {
    this(weaponAssets, false, false);
  }

  private FirstPersonHandPose sampleIdleMotion(final double n) {
    FirstPersonHandPose transformHands;
    if ((this.activeClip).equals("idle") && (this.assets).hasAlternateMesh()) {
      final double n2 = n * 3.141592653589793 * 2.0 / 3.5;
      final Matrix4f rotateX;
      transformHands =
          transformHands(
              rotateX =
                  ((new Matrix4f()).translation(0.0f, (float) Math.sin(n2) * 0.0025f, 0.0f))
                      .rotateX((float) Math.sin(n2) * 0.004363323f),
              this.idleHandPose);
    } else {
      final boolean b =
          !(this.assets).hasHandClip("movement_reference")
              || (!(this.activeClip).equals("walk")
                  && !(this.activeClip).equals("run")
                  && !(this.assets).hasBoneClip(this.activeClip));
      final FirstPersonHandPose sampleHands =
          (this.assets)
              .sampleHands(
                  this.activeClip,
                  Math.max(0.0, n - this.clipStartTime),
                  !(this.activeClip).endsWith("_enter") && !(this.activeClip).endsWith("_exit"));
      transformHands =
          (b
              ? sampleHands
              : FirstPersonPoseSampler.composeHandPoses(
                  sampleHands, this.movementReferencePose, this.idleHandPose));
      if (this.matrix != null && (this.activeClip).equals("prone_idle")) {
        if (this.mirrorHands) {
          transformHands =
              new FirstPersonHandPose(
                  ((this.proneHandPose).leftWrist()).mul((Matrix4fc) this.matrix),
                  (sampleHands).rightWrist(),
                  (this.proneHandPose).leftWrist(),
                  (sampleHands).rightForearm(),
                  (this.proneHandPose).leftForearm());
        } else {
          transformHands =
              new FirstPersonHandPose(
                  ((sampleHands).rightWrist()).mul((Matrix4fc) this.matrix),
                  (sampleHands).rightWrist(),
                  (sampleHands).leftWrist(),
                  (sampleHands).rightForearm(),
                  (sampleHands).leftForearm());
        }
      }
    }
    if (this.transitionFromPose != null) {
      final float n3 = (float) Math.max(0.0, Math.min(1.0, (n - this.clipStartTime) / 0.2));
      transformHands =
          (this.mirrorHands
              ? copyHands(
                  FirstPersonPoseSampler.blendHandPoses(
                      copyHands(this.transitionFromPose), copyHands(transformHands), n3))
              : FirstPersonPoseSampler.blendHandPoses(this.transitionFromPose, transformHands, n3));
      if (n3 >= 1.0f) {
        this.transitionFromPose = null;
      }
    }
    return transformHands;
  }

  private void play(final String s, final double clipStartTime) {
    this.transitionFromPose = this.sampleIdleMotion(clipStartTime);
    this.cameraPose = this.sampleCamera(clipStartTime);
    this.activeClip = s;
    this.clipStartTime = clipStartTime;
  }

  public FirstPersonHandPose sampleHandsWithMovement(
      final double n,
      final double n2,
      final boolean b,
      final boolean b2,
      final boolean b3,
      final double a,
      final double a2,
      final double a3) {
    if (Double.isFinite(n) && Double.isFinite(n2) && n2 >= 0.0) {
      if (!this.initialized) {
        this.clipStartTime = n;
        this.initialized = true;
      }
      String anObject =
          (n2 > 0.005)
              ? (b ? ((this.assets).hasHandClip("sprint") ? "sprint" : "run") : "walk")
              : "idle";
      if (b2 || b3) {
        String s =
            (n2 <= 0.005)
                ? "idle"
                : ((Math.abs(a2) > Math.abs(a))
                    ? ((a2 > 0.0) ? "r" : "l")
                    : ((a >= 0.0) ? "f" : "b"));
        if (b3 && Math.abs(a3) > Math.max(n2, 0.015)) {
          s = ((a3 > 0.0) ? "up" : "down");
        }
        if (b3 && b && (s).equals("f")) {
          s = "sprint";
        }
        anObject = (b2 ? "prone_" : "swim_") + s;
      }
      if (!(this.assets).hasHandClip(anObject)) {
        anObject = "idle";
      }
      if (!(this.requestedClip).equals(anObject)) {
        final boolean equals = (this.requestedClip).equals("sprint");
        final boolean b4 =
            (anObject).startsWith("prone_") && !(this.requestedClip).startsWith("prone_");
        final boolean b5 =
            (this.requestedClip).startsWith("prone_") && !(anObject).startsWith("prone_") && !b3;
        this.requestedClip = anObject;
        String s2 =
            (anObject).equals("sprint") ? "sprint_enter" : (equals ? "sprint_exit" : anObject);
        if (b4) {
          s2 = (this.useProneClips ? anObject : "prone_enter");
        } else if (b5) {
          s2 = (this.useProneClips ? anObject : "prone_exit");
        }
        this.play((this.assets).hasHandClip(s2) ? s2 : anObject, n);
      } else if (((this.activeClip).endsWith("_enter") || (this.activeClip).endsWith("_exit"))
          && n - this.clipStartTime >= (this.assets).clipDuration(this.activeClip)) {
        this.play(
            this.requestedClip, this.clipStartTime + (this.assets).clipDuration(this.activeClip));
      }
      return this.sampleIdleMotion(n);
    }
    throw new IllegalArgumentException("Invalid locomotion state");
  }

  private static boolean approximatelyEqual(final Matrix4f matrix4f, final Matrix4f matrix4f2) {
    final Quaternionf normalize =
        ((matrix4f).getUnnormalizedRotation(new Quaternionf())).normalize();
    final Quaternionf normalize2 =
        ((matrix4f2).getUnnormalizedRotation(new Quaternionf())).normalize();
    return Math.abs(
            (normalize).x * (normalize2).x
                + (normalize).y * (normalize2).y
                + (normalize).z * (normalize2).z
                + (normalize).w * (normalize2).w)
        < 0.8660254f;
  }

  public FirstPersonHandPose sampleHands(final double n, final double n2, final boolean b) {
    return this.sampleHandsWithMovement(n, n2, b, false, false, n2, 0.0, 0.0);
  }

  private static FirstPersonHandPose copyHands(final FirstPersonHandPose firstPersonHandPose) {
    return new FirstPersonHandPose(
        (firstPersonHandPose).knife(),
        (firstPersonHandPose).leftWrist(),
        (firstPersonHandPose).rightWrist(),
        (firstPersonHandPose).leftForearm(),
        (firstPersonHandPose).rightForearm());
  }

  private static Matrix4f handMatrix(
      final FirstPersonHandPose firstPersonHandPose, final boolean b) {
    return (((b ? (firstPersonHandPose).leftWrist() : (firstPersonHandPose).rightWrist())).invert())
        .mul((Matrix4fc) (firstPersonHandPose).knife());
  }

  private FirstPersonClipPlayer(
      final WeaponAssets assets, final boolean mirrorHands, final boolean useProneClips) {
    this.activeClip = "idle";
    this.requestedClip = "idle";
    this.assets = assets;
    this.mirrorHands = mirrorHands;
    this.useProneClips = useProneClips;
    this.idleHandPose = (assets).sampleHands("idle", 0.0, true);
    this.movementReferencePose =
        ((assets).hasHandClip("movement_reference")
            ? (assets).sampleHands("movement_reference", 0.0, false)
            : this.idleHandPose);
    final Matrix4f handMatrix = handMatrix(this.idleHandPose, mirrorHands);
    this.matrix =
        (((assets).hasHandClip("prone_idle")
                && !(assets).hasBoneClip("prone_idle")
                && (mirrorHands
                    || approximatelyEqual(
                        handMatrix,
                        handMatrix((assets).sampleHands("prone_idle", 0.0, false), false))))
            ? handMatrix
            : null);
    this.proneHandPose =
        (mirrorHands
            ? ((assets).hasHandClip("prone_f")
                ? (assets).sampleHands("prone_f", 0.0, false)
                : this.idleHandPose)
            : null);
  }
}
