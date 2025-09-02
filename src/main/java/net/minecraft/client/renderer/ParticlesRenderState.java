package net.minecraft.client.renderer;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ParticlesRenderState {
    public final List<ParticleGroupRenderState> particles = new ArrayList<>();

    public void reset() {
        this.particles.forEach(ParticleGroupRenderState::clear);
        this.particles.clear();
    }

    public void add(ParticleGroupRenderState particleGroupRenderState) {
        this.particles.add(particleGroupRenderState);
    }

    public void submit(SubmitNodeStorage submitNodeStorage) {
        for (ParticleGroupRenderState particleGroupRenderState : this.particles) {
            particleGroupRenderState.submit(submitNodeStorage);
        }
    }
}

