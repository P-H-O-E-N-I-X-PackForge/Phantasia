package net.phoenixvine.phantasia.compat.aae;

import net.phoenixvine.phantasia.common.multiblock.IPhantasiaMultiblockShape;
import net.phoenixvine.wiki.scene.SceneBlockInfo;

import java.util.function.Supplier;

public class AAESceneShape implements IPhantasiaMultiblockShape {

    private final Supplier<SceneBlockInfo[][][]> supplier;
    private volatile SceneBlockInfo[][][] cached;

    public AAESceneShape(Supplier<SceneBlockInfo[][][]> supplier) {
        this.supplier = supplier;
    }

    @Override
    public SceneBlockInfo[][][] getBlocks() {
        if (cached == null) cached = supplier.get();
        return cached;
    }
}
