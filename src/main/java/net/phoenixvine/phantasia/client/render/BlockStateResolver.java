package net.phoenixvine.phantasia.client.render;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Swaps the state drawn at a position without changing the scene's own data. Called while baking. */
@FunctionalInterface
public interface BlockStateResolver {

    BlockStateResolver IDENTITY = (pos, base) -> base;

    BlockState resolve(BlockPos pos, BlockState base);
}
