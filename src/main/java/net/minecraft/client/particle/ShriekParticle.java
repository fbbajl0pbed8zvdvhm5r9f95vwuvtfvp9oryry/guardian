package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ShriekParticleOption;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class ShriekParticle extends TextureSheetParticle {
    private static final Vector3f ROTATION_VECTOR = new Vector3f(0.5F, 0.5F, 0.5F).normalize();
    private static final Vector3f TRANSFORM_VECTOR = new Vector3f(-1.0F, -1.0F, 0.0F);
    private static final float MAGICAL_X_ROT = 1.0472F;
    private int delay;

    ShriekParticle(ClientLevel level, double x, double y, double z, int delay) {
        super(level, x, y, z, 0.0, 0.0, 0.0);
        this.quadSize = 0.85F;
        this.delay = delay;
        this.lifetime = 30;
        this.gravity = 0.0F;
        this.xd = 0.0;
        this.yd = 0.1;
        this.zd = 0.0;
    }

    @Override
    public float getQuadSize(float scaleFactor) {
        return this.quadSize * Mth.clamp((this.age + scaleFactor) / this.lifetime * 0.75F, 0.0F, 1.0F);
    }

    @Override
    public void render(VertexConsumer buffer, Camera renderInfo, float partialTicks) {
        if (this.delay <= 0) {
            this.alpha = 1.0F - Mth.clamp((this.age + partialTicks) / this.lifetime, 0.0F, 1.0F);
            this.renderRotatedParticle(buffer, renderInfo, partialTicks, quaternionf -> quaternionf.mul(new Quaternionf().rotationX(-1.0472F)));
            this.renderRotatedParticle(
                buffer, renderInfo, partialTicks, quaternionf -> quaternionf.mul(new Quaternionf().rotationYXZ((float) -Math.PI, 1.0472F, 0.0F))
            );
        }
    }

    private void renderRotatedParticle(VertexConsumer consumer, Camera camera, float partialTick, Consumer<Quaternionf> quaternion) {
        Vec3 vec3 = camera.getPosition();
        float f = (float)(Mth.lerp(partialTick, this.xo, this.x) - vec3.x());
        float g = (float)(Mth.lerp(partialTick, this.yo, this.y) - vec3.y());
        float h = (float)(Mth.lerp(partialTick, this.zo, this.z) - vec3.z());
        Quaternionf quaternionf = new Quaternionf().setAngleAxis(0.0F, ROTATION_VECTOR.x(), ROTATION_VECTOR.y(), ROTATION_VECTOR.z());
        quaternion.accept(quaternionf);
        quaternionf.transform(TRANSFORM_VECTOR);
        Vector3f[] vector3fs = new Vector3f[]{
            new Vector3f(-1.0F, -1.0F, 0.0F), new Vector3f(-1.0F, 1.0F, 0.0F), new Vector3f(1.0F, 1.0F, 0.0F), new Vector3f(1.0F, -1.0F, 0.0F)
        };
        float i = this.getQuadSize(partialTick);

        for (int j = 0; j < 4; j++) {
            Vector3f vector3f = vector3fs[j];
            vector3f.rotate(quaternionf);
            vector3f.mul(i);
            vector3f.add(f, g, h);
        }

        int k = this.getLightColor(partialTick);
        this.makeCornerVertex(consumer, vector3fs[0], this.getU1(), this.getV1(), k);
        this.makeCornerVertex(consumer, vector3fs[1], this.getU1(), this.getV0(), k);
        this.makeCornerVertex(consumer, vector3fs[2], this.getU0(), this.getV0(), k);
        this.makeCornerVertex(consumer, vector3fs[3], this.getU0(), this.getV1(), k);
    }

    private void makeCornerVertex(VertexConsumer consumer, Vector3f vertex, float u, float v, int packedLight) {
        consumer.vertex(vertex.x(), vertex.y(), vertex.z()).uv(u, v).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(packedLight).endVertex();
    }

    @Override
    public int getLightColor(float partialTick) {
        return 240;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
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
    public static class Provider implements ParticleProvider<ShriekParticleOption> {
        private final SpriteSet sprite;

        public Provider(SpriteSet sprite) {
            this.sprite = sprite;
        }

        public Particle createParticle(ShriekParticleOption type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            ShriekParticle shriekParticle = new ShriekParticle(level, x, y, z, type.getDelay());
            shriekParticle.pickSprite(this.sprite);
            shriekParticle.setAlpha(1.0F);
            return shriekParticle;
        }
    }
}

