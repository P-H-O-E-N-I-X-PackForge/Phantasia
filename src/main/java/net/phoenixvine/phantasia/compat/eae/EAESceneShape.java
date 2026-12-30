package net.phoenixvine.phantasia.compat.eae;

import net.phoenixvine.phantasia.common.multiblock.IPhantasiaMultiblockShape;
import net.phoenixvine.wiki.scene.SceneBlockInfo;

import java.util.function.Supplier;

public class EAESceneShape implements IPhantasiaMultiblockShape {

    private final Supplier<SceneBlockInfo[][][]> supplier;
    private volatile SceneBlockInfo[][][] cached;

    public EAESceneShape(Supplier<SceneBlockInfo[][][]> supplier) {
        this.supplier = supplier;
    }

    @Override
    public SceneBlockInfo[][][] getBlocks() {
        if (cached == null) cached = supplier.get();
        return cached;
    }
}
