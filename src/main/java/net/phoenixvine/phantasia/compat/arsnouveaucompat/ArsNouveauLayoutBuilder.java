package net.phoenixvine.phantasia.compat.arsnouveaucompat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.phoenixvine.wiki.scene.SceneBlockInfo;

import com.hollingsworth.arsnouveau.common.block.RitualBrazierBlock;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class ArsNouveauLayoutBuilder {

    private static final int[][] PEDESTAL_OFFSETS_4 = {
            { -2, 0, 0 }, { 2, 0, 0 },
            { 0, 0, -2 }, { 0, 0, 2 }
    };
    private static final int[][] PEDESTAL_OFFSETS_8 = {
            { -2, 0, 0 }, { 2, 0, 0 },
            { 0, 0, -2 }, { 0, 0, 2 },
            { -2, 0, -2 }, { -2, 0, 2 },
            { 2, 0, -2 }, { 2, 0, 2 }
    };

    private static final int CX = 2, CY = 1, CZ = 2;

    private static final int APP_Y = 2;
    private static final int W = 5, H = 3, D = 5;

    static SceneBlockInfo[][][] enchantingApparatusBase(int pedestalCount) {
        SceneBlockInfo[][][] grid = emptyGrid();
        grid[CX][CY][CZ] = SceneBlockInfo.fromBlock(BlockRegistry.ARCANE_CORE_BLOCK.get());
        grid[CX][APP_Y][CZ] = SceneBlockInfo.fromBlock(BlockRegistry.ENCHANTING_APP_BLOCK.get());

        int[][] offsets = pedestalCount <= 4 ? PEDESTAL_OFFSETS_4 : PEDESTAL_OFFSETS_8;
        int count = Math.min(pedestalCount, offsets.length);
        for (int i = 0; i < count; i++) {
            int px = CX + offsets[i][0];
            int py = CY + offsets[i][1];
            int pz = CZ + offsets[i][2];
            grid[px][py][pz] = SceneBlockInfo.fromBlock(BlockRegistry.ARCANE_PEDESTAL.get());
        }
        return grid;
    }

    static LayoutResult enchantingApparatusRecipe(
                                                  List<ItemStack> pedestalItems, ItemStack reagent) {
        int count = pedestalItems.size();
        SceneBlockInfo[][][] grid = enchantingApparatusBase(count);

        Map<BlockPos, ItemStack> placements = new LinkedHashMap<>();

        placements.put(new BlockPos(CX, APP_Y, CZ), reagent.copy());

        int[][] offsets = count <= 4 ? PEDESTAL_OFFSETS_4 : PEDESTAL_OFFSETS_8;
        for (int i = 0; i < Math.min(count, offsets.length); i++) {
            BlockPos pos = new BlockPos(CX + offsets[i][0], CY, CZ + offsets[i][2]);
            placements.put(pos, pedestalItems.get(i).copy());
        }

        return new LayoutResult(grid, placements);
    }

    static SceneBlockInfo[][][] imbuementChamberBase() {
        SceneBlockInfo[][][] grid = emptyGrid();
        grid[CX][CY][CZ] = SceneBlockInfo.fromBlock(BlockRegistry.IMBUEMENT_BLOCK.get());
        for (int[] off : PEDESTAL_OFFSETS_4) {
            grid[CX + off[0]][CY][CZ + off[2]] = SceneBlockInfo.fromBlock(BlockRegistry.SOURCE_JAR.get());
        }
        return grid;
    }

    static LayoutResult imbuementRecipe(ItemStack input) {
        SceneBlockInfo[][][] grid = imbuementChamberBase();
        Map<BlockPos, ItemStack> placements = new LinkedHashMap<>();
        placements.put(new BlockPos(CX, CY, CZ), input.copy());
        return new LayoutResult(grid, placements);
    }

    static SceneBlockInfo[][][] spellTurretBase(net.minecraft.world.level.block.Block turretBlock) {
        SceneBlockInfo[][][] grid = emptyGrid();
        grid[CX][CY][CZ] = SceneBlockInfo.fromBlock(turretBlock);
        for (int[] off : PEDESTAL_OFFSETS_4) {
            grid[CX + off[0]][CY][CZ + off[2]] = SceneBlockInfo.fromBlock(BlockRegistry.SOURCE_JAR.get());
        }

        grid[CX][CY][CZ + 2] = SceneBlockInfo.fromBlock(Blocks.CHEST);
        return grid;
    }

    static SceneBlockInfo[][][] wixieCauldronBase() {
        SceneBlockInfo[][][] grid = emptyGrid();
        grid[CX][CY][CZ] = SceneBlockInfo.fromBlock(BlockRegistry.WIXIE_CAULDRON.get());

        grid[CX - 1][CY][CZ] = SceneBlockInfo.fromBlock(BlockRegistry.ARCANE_PEDESTAL.get());
        grid[CX + 1][CY][CZ] = SceneBlockInfo.fromBlock(BlockRegistry.ARCANE_PEDESTAL.get());
        grid[CX][CY][CZ - 1] = SceneBlockInfo.fromBlock(BlockRegistry.ARCANE_PEDESTAL.get());
        grid[CX][CY][CZ + 1] = SceneBlockInfo.fromBlock(BlockRegistry.ARCANE_PEDESTAL.get());

        for (int[] off : PEDESTAL_OFFSETS_4) {
            grid[CX + off[0]][CY][CZ + off[2]] = SceneBlockInfo.fromBlock(BlockRegistry.SOURCE_JAR.get());
        }

        grid[CX - 2][CY][CZ - 2] = SceneBlockInfo.fromBlock(BlockRegistry.POTION_JAR.get());
        return grid;
    }

    static SceneBlockInfo[][][] drygmyBase() {
        SceneBlockInfo[][][] grid = new SceneBlockInfo[W][H][D];

        for (int x = 0; x < W; x++)
            for (int z = 0; z < D; z++)
                grid[x][0][z] = SceneBlockInfo.fromBlock(Blocks.GRASS_BLOCK);

        grid[CX][0][CZ] = SceneBlockInfo.fromBlock(Blocks.MOSSY_COBBLESTONE);

        grid[CX][CY][CZ] = SceneBlockInfo.fromBlock(BlockRegistry.DRYGMY_BLOCK.get());

        for (int[] off : PEDESTAL_OFFSETS_4) {
            grid[CX + off[0]][CY][CZ + off[2]] = SceneBlockInfo.fromBlock(BlockRegistry.MOB_JAR.get());
        }
        return grid;
    }

    static SceneBlockInfo[][][] whirlisprigBase() {
        SceneBlockInfo[][][] grid = new SceneBlockInfo[W][H][D];

        for (int x = 0; x < W; x++)
            for (int z = 0; z < D; z++)
                grid[x][0][z] = SceneBlockInfo.fromBlock(Blocks.GRASS_BLOCK);

        grid[CX][CY][CZ] = SceneBlockInfo.fromBlock(BlockRegistry.WHIRLISPRIG_FLOWER.get());

        grid[CX - 2][CY][CZ] = SceneBlockInfo.fromBlock(Blocks.OAK_LOG);
        grid[CX + 2][CY][CZ] = SceneBlockInfo.fromBlock(Blocks.DANDELION);
        grid[CX][CY][CZ - 2] = SceneBlockInfo.fromBlock(Blocks.POPPY);

        grid[CX][CY][CZ + 1] = SceneBlockInfo.fromBlock(Blocks.CHEST);

        grid[CX + 2][CY][CZ + 2] = SceneBlockInfo.fromBlock(BlockRegistry.SOURCE_JAR.get());
        return grid;
    }

    static SceneBlockInfo[][][] starbuncleBase() {
        SceneBlockInfo[][][] grid = new SceneBlockInfo[W][H][D];
        for (int x = 0; x < W; x++)
            for (int z = 0; z < D; z++)
                grid[x][0][z] = SceneBlockInfo.fromBlock(Blocks.GRASS_BLOCK);

        grid[CX][CY][CZ] = SceneBlockInfo.fromBlock(BlockRegistry.ARCHWOOD_CHEST.get());
        grid[CX - 2][CY][CZ] = SceneBlockInfo.fromBlock(BlockRegistry.ARCHWOOD_CHEST.get());
        grid[CX + 2][CY][CZ] = SceneBlockInfo.fromBlock(BlockRegistry.ARCHWOOD_CHEST.get());
        grid[CX][CY][CZ - 2] = SceneBlockInfo.fromBlock(BlockRegistry.ARCHWOOD_CHEST.get());

        grid[CX][CY][CZ + 2] = SceneBlockInfo.fromBlock(BlockRegistry.SOURCEBERRY_BUSH.get());
        return grid;
    }

    static SceneBlockInfo[][][] bookwyrmBase() {
        SceneBlockInfo[][][] grid = emptyGrid();
        grid[CX][CY][CZ] = SceneBlockInfo.fromBlock(BlockRegistry.CRAFTING_LECTERN.get());
        grid[CX - 2][CY][CZ] = SceneBlockInfo.fromBlock(BlockRegistry.ARCHWOOD_CHEST.get());
        grid[CX + 2][CY][CZ] = SceneBlockInfo.fromBlock(BlockRegistry.ARCHWOOD_CHEST.get());
        grid[CX][CY][CZ - 2] = SceneBlockInfo.fromBlock(BlockRegistry.ARCHWOOD_CHEST.get());
        return grid;
    }

    static SceneBlockInfo[][][] ritualBrazierBase() {
        SceneBlockInfo[][][] grid = emptyGrid();

        grid[CX][CY][CZ] = SceneBlockInfo.fromBlockState(
                BlockRegistry.RITUAL_BLOCK.get().defaultBlockState().setValue(RitualBrazierBlock.LIT, true));

        for (int[] off : PEDESTAL_OFFSETS_4) {
            grid[CX + off[0]][CY][CZ + off[2]] = SceneBlockInfo.fromBlock(BlockRegistry.BRAZIER_RELAY.get());
        }

        grid[CX - 2][CY][CZ - 2] = SceneBlockInfo.fromBlock(BlockRegistry.SOURCE_JAR.get());
        grid[CX - 2][CY][CZ + 2] = SceneBlockInfo.fromBlock(BlockRegistry.SOURCE_JAR.get());
        grid[CX + 2][CY][CZ - 2] = SceneBlockInfo.fromBlock(BlockRegistry.SOURCE_JAR.get());
        grid[CX + 2][CY][CZ + 2] = SceneBlockInfo.fromBlock(BlockRegistry.SOURCE_JAR.get());
        return grid;
    }

    static SceneBlockInfo[][][] sourcelinkBase(net.minecraft.world.level.block.Block sourcelinkBlock) {
        SceneBlockInfo[][][] grid = emptyGrid();
        grid[CX][CY][CZ] = SceneBlockInfo.fromBlock(sourcelinkBlock);
        for (int[] off : PEDESTAL_OFFSETS_4) {
            grid[CX + off[0]][CY][CZ + off[2]] = SceneBlockInfo.fromBlock(BlockRegistry.SOURCE_JAR.get());
        }
        return grid;
    }

    private static SceneBlockInfo[][][] emptyGrid() {
        SceneBlockInfo[][][] grid = new SceneBlockInfo[W][H][D];

        for (int x = 0; x < W; x++)
            for (int z = 0; z < D; z++)
                grid[x][0][z] = SceneBlockInfo.fromBlock(Blocks.STONE_BRICKS);
        return grid;
    }

    record LayoutResult(SceneBlockInfo[][][] layout, Map<BlockPos, ItemStack> itemPlacements) {}

    private ArsNouveauLayoutBuilder() {}
}
