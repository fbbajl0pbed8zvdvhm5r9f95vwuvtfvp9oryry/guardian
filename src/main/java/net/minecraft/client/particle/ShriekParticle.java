package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ShriekParticleOption;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class ShriekParticle extends TextureSheetParticle {
    private static final Vector3f ROTATION_VECTOR = Util.make(new Vector3f(0.5F, 0.5F, 0.5F), Vector3f::normalize);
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
            this.renderRotatedParticle(buffer, renderInfo, partialTicks, quaternion -> {
                quaternion.mul(Vector3f.YP.rotation(0.0F));
                quaternion.mul(Vector3f.XP.rotation(-1.0472F));
            });
            this.renderRotatedParticle(buffer, renderInfo, partialTicks, quaternion -> {
                quaternion.mul(Vector3f.YP.rotation((float) -Math.PI));
                quaternion.mul(Vector3f.XP.rotation(1.0472F));
            });
        }
    }

    private void renderRotatedParticle(VertexConsumer consumer, Camera camera, float f, Consumer<Quaternion> quaternion) {
        Vec3 vec3 = camera.getPosition();
        float g = (float)(Mth.lerp(f, this.xo, this.x) - vec3.x());
        float h = (float)(Mth.lerp(f, this.yo, this.y) - vec3.y());
        float i = (float)(Mth.lerp(f, this.zo, this.z) - vec3.z());
        Quaternion quaternion2 = new Quaternion(ROTATION_VECTOR, 0.0F, true);
        quaternion.accept(quaternion2);
        TRANSFORM_VECTOR.transform(quaternion2);
        Vector3f[] vector3fs = new Vector3f[]{
            new Vector3f(-1.0F, -1.0F, 0.0F), new Vector3f(-1.0F, 1.0F, 0.0F), new Vector3f(1.0F, 1.0F, 0.0F), new Vector3f(1.0F, -1.0F, 0.0F)
        };
        float j = this.getQuadSize(f);

        for (int k = 0; k < 4; k++) {
            Vector3f vector3f = vector3fs[k];
            vector3f.transform(quaternion2);
            vector3f.mul(j);
            vector3f.add(g, h, i);
        }

        int l = this.getLightColor(f);
        this.makeCornerVertex(consumer, vector3fs[0], this.getU1(), this.getV1(), l);
        this.makeCornerVertex(consumer, vector3fs[1], this.getU1(), this.getV0(), l);
        this.makeCornerVertex(consumer, vector3fs[2], this.getU0(), this.getV0(), l);
        this.makeCornerVertex(consumer, vector3fs[3], this.getU0(), this.getV1(), l);
    }

    private void makeCornerVertex(VertexConsumer consumer, Vector3f vec3f, float f, float g, int i) {
        consumer.vertex(vec3f.x(), vec3f.y(), vec3f.z()).uv(f, g).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(i).endVertex();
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

