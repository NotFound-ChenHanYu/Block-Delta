//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.world;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;

public record ServerCollisionView(ServerLevel level) implements BlockGetter {
  public BlockState getBlockState(final BlockPos blockPos) {
    if (!(this.level).isInWorldBounds(blockPos)) {
      return (Blocks.VOID_AIR).defaultBlockState();
    }
    final LevelChunk loadedChunk = this.loadedChunkAt(blockPos);
    return (loadedChunk == null)
        ? (Blocks.BEDROCK).defaultBlockState()
        : (loadedChunk).getBlockState(blockPos);
  }

  public int getHeight() {
    return (this.level).getHeight();
  }

  public int getMinBuildHeight() {
    return ((this.level).dimensionType()).minY();
  }

  public int getMinY() {
    return ((this.level).dimensionType()).minY();
  }

  public LevelChunk loadedChunkAt(final BlockPos blockPos) {
    return ((this.level).getChunkSource())
        .getChunkNow(
            SectionPos.blockToSectionCoord((blockPos).getX()),
            SectionPos.blockToSectionCoord((blockPos).getZ()));
  }

  public BlockEntity getBlockEntity(final BlockPos blockPos) {
    final LevelChunk loadedChunk = this.loadedChunkAt(blockPos);
    return (loadedChunk == null)
        ? null
        : ((BlockEntity) ((Map) (loadedChunk).getBlockEntities()).get(blockPos));
  }

  public ServerLevel level() {
    return this.level;
  }

  public FluidState getFluidState(final BlockPos blockPos) {
    return (this.getBlockState(blockPos)).getFluidState();
  }
}
