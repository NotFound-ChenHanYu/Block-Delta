//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.world;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.joml.Vector3d;

public final class GlassBreaking {
  private static final int BLOCK_BREAK_EVENT = 2001;

  private static boolean intersectsBlockShape(
      final BlockGetter blockGetter,
      final CollisionContext collisionContext,
      final Vec3 vec3,
      final MeleeAttackVolume meleeAttackVolume,
      final Function<Vec3, BlockHitResult> function,
      final BlockPos blockPos,
      final BlockState blockState) {
    final Iterator iterator =
        ((List) ((blockState).getCollisionShape(blockGetter, blockPos, collisionContext)).toAabbs())
            .iterator();
    while ((iterator).hasNext()) {
      final AABB move = ((AABB) (iterator).next()).move(blockPos);
      final Iterator<Vector3d> iterator2 =
          ((meleeAttackVolume)
                  .intersectionPoints(
                      new BoundingBox(
                          (move).minX,
                          (move).minY,
                          (move).minZ,
                          (move).maxX,
                          (move).maxY,
                          (move).maxZ)))
              .iterator();
      while ((iterator2).hasNext()) {
        final Vector3d vector3d = (iterator2).next();
        final Vec3 vec5;
        final Vec3 vec4 = vec5 = new Vec3((vector3d).x, (vector3d).y, (vector3d).z);
        final BlockHitResult blockHitResult =
            (function).apply((vec4).add(((vec4).subtract(vec3)).scale(1.0E-5)));
        if ((blockHitResult).getType() == HitResult.Type.BLOCK
            && ((blockHitResult).getBlockPos()).equals((Object) blockPos)) {
          final Vec3 location = (blockHitResult).getLocation();
          if ((meleeAttackVolume).contains((location).x, (location).y, (location).z)) {
            return true;
          }
          continue;
        }
      }
    }
    return false;
  }

  public static List<BlockSnapshot> blocksInVolume(
      final BlockGetter blockGetter,
      final CollisionContext collisionContext,
      final Vec3 vec3,
      final MeleeAttackVolume meleeAttackVolume,
      final Predicate<BlockPos> predicate,
      final Predicate<BlockState> predicate2,
      final Function<Vec3, BlockHitResult> function) {
    final BoundingBox bounds = (meleeAttackVolume).bounds();
    final BlockPos containing =
        BlockPos.containing(
            Math.nextDown((bounds).minX()),
            Math.nextDown((bounds).minY()),
            Math.nextDown((bounds).minZ()));
    final BlockPos containing2 =
        BlockPos.containing((bounds).maxX(), (bounds).maxY(), (bounds).maxZ());
    final ArrayList list = new ArrayList();
    final Iterator iterator =
        ((Iterable) BlockPos.betweenClosed(containing, containing2)).iterator();
    while ((iterator).hasNext()) {
      final BlockPos blockPos = (BlockPos) (iterator).next();
      if (!(predicate).test(blockPos)) {
        continue;
      }
      final BlockState blockState = (blockGetter).getBlockState(blockPos);
      if (!(predicate2).test(blockState)
          || !intersectsBlockShape(
              blockGetter,
              collisionContext,
              vec3,
              meleeAttackVolume,
              function,
              blockPos,
              blockState)) {
        continue;
      }
      (list).add(new BlockSnapshot((blockPos).immutable(), blockState));
    }
    return list;
  }

  private static boolean canBreakGlass(
      final ServerPlayer serverPlayer,
      final ServerLevel serverLevel,
      final BooleanSupplier booleanSupplier) {
    return (serverPlayer).level() == serverLevel
        && (serverPlayer).isAlive()
        && !(serverPlayer).isRemoved()
        && !(serverPlayer).isSpectator()
        && !(serverPlayer).isUsingItem()
        && (booleanSupplier).getAsBoolean();
  }

  private GlassBreaking() {}

  public static void breakGlassInVolume(
      final ServerPlayer player,
      final ServerLevel level,
      final Vec3 eyePosition,
      final MeleeAttackVolume attackVolume,
      final TagKey<Block> breakableTag,
      final BooleanSupplier mayBreak) {
    if (!canBreakGlass(player, level, mayBreak)) return;
    ServerCollisionView collisionView = new ServerCollisionView(level);
    Predicate<BlockPos> isLoadedPosition =
        position ->
            level.isInWorldBounds(position)
                && level.getWorldBorder().isWithinBounds(position)
                && collisionView.loadedChunkAt(position) != null;
    CollisionContext collisionContext = CollisionContext.of(player);
    Function<Vec3, BlockHitResult> raycast =
        target ->
            collisionView.clip(
                new ClipContext(
                    eyePosition,
                    target,
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE,
                    player));
    List<BlockSnapshot> candidates =
        blocksInVolume(
            collisionView,
            collisionContext,
            eyePosition,
            attackVolume,
            isLoadedPosition,
            state -> state.is(breakableTag),
            raycast);
    for (BlockSnapshot snapshot : candidates) {
      if (!canBreakGlass(player, level, mayBreak)) break;
      BlockPos position = snapshot.pos();
      if (!isLoadedPosition.test(position) || !level.mayInteract(player, position)) continue;
      BlockState current = collisionView.getBlockState(position);
      if (current.getBlock() != snapshot.state().getBlock()
          || !current.is(breakableTag)
          || current.getDestroySpeed(collisionView, position) < 0.0f
          || !intersectsBlockShape(
              collisionView,
              collisionContext,
              eyePosition,
              attackVolume,
              raycast,
              position,
              current)
          || !player.gameMode.destroyBlock(position)
          || collisionView.getBlockState(position).getBlock() == current.getBlock()
          || player.level() != level) continue;
      player.connection.send(
          new ClientboundLevelEventPacket(
              BLOCK_BREAK_EVENT, position, Block.getId(current), false));
    }
  }
}
