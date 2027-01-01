package net.phoenixvine.phantasia.client;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.phoenixvine.phantasia.api.PhantasiaAPI;
import net.phoenixvine.phantasia.api.PhantasiaCanvasPreview;
import net.phoenixvine.wiki.client.model.ClickActions;
import net.phoenixvine.wiki.client.scene.MultiblockSources;
import net.phoenixvine.wiki.client.scene.ScenePreview;

import java.util.Collection;
import java.util.List;

/** Offers Phantasia's multiblocks, scenes and guides to Wiki model blocks. */
@OnlyIn(Dist.CLIENT)
public final class PhantasiaWikiModels {

    private PhantasiaWikiModels() {}

    public static void register() {
        MultiblockSources.register(new MultiblockSources.Source() {

            @Override
            public ScenePreview create(ResourceLocation id) {
                return id.getNamespace().equals("scene") ? PhantasiaCanvasPreview.scene(id.getPath()) :
                        PhantasiaCanvasPreview.create(id.toString());
            }

            @Override
            public Collection<String> ids() {
                return PhantasiaCanvasPreview.modelIds();
            }
        });
        ClickActions.register("machine", new ClickActions.Action(false, null, PhantasiaAPI::openForMachine));
        ClickActions.register("scene",
                new ClickActions.Action(true, () -> targets("scene:"), PhantasiaAPI::openScene));
        ClickActions.register("guide",
                new ClickActions.Action(true, () -> targets("guide:"), PhantasiaAPI::openGuide));
    }

    private static List<String> targets(String prefix) {
        return PhantasiaCanvasPreview.links().stream().filter(s -> s.startsWith(prefix))
                .map(s -> s.substring(prefix.length())).toList();
    }
}
