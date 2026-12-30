package net.phoenixvine.phantasia.common.multisetup;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.phoenixvine.wiki.scene.SceneBlockInfo;

import java.util.List;
import java.util.Map;

public interface IPhantasiaSetupRecipe {

    ResourceLocation getId();

    ItemStack getOutput();

    List<ItemStack> getInputItems();

    Map<BlockPos, ItemStack> getItemPlacements();

    SceneBlockInfo[][][] getLayout();

    int getSourceCost();
}
