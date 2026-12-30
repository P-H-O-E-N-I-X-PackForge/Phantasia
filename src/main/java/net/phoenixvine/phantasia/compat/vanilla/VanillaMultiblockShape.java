package net.phoenixvine.phantasia.compat.vanilla;

import net.phoenixvine.phantasia.common.multiblock.IPhantasiaMultiblockShape;
import net.phoenixvine.wiki.scene.SceneBlockInfo;

public final class VanillaMultiblockShape implements IPhantasiaMultiblockShape {

    private final SceneBlockInfo[][][] blocks;

    VanillaMultiblockShape(SceneBlockInfo[][][] blocks) {
        this.blocks = blocks;
    }

    @Override
    public SceneBlockInfo[][][] getBlocks() {
        return blocks;
    }
}
