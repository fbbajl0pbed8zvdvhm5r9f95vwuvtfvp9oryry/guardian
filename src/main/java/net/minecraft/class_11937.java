package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.NoRenderParticle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;

@Environment(EnvType.CLIENT)
public class class_11937 extends class_11938<NoRenderParticle> {
    private static final class_11942 field_62617 = orderedRenderCommandQueue -> {};

    public class_11937(ParticleManager particleManager) {
        super(particleManager);
    }

    @Override
    public class_11942 method_74276(Frustum frustum, Camera camera, float f) {
        return field_62617;
    }
}

