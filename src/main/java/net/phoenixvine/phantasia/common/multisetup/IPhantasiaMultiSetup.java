package net.phoenixvine.phantasia.common.multisetup;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.phoenixvine.wiki.scene.SceneBlockInfo;

import java.util.List;

public interface IPhantasiaMultiSetup {

    ResourceLocation getId();

    String getDisplayName();

    ItemStack getIcon();

    SceneBlockInfo[][][] getBaseLayout();

    List<IPhantasiaSetupRecipe> getRecipes();
}
