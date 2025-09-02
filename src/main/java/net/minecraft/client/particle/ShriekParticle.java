package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11944;
import net.minecraft.client.render.Camera;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ShriekParticleEffect;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import org.joml.Quaternionf;

@Environment(EnvType.CLIENT)
public class ShriekParticle extends BillboardParticle {
    private static final float X_ROTATION = 1.0472F;
    private int delay;

    ShriekParticle(ClientWorld world, double x, double y, double z, int delay, Sprite sprite) {
        super(world, x, y, z, 0.0, 0.0, 0.0, sprite);
        this.scale = 0.85F;
        this.delay = delay;
        this.maxAge = 30;
        this.gravityStrength = 0.0F;
        this.velocityX = 0.0;
        this.velocityY = 0.1;
        this.velocityZ = 0.0;
    }

    @Override
    public float getSize(float tickProgress) {
        return this.scale * MathHelper.clamp((this.age + tickProgress) / this.maxAge * 0.75F, 0.0F, 1.0F);
    }

    @Override
    public void render(class_11944 lvt1, Camera camera, float f) {
        if (this.delay <= 0) {
            this.field_62636 = 1.0F - MathHelper.clamp((this.age + f) / this.maxAge, 0.0F, 1.0F);
            Quaternionf quaternionf = new Quaternionf();
            quaternionf.rotationX(-1.0472F);
            this.render(lvt1, camera, quaternionf, f);
            quaternionf.rotationYXZ((float) -Math.PI, 1.0472F, 0.0F);
            this.render(lvt1, camera, quaternionf, f);
        }
    }

    @Override
    public int getBrightness(float tint) {
        return 240;
    }

    @Override
    public BillboardParticle.class_11941 method_74255() {
        return BillboardParticle.class_11941.TRANSLUCENT;
    }

    @Override
    public void tick() {
        if (this.delay > 0) {
            this.delay--;
        } else {
            super.tick();
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<ShriekParticleEffect> {
        private final SpriteProvider spriteProvider;

        public Factory(SpriteProvider spriteProvider) {
            this.spriteProvider = spriteProvider;
        }

        public Particle createParticle(
            ShriekParticleEffect shriekParticleEffect, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            ShriekParticle shriekParticle = new ShriekParticle(clientWorld, d, e, f, shriekParticleEffect.getDelay(), this.spriteProvider.getSprite(random));
            shriekParticle.method_74308(1.0F);
            return shriekParticle;
        }
    }
}

