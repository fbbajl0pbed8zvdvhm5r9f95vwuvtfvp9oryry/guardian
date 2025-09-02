package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.ElderGuardianEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public class class_11930 extends Particle {
    protected final class_11912 field_62614;
    protected final RenderLayer field_62615 = RenderLayer.getEntityTranslucent(ElderGuardianEntityRenderer.TEXTURE);

    class_11930(ClientWorld clientWorld, double d, double e, double f) {
        super(clientWorld, d, e, f);
        this.field_62614 = new class_11912(MinecraftClient.getInstance().getLoadedEntityModels().getModelPart(EntityModelLayers.ELDER_GUARDIAN));
        this.gravityStrength = 0.0F;
        this.maxAge = 30;
    }

    @Override
    public ParticleTextureSheet method_74274() {
        return ParticleTextureSheet.ELDER_GUARDIANS;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        public Particle createParticle(
            SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            return new class_11930(clientWorld, d, e, f);
        }
    }
}

