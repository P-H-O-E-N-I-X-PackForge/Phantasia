package net.phoenixvine.phantasia.compat.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.phoenixvine.phantasia.common.multiblock.IPhantasiaMultiblockShape;
import net.phoenixvine.wiki.scene.SceneBlockInfo;

import java.util.Arrays;
import java.util.Map;

public class PhantasiaCustomShape implements IPhantasiaMultiblockShape {

    private final PhantasiaCustomLayout layout;
    private SceneBlockInfo[][][] cached;

    public PhantasiaCustomShape(PhantasiaCustomLayout layout) {
        this.layout = layout;
    }

    public void invalidate() {
        cached = null;
    }

    @Override
    public SceneBlockInfo[][][] getBlocks() {
        if (cached != null) return cached;

        int sx = layout.maxX() + 1;
        int sy = layout.maxY() + 1;
        int sz = layout.maxZ() + 1;
        if (sx == 0 || sy == 0 || sz == 0) {
            cached = new SceneBlockInfo[1][1][1];
            cached[0][0][0] = SceneBlockInfo.EMPTY;
            return cached;
        }

        SceneBlockInfo[][][] grid = new SceneBlockInfo[sx][sy][sz];
        for (SceneBlockInfo[][] plane : grid)
            for (SceneBlockInfo[] row : plane)
                Arrays.fill(row, SceneBlockInfo.EMPTY);

        for (Map.Entry<BlockPos, String> e : layout.blocks.entrySet()) {
            BlockPos p = e.getKey();
            BlockState state = PhantasiaCustomLayout.parseBlockState(e.getValue());
            if (!state.isAir() && p.getX() < sx && p.getY() < sy && p.getZ() < sz)
                grid[p.getX()][p.getY()][p.getZ()] = SceneBlockInfo.fromBlockState(state);
        }

        cached = grid;
        return cached;
    }
}
