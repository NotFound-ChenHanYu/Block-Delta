//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.world;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public record BlockSnapshot(BlockPos pos, BlockState state) {
  public BlockState state() {
    return this.state;
  }

  public BlockPos pos() {
    return this.pos;
  }
}
