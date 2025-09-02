package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.ParticleGroupRenderState;
import net.minecraft.client.renderer.culling.Frustum;

@Environment(EnvType.CLIENT)
public class NoRenderParticleGroup extends ParticleGroup<NoRenderParticle> {
    private static final ParticleGroupRenderState EMPTY_RENDER_STATE = submitNodeCollector -> {};

    public NoRenderParticleGroup(ParticleEngine particleEngine) {
        super(particleEngine);
    }

    @Override
    public ParticleGroupRenderState extractRenderState(Frustum frustum, Camera camera, float f) {
        return EMPTY_RENDER_STATE;
    }
}

