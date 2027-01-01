package net.phoenixvine.phantasia.api;

import net.minecraft.core.BlockPos;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.phoenixvine.phantasia.common.data.scene.PhantasiaSceneData;
import net.phoenixvine.phantasia.common.multiblock.IPhantasiaMultiblockDefinition;
import net.phoenixvine.phantasia.common.multiblock.IPhantasiaMultiblockShape;
import net.phoenixvine.phantasia.common.data.scene.PhantasiaScenes;
import net.phoenixvine.phantasia.common.multiblock.PhantasiaMultiblockRegistry;
import net.phoenixvine.wiki.client.scene.ScenePreview;
import net.phoenixvine.wiki.scene.SceneBlockInfo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** A bare 3D view of a registered multiblock: no script, baseplate or frame. */
@OnlyIn(Dist.CLIENT)
public final class PhantasiaCanvasPreview {

    private PhantasiaCanvasPreview() {}

    /** Null if the id is unknown or has no shape. */
    public static ScenePreview create(String machineId) {
        IPhantasiaMultiblockDefinition definition = PhantasiaMultiblockRegistry.resolve(machineId).orElse(null);
        if (definition == null) return null;
        List<IPhantasiaMultiblockShape> shapes = definition.getMatchingShapes();
        if (shapes == null || shapes.isEmpty()) shapes = definition.getAllShapes();
        if (shapes == null || shapes.isEmpty()) return null;

        SceneBlockInfo[][][] raw = shapes.get(0).getBlocks();
        Map<BlockPos, SceneBlockInfo> blocks = new HashMap<>();
        for (int x = 0; x < raw.length; x++)
            for (int y = 0; y < raw[x].length; y++)
                for (int z = 0; z < raw[x][y].length; z++)
                    if (raw[x][y][z] != null) blocks.put(new BlockPos(x, y, z), raw[x][y][z]);

        return new ScenePreview(blocks, Map.of(), definition::onShapeLoaded).onActive(definition::applyWorkingState);
    }

    /** Multiblock and scene ids that can be shown on a canvas. */
    public static List<String> modelIds() {
        List<String> ids = new java.util.ArrayList<>();
        PhantasiaMultiblockRegistry.getAllDefinitions().forEach(d -> ids.add(d.getId().toString()));
        PhantasiaScenes.all().forEach(s -> ids.add("scene:" + s.id));
        return ids;
    }

    /** Things a click on a canvas model can open. */
    public static List<String> links() {
        List<String> links = new java.util.ArrayList<>();
        links.add("machine");
        PhantasiaScenes.all().forEach(s -> links.add("scene:" + s.id));
        net.phoenixvine.phantasia.common.data.guides.PhantasiaGuideRegistry.all()
                .forEach(g -> links.add("guide:" + g.id));
        return links;
    }

    /** Every placement of a Phantasia scene. Null if the scene is unknown or empty. */
    public static ScenePreview scene(String sceneId) {
        PhantasiaSceneData scene = PhantasiaScenes.get(sceneId);
        if (scene == null) return null;

        Map<BlockPos, SceneBlockInfo> blocks = new HashMap<>();
        Map<IPhantasiaMultiblockDefinition, Set<BlockPos>> parts = new java.util.LinkedHashMap<>();
        List<Set<BlockPos>> positions = new java.util.ArrayList<>();
        List<IPhantasiaMultiblockDefinition> definitions = new java.util.ArrayList<>();
        for (PhantasiaSceneData.PlacementData placement : scene.placements) {
            IPhantasiaMultiblockDefinition definition = PhantasiaMultiblockRegistry.resolve(placement.machine)
                    .orElse(null);
            if (definition == null) continue;
            List<IPhantasiaMultiblockShape> shapes = definition.getMatchingShapes();
            if (shapes == null || shapes.isEmpty()) shapes = definition.getAllShapes();
            if (shapes == null || shapes.isEmpty()) continue;
            SceneBlockInfo[][][] raw = shapes.get(0).getBlocks();
            Set<BlockPos> own = new java.util.HashSet<>();
            for (int x = 0; x < raw.length; x++)
                for (int y = 0; y < raw[x].length; y++)
                    for (int z = 0; z < raw[x][y].length; z++) {
                        if (raw[x][y][z] == null) continue;
                        BlockPos at = new BlockPos(placement.x + x, placement.y + y, placement.z + z);
                        blocks.put(at, raw[x][y][z]);
                        own.add(at);
                    }
            definitions.add(definition);
            positions.add(own);
        }
        if (blocks.isEmpty()) return null;

        List<Set<BlockPos>> loaded = new java.util.ArrayList<>();
        ScenePreview preview = new ScenePreview(blocks, Map.of(), (world, origin, placed, localToWorld) -> {
            for (int i = 0; i < definitions.size(); i++) {
                Map<BlockPos, BlockPos> own = new HashMap<>(localToWorld);
                own.keySet().retainAll(positions.get(i));
                definitions.get(i).onShapeLoaded(world, origin, placed, own);
                loaded.add(new java.util.HashSet<>(own.values()));
            }
        });
        return preview.onActive((world, all, originals, working) -> {
            for (int i = 0; i < loaded.size(); i++) {
                definitions.get(i).applyWorkingState(world, loaded.get(i), originals, working);
            }
        });
    }
}
