//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;

public record PlayerSkinContext(
    PlayerModel model,
    Identifier skin,
    HumanoidArm mainArm,
    boolean slim,
    boolean invisible,
    boolean rightSleeve,
    boolean leftSleeve,
    boolean offhandEmpty) {}
