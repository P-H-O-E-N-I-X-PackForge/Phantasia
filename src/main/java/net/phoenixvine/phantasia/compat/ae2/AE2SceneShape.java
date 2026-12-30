package net.phoenixvine.phantasia.compat.ae2;

import net.phoenixvine.phantasia.common.multiblock.IPhantasiaMultiblockShape;
import net.phoenixvine.wiki.scene.SceneBlockInfo;

import java.util.function.Supplier;

public class AE2SceneShape implements IPhantasiaMultiblockShape {

    private final Supplier<SceneBlockInfo[][][]> factory;
    private volatile SceneBlockInfo[][][] cached;

    public AE2SceneShape(Supplier<SceneBlockInfo[][][]> factory) {
        this.factory = factory;
    }

    @Override
    public SceneBlockInfo[][][] getBlocks() {
        if (cached == null) {
            cached = factory.get();
        }
        return cached;
    }
}
