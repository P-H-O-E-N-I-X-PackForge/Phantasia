package net.phoenixvine.phantasia.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.phoenixvine.phantasia.client.render.BlockStateResolver;
import net.phoenixvine.phantasia.client.render.PhantasiaTrackedDummyWorld;
import net.phoenixvine.phantasia.client.render.PhantasiaWorldRenderer;
import net.phoenixvine.phantasia.client.render.SceneSettings;
import net.phoenixvine.phantasia.common.data.variant.PhantasiaVariantState;
import net.phoenixvine.phantasia.configs.PhantasiaConfigs;

/** Builds scene renderers wired to Phantasia's config and variant selections. */
@OnlyIn(Dist.CLIENT)
public final class PhantasiaRenderers {

    private static final BlockStateResolver VARIANTS = (pos, base) -> PhantasiaVariantState.get()
            .resolveState(pos, base);

    private PhantasiaRenderers() {}

    /** For screens that need hover picking. */
    public static PhantasiaWorldRenderer interactive(PhantasiaTrackedDummyWorld world) {
        return new PhantasiaWorldRenderer(world, settings(true), VARIANTS);
    }

    /** For embedded previews: no depth readback. */
    public static PhantasiaWorldRenderer preview(PhantasiaTrackedDummyWorld world) {
        return new PhantasiaWorldRenderer(world, settings(false), VARIANTS);
    }

    private static SceneSettings settings(boolean picking) {
        return new SceneSettings() {

            @Override
            public int streamingThreshold() {
                if (PhantasiaConfigs.INSTANCE == null) return PhantasiaWorldRenderer.STREAMING_THRESHOLD;
                return switch (PhantasiaConfigs.INSTANCE.phantasiaUI.streamingMode) {
                    case PERFORMANCE -> 500;
                    case QUALITY -> 20_000;
                    default -> PhantasiaWorldRenderer.STREAMING_THRESHOLD;
                };
            }

            @Override
            public int animateTickBudget() {
                return PhantasiaConfigs.INSTANCE != null ? PhantasiaConfigs.INSTANCE.phantasiaUI.animateTickBudget :
                        SceneSettings.super.animateTickBudget();
            }

            @Override
            public boolean picking() {
                return picking;
            }
        };
    }
}
