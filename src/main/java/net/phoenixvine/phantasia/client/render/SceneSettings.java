package net.phoenixvine.phantasia.client.render;

/** Host-supplied tuning for a scene renderer. Read live, so config changes apply without rebuilding. */
public interface SceneSettings {

    SceneSettings DEFAULT = new SceneSettings() {};

    /** Snapshots larger than this many blocks are baked in streamed chunks. */
    default int streamingThreshold() {
        return PhantasiaWorldRenderer.STREAMING_THRESHOLD;
    }

    /** Maximum animateTick calls per game tick. */
    default int animateTickBudget() {
        return 2048;
    }

    /** Hover picking reads the depth buffer back. Leave off when nothing uses getLastHitResult(). */
    default boolean picking() {
        return true;
    }

    /** Periodic render timing dump to the log. */
    default boolean profiling() {
        return Boolean.getBoolean("phantasia.sceneProfiler");
    }
}
