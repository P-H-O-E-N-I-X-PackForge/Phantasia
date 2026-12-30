package net.phoenixvine.phantasia.compat.ie;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.phoenixvine.phantasia.common.multiblock.IPhantasiaMultiblockShape;
import net.phoenixvine.wiki.scene.SceneBlockInfo;

import java.util.Arrays;
import java.util.List;

public class IEMultiblockShape implements IPhantasiaMultiblockShape {

    private final List<StructureTemplate.StructureBlockInfo> structureBlocks;
    private SceneBlockInfo[][][] cached;

    public IEMultiblockShape(List<StructureTemplate.StructureBlockInfo> structureBlocks) {
        this.structureBlocks = structureBlocks;
    }

    @Override
    public SceneBlockInfo[][][] getBlocks() {
        if (cached != null) return cached;

        int maxX = 0, maxY = 0, maxZ = 0;
        for (StructureTemplate.StructureBlockInfo info : structureBlocks) {
            BlockPos p = info.pos();
            maxX = Math.max(maxX, p.getX());
            maxY = Math.max(maxY, p.getY());
            maxZ = Math.max(maxZ, p.getZ());
        }
        int sx = maxX + 1, sy = maxY + 1, sz = maxZ + 1;

        SceneBlockInfo[][][] grid = new SceneBlockInfo[sx][sy][sz];
        for (SceneBlockInfo[][] plane : grid)
            for (SceneBlockInfo[] row : plane)
                Arrays.fill(row, SceneBlockInfo.EMPTY);

        for (StructureTemplate.StructureBlockInfo info : structureBlocks) {
            if (info.state() == null) continue;
            BlockPos p = info.pos();
            if (p.getX() < sx && p.getY() < sy && p.getZ() < sz)
                grid[p.getX()][p.getY()][p.getZ()] = SceneBlockInfo.fromBlockState(info.state());
        }

        cached = grid;
        return grid;
    }
}
