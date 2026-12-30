package net.phoenixvine.phantasia.client.screens.editors;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.phoenixvine.wiki.client.scene.camera.SceneCamera;
import net.phoenixvine.wiki.client.scene.SceneTrackedDummyWorld;
import net.phoenixvine.wiki.client.scene.SceneWorldRenderer;

import java.util.List;

import javax.annotation.Nullable;

public interface PhantasiaHidePosContext {

    String getHidePosLabel();

    Screen returnScreen();

    SceneWorldRenderer getRenderer();

    SceneCamera getParentCamera();

    SceneTrackedDummyWorld getEditorLevel();

    @Nullable
    BlockPos localToWorld(int[] localXYZ);

    @Nullable
    int[] worldToLocal(BlockPos world);

    List<int[]> getHidePositions();

    void checkpoint();

    void markDirty();

    void rebuildVisibility();

    default void showAllForPickingMode() {
        rebuildVisibility();
    }

    default void previewVisibility() {
        rebuildVisibility();
    }
}
