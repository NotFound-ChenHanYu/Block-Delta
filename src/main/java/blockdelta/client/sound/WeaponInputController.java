//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.sound;

import blockdelta.client.animation.AnimationSnapshot;
import blockdelta.client.animation.ClientAnimationController;
import blockdelta.client.animation.ClipTiming;
import blockdelta.client.animation.FirstPersonClipPlayer;
import blockdelta.client.animation.WeaponAnimationController;
import blockdelta.common.config.ConfigurationStore;
import blockdelta.common.weapon.PlayerInputState;
import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.common.weapon.WeaponRegistry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public final class WeaponInputController {
  public WeaponDefinition weapon;
  private final List<TimedSequenceSound> sequenceSounds;
  public double attackStartTime;
  public WeaponAnimationController weaponAnimation;
  private final Map<Integer, TimedSequenceSound> sequenceSoundByInteger;
  private String clipPlayerForm;
  private Object itemIdentity;
  public boolean attackAccepted;
  private final Set<Integer> playedSoundEventIndices;
  private double equipStartTime;
  public final /* synthetic */ ClientAnimationController controller;
  private boolean inspectOnEquip;
  private long lastSoundAnimationSerial;
  public String displayForm;
  private FirstPersonClipPlayer clipPlayer;
  public boolean damageRequestSent;
  public int activeAttackIndex;
  public long attackRequestId;

  public void updateWeaponSounds(final WeaponDefinition key, final double equipStartTime) {
    final Object o =
        (key == null)
            ? null
            : ((this.controller).environment)
                .heldItemIdentity((key).identifier(), this == (this.controller).offHandAnimation);
    final boolean b = this.weapon != key || !Objects.equals(this.itemIdentity, o);
    if (key != null && this == (this.controller).mainHandAnimation) {
      if (b) {
        ((this.controller).environment).selectForm((key).identifier());
      }
      final Set set =
          (Set)
              (this.controller)
                  .weaponByWeaponDefinition.computeIfAbsent(key, WeaponDefinition::textureNames);
      if (!(this.controller).weapons.contains(key)
          && ((this.controller).environment).shadersDisabled()) {
        ((this.controller).environment).preloadTextures(key, set);
        (this.controller).weapons.add(key);
      }
    }
    if (b) {
      this.stopSounds();
      if (this.weaponAnimation != null) {
        (this.weaponAnimation).beginFinishTransition(equipStartTime);
      }
      this.weapon = key;
      this.itemIdentity = o;
      this.displayForm =
          ((key == null)
              ? "default"
              : (key)
                  .displayForm(
                      ((this.controller).environment)
                          .selectedForm(
                              (key).identifier(), this == (this.controller).offHandAnimation)));
      this.weaponAnimation =
          ((key == null)
              ? null
              : new WeaponAnimationController((key).animationForForm(this.displayForm)));
      this.clipPlayer = ((key == null) ? null : new FirstPersonClipPlayer(key, this.displayForm));
      this.clipPlayerForm = this.displayForm;
      this.lastSoundAnimationSerial = -1L;
      this.attackRequestId = -1L;
      this.activeAttackIndex = 0;
      this.attackAccepted = false;
      this.damageRequestSent = false;
      this.equipStartTime = equipStartTime;
      this.inspectOnEquip =
          (this.weaponAnimation != null
              && this.weapon != WeaponRegistry.W06
              && ((ConfigurationStore.effectiveConfiguration(
                          ((this.controller).environment).isPrivateSingleplayer()))
                      .equipSelection(this.weapon))
                  .chooseSpecial((ThreadLocalRandom.current()).nextDouble()));
      if (this.weaponAnimation != null) {
        (this.weaponAnimation).requestEquip(equipStartTime, this.inspectOnEquip);
        if (this == (this.controller).mainHandAnimation
            || ((this.controller).mainHandAnimation).weapon == null) {
          ((this.controller).environment)
              .synchronizeAnimation(
                  (this.weapon).identifier(),
                  this.displayForm,
                  this == (this.controller).offHandAnimation,
                  ((this.weaponAnimation).sample(equipStartTime)).clip(),
                  equipStartTime);
        }
      }
      return;
    }
    if (key == null) {
      return;
    }
    this.updateSequenceSounds(equipStartTime);
    final String displayForm =
        (key)
            .displayForm(
                ((this.controller).environment)
                    .selectedForm((key).identifier(), this == (this.controller).offHandAnimation));
    if (!(this.displayForm).equals(displayForm)) {
      final AnimationSnapshot sample = (this.weaponAnimation).sample(equipStartTime);
      final String clip;
      final String s = clip = (sample).clip();
      if ((s).startsWith("inspect")) {
        return;
      }
      if ((s).startsWith("attack")) {
        if (this.damageRequestSent
            && (sample).blendIn() >= 1.0f
            && ((key).clipAlias(this.displayForm, s)).equals((key).clipAlias(displayForm, s))) {
          this.displayForm = displayForm;
          (this.weaponAnimation).setAnimationSettings((key).animationForForm(this.displayForm));
        }
      } else {
        this.playClipSound(displayForm, equipStartTime, (s).startsWith("equip"));
      }
    }
  }

  private void stopSounds() {
    this.sequenceSoundByInteger
        .values()
        .forEach(timedSequenceSound ->
            ((this.controller).environment).stopSound((timedSequenceSound).instance()));
    this.sequenceSounds.forEach(timedSequenceSound2 ->
        ((this.controller).environment).stopSound((timedSequenceSound2).instance()));
    this.sequenceSounds.clear();
    this.sequenceSoundByInteger.clear();
    this.playedSoundEventIndices.clear();
  }

  public void updateSequenceSounds(final double n) {
    if (this.activeAttackIndex == 0) {
      return;
    }
    final ClipTiming clipTiming =
        ((this.weaponAnimation).animationSettings()).clips().get("attack" + this.activeAttackIndex);
    final double n2 =
        ((clipTiming).damageDelay() >= 0.0)
            ? (clipTiming).damageDelay()
            : (clipTiming).recoveryStart();
    if (this.attackAccepted && !this.damageRequestSent && n + 1.0E-9 >= this.attackStartTime + n2) {
      this.damageRequestSent = true;
      ((this.controller).environment)
          .onAttackDamageTime(
              (this.weapon).identifier(),
              this == (this.controller).offHandAnimation,
              this.activeAttackIndex,
              this.attackRequestId);
    }
    if (this.damageRequestSent && n + 1.0E-9 >= this.attackStartTime + (clipTiming).duration()) {
      this.activeAttackIndex = 0;
    }
  }

  public void handleInput(final PlayerInputState playerInputState) {
    if (this.weaponAnimation != null) {
      final String anObject =
          (this.activeAttackIndex == 0)
              ? this.displayForm
              : (this.weapon).completionForm(this.displayForm, ("attack" + this.activeAttackIndex));
      if (!(this.clipPlayerForm).equals(anObject)) {
        this.clipPlayer = new FirstPersonClipPlayer(this.weapon, anObject);
        this.clipPlayerForm = anObject;
      }
      (this.weaponAnimation)
          .setIdleHandPose(
              (this.clipPlayer)
                  .sampleHandsWithMovement(
                      (playerInputState).time(),
                      (playerInputState).horizontalSpeed(),
                      (playerInputState).sprinting(),
                      (playerInputState).prone(),
                      (playerInputState).swimming(),
                      (playerInputState).forward(),
                      (playerInputState).strafe(),
                      (playerInputState).vertical()));
      (this.weaponAnimation)
          .setIdleCameraPose((this.clipPlayer).sampleCamera((playerInputState).time()));
    }
  }

  private void playClipSound(final String s, final double n, final boolean b) {
    this.stopSounds();
    if (this.weaponAnimation != null) {
      (this.weaponAnimation).beginFinishTransition(n);
    }
    this.displayForm = s;
    this.weaponAnimation =
        new WeaponAnimationController((this.weapon).animationForForm(this.displayForm));
    if (!(this.clipPlayerForm).equals(this.displayForm)) {
      this.clipPlayer = new FirstPersonClipPlayer(this.weapon, this.displayForm);
    }
    this.clipPlayerForm = this.displayForm;
    this.lastSoundAnimationSerial = -1L;
    this.attackRequestId = -1L;
    this.activeAttackIndex = 0;
    this.attackAccepted = false;
    this.damageRequestSent = false;
    if (b) {
      (this.weaponAnimation).requestEquip(this.equipStartTime, this.inspectOnEquip);
    } else {
      (this.weaponAnimation).finishCurrentClip(n);
    }
  }

  public void expireSounds(final double n) {
    if (this.weapon == null) {
      return;
    }
    final AnimationSnapshot sample = (this.weaponAnimation).sample(n);
    if (this.lastSoundAnimationSerial != (sample).serial()) {
      final Iterator<TimedSequenceSound> iterator = this.sequenceSoundByInteger.values().iterator();
      while (iterator.hasNext()) {
        final TimedSequenceSound timedSequenceSound = iterator.next();
        if (!(timedSequenceSound).stopOnSequenceExit() && n < (timedSequenceSound).until()) {
          this.sequenceSounds.add(timedSequenceSound);
        } else {
          ((this.controller).environment).stopSound((timedSequenceSound).instance());
        }
      }
      this.sequenceSoundByInteger.clear();
      this.playedSoundEventIndices.clear();
      this.lastSoundAnimationSerial = (sample).serial();
    }
    this.sequenceSounds.removeIf(timedSequenceSound3 -> {
      if (n < timedSequenceSound3.until()) {
        return false;
      } else {
        ((this.controller).environment).stopSound((timedSequenceSound3).instance());
        return true;
      }
    });
    while (this.sequenceSounds.size() > 32) {
      ((this.controller).environment).stopSound((this.sequenceSounds.remove(0)).instance());
    }
    final List<SoundEventWindow> sounds =
        (((this.weaponAnimation).animationSettings()).clips().get((sample).clip())).sounds();
    for (int i = 0; i < sounds.size(); ++i) {
      final SoundEventWindow soundEventWindow = sounds.get(i);
      if ((sample).time() >= (soundEventWindow).start()
          && (((soundEventWindow).start() == (soundEventWindow).end()
                  || (sample).time() < (soundEventWindow).end())
              && this.playedSoundEventIndices.add(Integer.valueOf(i)))) {
        final Object resolveEquippedItem =
            ((this.controller).environment)
                .playSound((this.weapon).soundEvent((soundEventWindow).event()), false, false);
        if (resolveEquippedItem != null) {
          this.sequenceSoundByInteger.put(
              Integer.valueOf(i),
              new TimedSequenceSound(
                  resolveEquippedItem,
                  n
                      + (((soundEventWindow).end() > (soundEventWindow).start())
                          ? ((soundEventWindow).end() - (soundEventWindow).start())
                          : (((soundEventWindow).duration() > 0.0)
                              ? (soundEventWindow).duration()
                              : 30.0)),
                  (soundEventWindow).stopOnSequenceExit()));
        }
      }
      if ((soundEventWindow).end() > (soundEventWindow).start()
          && (sample).time() >= (soundEventWindow).end()) {
        final TimedSequenceSound timedSequenceSound2 =
            this.sequenceSoundByInteger.remove(Integer.valueOf(i));
        if (timedSequenceSound2 != null) {
          ((this.controller).environment).stopSound((timedSequenceSound2).instance());
        }
      }
    }
  }

  public WeaponInputController(final ClientAnimationController controller) {
    this.controller = controller;
    this.displayForm = "default";
    this.clipPlayerForm = "default";
    this.lastSoundAnimationSerial = -1L;
    this.attackRequestId = -1L;
    this.playedSoundEventIndices = new HashSet<Integer>();
    this.sequenceSoundByInteger = new HashMap<Integer, TimedSequenceSound>();
    this.sequenceSounds = new ArrayList<TimedSequenceSound>();
  }
}
