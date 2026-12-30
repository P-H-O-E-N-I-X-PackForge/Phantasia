package net.phoenixvine.phantasia.client.screens;

import net.phoenixvine.wiki.client.scene.SceneTrackedDummyWorld;
import net.phoenixvine.wiki.client.scene.SceneWorldRenderer;
import net.phoenixvine.phantasia.common.data.pattern.PhantasiaScenePattern;
import net.phoenixvine.phantasia.common.data.scene.PhantasiaSceneData;
import net.phoenixvine.phantasia.common.multiblock.PhantasiaMultiblockRegistry;

import javax.annotation.Nullable;

public final class PhantasiaSceneActiveState {

    private PhantasiaSceneActiveState() {}

    public static void apply(SceneTrackedDummyWorld level,
                             PhantasiaScenePattern pattern,
                             @Nullable PhantasiaSceneData.StepData step,
                             boolean globalWorking,
                             @Nullable SceneWorldRenderer renderer) {
        if (level == null || pattern == null) return;

        for (PhantasiaScenePattern.PlacementEntry pe : pattern.placements) {
            PhantasiaSceneData.MachineOverride ov = step != null ? step.getOverride(pe.index) : null;
            boolean effective = ov != null ? ov.resolveWorking(globalWorking) : globalWorking;
            PhantasiaMultiblockRegistry.resolve(pe.machineId)
                    .ifPresent(def -> def.applyWorkingState(
                            level, pe.worldPositions, pattern.mergedBlockMap, effective));
        }

        if (renderer != null) renderer.requestBake();
    }
}
