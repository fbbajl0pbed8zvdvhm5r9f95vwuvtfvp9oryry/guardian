package net.minecraft.client.renderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface ParticleGroupRenderState {
    void submit(SubmitNodeCollector submitNodeCollector);

    default void clear() {
    }
}

