package net.minecraft.client.particle;

import java.util.Optional;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.VibrationParticleEffect;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Quaternion;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3f;
import net.minecraft.world.Vibration;

@Environment(EnvType.CLIENT)
public class VibrationParticle extends SpriteBillboardParticle {
    private final Vibration vibration;
    private float field_28250;
    private float field_28248;

    VibrationParticle(ClientWorld world, Vibration vibration, int maxAge) {
        super(world, vibration.getOrigin().getX() + 0.5F, vibration.getOrigin().getY() + 0.5F, vibration.getOrigin().getZ() + 0.5F, 0.0, 0.0, 0.0);
        this.scale = 0.3F;
        this.vibration = vibration;
        this.maxAge = maxAge;
    }

    @Override
    public void buildGeometry(VertexConsumer vertexConsumer, Camera camera, float tickDelta) {
        float f = MathHelper.sin((this.age + tickDelta - (float) (Math.PI * 2)) * 0.05F) * 2.0F;
        float g = MathHelper.lerp(tickDelta, this.field_28248, this.field_28250);
        float h = 1.0472F;
        this.render(vertexConsumer, camera, tickDelta, quaternion -> {
            quaternion.hamiltonProduct(Vec3f.POSITIVE_Y.getRadialQuaternion(g));
            quaternion.hamiltonProduct(Vec3f.POSITIVE_X.getRadialQuaternion(-1.0472F));
            quaternion.hamiltonProduct(Vec3f.POSITIVE_Y.getRadialQuaternion(f));
        });
        this.render(vertexConsumer, camera, tickDelta, quaternion -> {
            quaternion.hamiltonProduct(Vec3f.POSITIVE_Y.getRadialQuaternion((float) -Math.PI + g));
            quaternion.hamiltonProduct(Vec3f.POSITIVE_X.getRadialQuaternion(1.0472F));
            quaternion.hamiltonProduct(Vec3f.POSITIVE_Y.getRadialQuaternion(f));
        });
    }

    private void render(VertexConsumer vertexConsumer, Camera camera, float tickDelta, Consumer<Quaternion> transforms) {
        Vec3d vec3d = camera.getPos();
        float f = (float)(MathHelper.lerp(tickDelta, this.prevPosX, this.x) - vec3d.getX());
        float g = (float)(MathHelper.lerp(tickDelta, this.prevPosY, this.y) - vec3d.getY());
        float h = (float)(MathHelper.lerp(tickDelta, this.prevPosZ, this.z) - vec3d.getZ());
        Vec3f vec3f = new Vec3f(0.5F, 0.5F, 0.5F);
        vec3f.normalize();
        Quaternion quaternion = new Quaternion(vec3f, 0.0F, true);
        transforms.accept(quaternion);
        Vec3f vec3f2 = new Vec3f(-1.0F, -1.0F, 0.0F);
        vec3f2.rotate(quaternion);
        Vec3f[] vec3fs = new Vec3f[]{new Vec3f(-1.0F, -1.0F, 0.0F), new Vec3f(-1.0F, 1.0F, 0.0F), new Vec3f(1.0F, 1.0F, 0.0F), new Vec3f(1.0F, -1.0F, 0.0F)};
        float i = this.getSize(tickDelta);

        for (int j = 0; j < 4; j++) {
            Vec3f vec3f3 = vec3fs[j];
            vec3f3.rotate(quaternion);
            vec3f3.scale(i);
            vec3f3.add(f, g, h);
        }

        float k = this.getMinU();
        float l = this.getMaxU();
        float m = this.getMinV();
        float n = this.getMaxV();
        int o = this.getBrightness(tickDelta);
        vertexConsumer.vertex(vec3fs[0].getX(), vec3fs[0].getY(), vec3fs[0].getZ())
            .texture(l, n)
            .color(this.colorRed, this.colorGreen, this.colorBlue, this.colorAlpha)
            .light(o)
            .next();
        vertexConsumer.vertex(vec3fs[1].getX(), vec3fs[1].getY(), vec3fs[1].getZ())
            .texture(l, m)
            .color(this.colorRed, this.colorGreen, this.colorBlue, this.colorAlpha)
            .light(o)
            .next();
        vertexConsumer.vertex(vec3fs[2].getX(), vec3fs[2].getY(), vec3fs[2].getZ())
            .texture(k, m)
            .color(this.colorRed, this.colorGreen, this.colorBlue, this.colorAlpha)
            .light(o)
            .next();
        vertexConsumer.vertex(vec3fs[3].getX(), vec3fs[3].getY(), vec3fs[3].getZ())
            .texture(k, n)
            .color(this.colorRed, this.colorGreen, this.colorBlue, this.colorAlpha)
            .light(o)
            .next();
    }

    @Override
    public int getBrightness(float tint) {
        return 240;
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public void tick() {
        super.tick();
        Optional<BlockPos> optional = this.vibration.getDestination().getPos(this.world);
        if (!optional.isPresent()) {
            this.markDead();
        } else {
            double d = (double)this.age / this.maxAge;
            BlockPos blockPos = this.vibration.getOrigin();
            BlockPos blockPos2 = optional.get();
            this.x = MathHelper.lerp(d, blockPos.getX() + 0.5, blockPos2.getX() + 0.5);
            this.y = MathHelper.lerp(d, blockPos.getY() + 0.5, blockPos2.getY() + 0.5);
            this.z = MathHelper.lerp(d, blockPos.getZ() + 0.5, blockPos2.getZ() + 0.5);
            this.field_28248 = this.field_28250;
            this.field_28250 = (float)MathHelper.atan2(this.x - blockPos2.getX(), this.z - blockPos2.getZ());
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<VibrationParticleEffect> {
        private final SpriteProvider spriteProvider;

        public Factory(SpriteProvider spriteProvider) {
            this.spriteProvider = spriteProvider;
        }

        public Particle createParticle(
            VibrationParticleEffect vibrationParticleEffect, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i
        ) {
            VibrationParticle vibrationParticle = new VibrationParticle(
                clientWorld, vibrationParticleEffect.getVibration(), vibrationParticleEffect.getVibration().getArrivalInTicks()
            );
            vibrationParticle.setSprite(this.spriteProvider);
            vibrationParticle.setColorAlpha(1.0F);
            return vibrationParticle;
        }
    }
}

