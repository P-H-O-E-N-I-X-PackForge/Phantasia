package net.phoenixvine.phantasia.compat.gtceu;

import com.gregtechceu.gtceu.api.multiblock.pattern.StructurePattern;
import com.gregtechceu.gtceu.api.multiblock.util.PatternOrientation;
import com.gregtechceu.gtceu.api.multiblock.util.StructureHelper;
import com.gregtechceu.gtceu.common.mui.multipreview.MultiblockSchemaInfo;
import com.gregtechceu.gtceu.api.block.ActiveBlock;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.WorkableTieredMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.phoenixvine.wiki.client.scene.SceneTrackedDummyWorld;
import net.phoenixvine.phantasia.common.data.pattern.PhantasiaLoadedPattern;
import net.phoenixvine.phantasia.common.data.script.PhantasiaScriptData;
import net.phoenixvine.phantasia.common.data.variant.PhantasiaVariantGroup;
import net.phoenixvine.phantasia.common.multiblock.IPhantasiaMultiblockDefinition;
import net.phoenixvine.phantasia.common.multiblock.IPhantasiaMultiblockShape;
import net.phoenixvine.wiki.scene.SceneBlockInfo;

import com.mojang.blaze3d.systems.RenderSystem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public class GTCEuMultiblockDefinition implements IPhantasiaMultiblockDefinition {

    private static final Logger LOGGER = LoggerFactory.getLogger(GTCEuMultiblockDefinition.class);

    private final MultiblockMachineDefinition definition;
    private List<IPhantasiaMultiblockShape> cachedShapes;

    public GTCEuMultiblockDefinition(MultiblockMachineDefinition definition) {
        this.definition = definition;
    }

    @Override
    public ResourceLocation getId() {
        return definition.getId();
    }

    @Override
    public List<IPhantasiaMultiblockShape> getMatchingShapes() {
        if (cachedShapes == null) {
            SceneBlockInfo[][][] blocks = null;
            try {
                blocks = previewBlocks(definition);
            } catch (Exception e) {
                LOGGER.warn("[Phantasia] Could not build the preview shape of {}: {}", definition.getId(),
                        e.toString());
            }
            final SceneBlockInfo[][][] shape = blocks;
            cachedShapes = shape == null ? List.of() : List.of((IPhantasiaMultiblockShape) () -> shape);
            if (shape != null) {
                int solid = 0;
                for (var a : shape) for (var b : a) for (var c : b) {
                    if (c != null && c.getBlockState() != null && !c.getBlockState().isAir()) solid++;
                }
                LOGGER.info("[Phantasia] Preview of {}: {}x{}x{} with {} blocks", definition.getId(), shape.length,
                        shape.length > 0 ? shape[0].length : 0,
                        shape.length > 0 && shape[0].length > 0 ? shape[0][0].length : 0, solid);
            }
        }
        return cachedShapes;
    }

    @Override
    public List<IPhantasiaMultiblockShape> getAllShapes() {
        return getMatchingShapes();
    }

    @Override
    public String getDisplayName() {
        try {
            return definition.getBlock().getName().getString();
        } catch (Exception e) {
            return definition.getId().getPath();
        }
    }

    @Override
    public ItemStack getIcon() {
        try {
            return new ItemStack(definition.getBlock());
        } catch (Exception e) {
            return ItemStack.EMPTY;
        }
    }

    @Override
    public void onShapeLoaded(SceneTrackedDummyWorld level, BlockPos origin,
                              Map<BlockPos, SceneBlockInfo> blockMap, Map<BlockPos, BlockPos> localToWorld) {
        MultiblockControllerMachine controller = null;
        for (BlockPos wp : localToWorld.values()) {
            try {
                if (level.getBlockEntity(wp) instanceof MultiblockControllerMachine ctrl) {
                    controller = ctrl;
                    break;
                }
            } catch (Exception ignored) {}
        }
        if (controller == null) return;

        final MultiblockControllerMachine ctrl = controller;
        RenderSystem.recordRenderCall(() -> {
            try {
                formStructure(ctrl);
                LOGGER.debug("[Phantasia] Structure check run for {}", definition.getId());
            } catch (Exception e) {
                LOGGER.error("[Phantasia] Forming the structure failed for {}: {}", definition.getId(),
                        e.getMessage(), e);
            }
        });
    }

    private static void formStructure(MultiblockControllerMachine ctrl) {
        for (String name : ctrl.getStructureNames()) {
            var state = ctrl.checkStructurePattern(name);
            if (state != null && state.getState().isValid()) {
                ctrl.formStructure(name);
            } else {
                StringBuilder why = new StringBuilder();
                if (state != null) {
                    for (var err : state.getErrors()) {
                        why.append(" | ").append(err.getClass().getSimpleName()).append(" at ")
                                .append(err.pos());
                        if (err instanceof com.gregtechceu.gtceu.api.multiblock.error.SinglePredicateError single) {
                            why.append(" [").append(single.type).append(", found ").append(single.actualCount)
                                    .append(", wants ").append(single.predMinCount).append("..")
                                    .append(single.predMaxCount).append(", layer ").append(single.predMinLayerCount)
                                    .append("..").append(single.predMaxLayerCount).append(", ")
                                    .append(single.debugName).append("]");
                        }
                    }
                }
                if (state != null && ctrl.getLevel() != null) {
                    Map<String, Integer> census = new java.util.TreeMap<>();
                    Map<String, List<BlockPos>> where = new java.util.TreeMap<>();
                    BlockPos cp = ctrl.getBlockPos();
                    for (BlockPos q : BlockPos.betweenClosed(cp.offset(-12, -12, -12), cp.offset(12, 12, 12))) {
                        BlockState bs = ctrl.getLevel().getBlockState(q);
                        if (bs.isAir()) continue;
                        String id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(bs.getBlock())
                                .toString();
                        census.merge(id, 1, Integer::sum);
                        if (bs.getBlock() instanceof com.gregtechceu.gtceu.api.block.MetaMachineBlock) {
                            where.computeIfAbsent(id, k -> new ArrayList<>()).add(q.immutable());
                        }
                    }
                    LOGGER.warn("[Phantasia] {} scene census around controller {} (facing {}): {} | machines at {}",
                            ctrl.getDefinition().getId(), cp, ctrl.getFrontFacing(), census, where);
                }
                LOGGER.warn(
                        "[Phantasia] {} did not pass its structure check ({}) in the scene: it will render unformed{}",
                        ctrl.getDefinition().getId(), state == null ? "no pattern" : state.getState(), why);
            }
        }
    }

    @Override
    public void setMachineWorking(SceneTrackedDummyWorld level, boolean working) {
        if (level == null) return;
        try {
            for (var be : level.blockEntities.values()) {
                if (!(be instanceof WorkableMultiblockMachine workable)) continue;
                RecipeLogic logic = workable.getRecipeLogic();
                if (logic != null) logic.setStatus(working ? RecipeLogic.Status.WORKING : RecipeLogic.Status.IDLE);
                return;
            }
        } catch (Exception ignored) {}
    }

    @Override
    public void applyWorkingState(SceneTrackedDummyWorld level, Set<BlockPos> positions,
                                  Map<BlockPos, SceneBlockInfo> blockMap, boolean working) {
        if (level == null) return;

        try {
            for (var entry : level.blockEntities.entrySet()) {
                if (!positions.contains(entry.getKey())) continue;
                RecipeLogic logic = null;
                if (entry.getValue() instanceof WorkableMultiblockMachine wm) {
                    logic = wm.getRecipeLogic();
                } else if (entry.getValue() instanceof WorkableTieredMachine wt) {
                    logic = wt.getRecipeLogic(); }
                if (entry.getValue() instanceof com.gregtechceu.gtceu.api.machine.MetaMachine machine) {
                    var property = com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.RECIPE_LOGIC_STATUS;
                    var render = machine.getRenderState();
                    if (render.hasProperty(property)) {
                        machine.setRenderState(render.setValue(property,
                                working ? RecipeLogic.Status.WORKING : RecipeLogic.Status.IDLE));
                    }
                }
            }
        } catch (Throwable ignored) {}

        for (var e : blockMap.entrySet()) {
            BlockPos worldPos = e.getKey();
            if (!positions.contains(worldPos)) continue;
            BlockState original = e.getValue().getBlockState();
            if (original == null || original.isAir()) continue;
            try {
                BlockState current = level.getBlockState(worldPos);
                if (current == null || current.isAir()) continue;
                BlockState next = null;
                if (current.getBlock() instanceof ActiveBlock ab) {
                    next = ab.changeActive(current, working);
                } else if (original.getBlock() instanceof ActiveBlock ab) {
                    next = ab.changeActive(current, working);
                }
                if (next != null && next != current)
                    level.renderedBlocks.put(worldPos, SceneBlockInfo.fromBlockState(next));
            } catch (Throwable ignored) {}
        }
    }

    @Override
    public List<PhantasiaVariantGroup> detectProviderVariants(PhantasiaScriptData data, PhantasiaLoadedPattern pattern,
                                                              String machinePrefix, Set<String> explicitIds) {
        List<PhantasiaVariantGroup> result = new ArrayList<>(substructureToggles(machinePrefix, pattern));
        result.addAll(detectPredicateVariants(machinePrefix, pattern, explicitIds));
        return result;
    }

    @Override
    public Map<String, Set<BlockPos>> getSubstructures() {
        Preview preview = buildPreview(definition);
        return preview == null ? Map.of() : preview.substructures();
    }

    private List<PhantasiaVariantGroup> substructureToggles(String machinePrefix, PhantasiaLoadedPattern pattern) {
        Map<String, Set<BlockPos>> subs = getSubstructures();
        if (subs.size() < 2) return List.of();
        List<PhantasiaVariantGroup> out = new ArrayList<>();
        for (var entry : subs.entrySet()) {
            Set<BlockPos> world = new java.util.HashSet<>();
            for (BlockPos local : entry.getValue()) {
                BlockPos w = pattern.localToWorld.get(local);
                if (w != null) world.add(w);
            }
            if (world.isEmpty()) continue;
            out.add(PhantasiaVariantGroup.createToggle(machinePrefix + "::sub_" + entry.getKey(),
                    prettySubstructure(entry.getKey()) + " (" + world.size() + " blocks)", world));
        }
        return out.size() < 2 ? List.of() : out;
    }

    private static String prettySubstructure(String name) {
        if (name == null || name.isEmpty()) return "Structure";
        String spaced = name.replace('_', ' ');
        return Character.toUpperCase(spaced.charAt(0)) + spaced.substring(1);
    }

    private List<PhantasiaVariantGroup> detectPredicateVariants(String machinePrefix, PhantasiaLoadedPattern pattern,
                                                                Set<String> excludeIds) {
        Preview preview = buildPreview(definition);
        if (preview == null) return List.of();

        Map<String, List<BlockPos>> sigToLocal = new LinkedHashMap<>();
        Map<String, List<SceneBlockInfo[]>> sigToCandidates = new LinkedHashMap<>();

        for (Map.Entry<BlockPos, BlockInfo> entry : preview.raw().entrySet()) {
            BlockInfo placed = entry.getValue();
            if (placed == null || placed.isAir()) continue;
            BlockPos at = entry.getKey();

            List<List<BlockInfo>> candidates;
            try {
                var predicate = preview.helper().getPredicateFromPos(preview.pattern(), at, preview.orientation());
                if (predicate == null) continue;
                candidates = predicate.getCandidates();
            } catch (Exception e) {
                continue;
            }
            if (candidates == null || candidates.size() < 2) continue;

            List<SceneBlockInfo[]> componentCandidates = new ArrayList<>();
            boolean valid = true;
            for (List<BlockInfo> component : candidates) {
                if (component == null || component.isEmpty()) {
                    valid = false;
                    break;
                }
                SceneBlockInfo[] cands = new SceneBlockInfo[component.size()];
                for (int ci = 0; ci < cands.length; ci++) {
                    BlockInfo bi = component.get(ci);
                    cands[ci] = bi != null ? SceneBlockInfo.fromBlockState(bi.getBlockState()) :
                            SceneBlockInfo.EMPTY;
                }
                componentCandidates.add(cands);
            }
            if (!valid) continue;

            List<String> sigParts = new ArrayList<>();
            for (SceneBlockInfo[] cands : componentCandidates) {
                List<String> ids = new ArrayList<>();
                for (SceneBlockInfo bi : cands) {
                    if (bi == null || bi.getBlockState() == null) continue;
                    var rl = net.minecraft.core.registries.BuiltInRegistries.BLOCK
                            .getKey(bi.getBlockState().getBlock());
                    if (rl != null) ids.add(rl.toString());
                }
                Collections.sort(ids);
                sigParts.add(String.join(",", ids));
            }
            Collections.sort(sigParts);
            String sig = String.join("|", sigParts);

            BlockPos local = at.subtract(preview.min());
            sigToLocal.computeIfAbsent(sig, k -> new ArrayList<>()).add(local);
            sigToCandidates.putIfAbsent(sig, componentCandidates);
        }

        List<PhantasiaVariantGroup> result = new ArrayList<>();

        for (Map.Entry<String, List<BlockPos>> entry : sigToLocal.entrySet()) {
            String sig = entry.getKey();

            String groupId = machinePrefix + "::predicate_" + Integer.toUnsignedString(sig.hashCode(), 16);
            if (excludeIds.contains(groupId)) continue;

            List<SceneBlockInfo[]> componentCandidates = sigToCandidates.get(sig);
            List<BlockState> options = new ArrayList<>();
            List<String> labels = new ArrayList<>();

            for (SceneBlockInfo[] cands : componentCandidates) {
                BlockState rep = null;
                for (SceneBlockInfo bi : cands) {
                    if (bi != null && bi.getBlockState() != null && !bi.getBlockState().isAir()) {
                        rep = bi.getBlockState();
                        break;
                    }
                }
                if (rep == null) continue;
                options.add(rep);
                labels.add(PhantasiaVariantGroup.blockDisplayName(rep));
            }
            if (options.size() < 2) continue;

            boolean allParts = options.stream().allMatch(
                    s -> s.getBlock() instanceof com.gregtechceu.gtceu.api.block.MetaMachineBlock);
            if (allParts) continue;

            Map<BlockPos, Integer> posMap = new HashMap<>();
            int defaultIdx = 0;
            boolean foundDefault = false;

            for (BlockPos local : entry.getValue()) {
                BlockPos world = pattern.localToWorld.get(local);
                if (world == null) continue;
                SceneBlockInfo info = pattern.blockMap.get(world);
                if (info == null || info.getBlockState() == null) {
                    posMap.put(world, 0);
                    continue;
                }
                Block loaded = info.getBlockState().getBlock();

                int idx = 0;
                outer:
                for (int ci = 0; ci < componentCandidates.size(); ci++) {
                    for (SceneBlockInfo bi : componentCandidates.get(ci)) {
                        if (bi != null && bi.getBlockState() != null && bi.getBlockState().getBlock() == loaded) {
                            idx = ci;
                            break outer;
                        }
                    }
                }
                posMap.put(world, idx);
                if (!foundDefault) {
                    defaultIdx = idx;
                    foundDefault = true;
                }
            }
            if (posMap.isEmpty()) continue;

            result.add(PhantasiaVariantGroup.create(
                    groupId,
                    labels.get(0) + " / " + labels.get(1) + (options.size() > 2 ? " …" : ""),
                    PhantasiaVariantGroup.Category.OPTIONAL,
                    true, options, labels, posMap, defaultIdx));
        }

        return result;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof GTCEuMultiblockDefinition other && definition.equals(other.definition));
    }

    @Override
    public int hashCode() {
        return definition.hashCode();
    }

    @Override
    public String toString() {
        return "GTCEuMultiblockDefinition[" + definition.getId() + "]";
    }

    private record Preview(SceneBlockInfo[][][] blocks, Map<BlockPos, BlockInfo> raw, BlockPos min,
                           StructureHelper helper, StructurePattern pattern, PatternOrientation orientation,
                           Map<String, Set<BlockPos>> substructures) {}

    public static SceneBlockInfo[][][] previewBlocks(MultiblockMachineDefinition definition) {
        Preview preview = buildPreview(definition);
        return preview == null ? null : preview.blocks();
    }

    private static Preview buildPreview(MultiblockMachineDefinition definition) {
        Map<String, Supplier<StructurePattern>> patterns = definition.getStructurePatterns();
        PatternOrientation orientation = PatternOrientation.of(definition, false);
        String primaryName = patterns.containsKey("default") ? "default" : patterns.keySet().iterator().next();

        StructureHelper primaryHelper = null;
        StructurePattern primaryPattern = null;
        Map<BlockPos, BlockInfo> allBlocks = new HashMap<>();
        Map<String, Set<BlockPos>> placedBy = new LinkedHashMap<>();
        for (Map.Entry<String, Supplier<StructurePattern>> named : patterns.entrySet()) {
            StructurePattern pattern = named.getValue().get();
            if (pattern == null) continue;
            MultiblockSchemaInfo schema = new MultiblockSchemaInfo(definition);
            StructureHelper helper = pattern.createStructureHelperFromSchemaInfo(schema);
            Map<BlockPos, BlockInfo> own = new HashMap<>();
            // GTM applies the hatch count limits while it places blocks
            helper.populate(schema, own, pattern, null, orientation);
            if (named.getKey().equals(primaryName)) {
                primaryHelper = helper;
                primaryPattern = pattern;
            }
            Set<BlockPos> ownPositions = new java.util.HashSet<>();
            for (var e : own.entrySet())
                if (e.getValue() != null && !e.getValue().isAir()) ownPositions.add(e.getKey());
            placedBy.put(named.getKey(), ownPositions);
            allBlocks.putAll(own);
            if (own.isEmpty()) {
                LOGGER.warn("[Phantasia] {}: a {} pattern placed no blocks ({})", definition.getId(),
                        pattern.getClass().getSimpleName(), orientation);
            }
        }
        if (allBlocks.isEmpty() || primaryHelper == null) {
            LOGGER.warn("[Phantasia] {}: no pattern placed any block, the preview is empty", definition.getId());
            return null;
        }

        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (BlockPos p : allBlocks.keySet()) {
            minX = Math.min(minX, p.getX());
            minY = Math.min(minY, p.getY());
            minZ = Math.min(minZ, p.getZ());
            maxX = Math.max(maxX, p.getX());
            maxY = Math.max(maxY, p.getY());
            maxZ = Math.max(maxZ, p.getZ());
        }

        BlockPos min = new BlockPos(minX, minY, minZ);
        SceneBlockInfo[][][] out = new SceneBlockInfo[maxX - minX + 1][maxY - minY + 1][maxZ - minZ + 1];
        for (var column : out) for (var row : column) java.util.Arrays.fill(row, SceneBlockInfo.EMPTY);
        for (var entry : allBlocks.entrySet()) {
            BlockInfo info = entry.getValue();
            if (info == null || info.isAir()) continue;
            BlockPos p = entry.getKey();
            out[p.getX() - minX][p.getY() - minY][p.getZ() - minZ] = SceneBlockInfo
                    .fromBlockState(info.getBlockState());
        }
        Map<String, Set<BlockPos>> localBySub = new LinkedHashMap<>();
        for (var e : placedBy.entrySet()) {
            Set<BlockPos> local = new java.util.HashSet<>();
            for (BlockPos p : e.getValue()) local.add(p.subtract(min));
            localBySub.put(e.getKey(), local);
        }
        return new Preview(out, allBlocks, min, primaryHelper, primaryPattern, orientation, localBySub);
    }
}
