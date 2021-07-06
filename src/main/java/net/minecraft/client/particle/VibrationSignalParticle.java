package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import java.util.Optional;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.VibrationParticleOption;
import net.minecraft.util.Mth;
import net.minecraft.world.level.gameevent.vibrations.VibrationPath;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class VibrationSignalParticle extends TextureSheetParticle {
    private final VibrationPath vibrationPath;
    private float yRot;
    private float yRotO;

    VibrationSignalParticle(ClientLevel level, VibrationPath vibrationPath, int lifetime) {
        super(level, vibrationPath.getOrigin().getX() + 0.5F, vibrationPath.getOrigin().getY() + 0.5F, vibrationPath.getOrigin().getZ() + 0.5F, 0.0, 0.0, 0.0);
        this.quadSize = 0.3F;
        this.vibrationPath = vibrationPath;
        this.lifetime = lifetime;
    }

    @Override
    public void render(VertexConsumer buffer, Camera renderInfo, float partialTicks) {
        float f = Mth.sin((this.age + partialTicks - (float) (Math.PI * 2)) * 0.05F) * 2.0F;
        float g = Mth.lerp(partialTicks, this.yRotO, this.yRot);
        float h = 1.0472F;
        this.renderSignal(buffer, renderInfo, partialTicks, quaternion -> {
            quaternion.mul(Vector3f.YP.rotation(g));
            quaternion.mul(Vector3f.XP.rotation(-1.0472F));
            quaternion.mul(Vector3f.YP.rotation(f));
        });
        this.renderSignal(buffer, renderInfo, partialTicks, quaternion -> {
            quaternion.mul(Vector3f.YP.rotation((float) -Math.PI + g));
            quaternion.mul(Vector3f.XP.rotation(1.0472F));
            quaternion.mul(Vector3f.YP.rotation(f));
        });
    }

    private void renderSignal(VertexConsumer buffer, Camera renderInfo, float partialTicks, Consumer<Quaternion> quaternionConsumer) {
        Vec3 vec3 = renderInfo.getPosition();
        float f = (float)(Mth.lerp(partialTicks, this.xo, this.x) - vec3.x());
        float g = (float)(Mth.lerp(partialTicks, this.yo, this.y) - vec3.y());
        float h = (float)(Mth.lerp(partialTicks, this.zo, this.z) - vec3.z());
        Vector3f vector3f = new Vector3f(0.5F, 0.5F, 0.5F);
        vector3f.normalize();
        Quaternion quaternion = new Quaternion(vector3f, 0.0F, true);
        quaternionConsumer.accept(quaternion);
        Vector3f vector3f2 = new Vector3f(-1.0F, -1.0F, 0.0F);
        vector3f2.transform(quaternion);
        Vector3f[] vector3fs = new Vector3f[]{
            new Vector3f(-1.0F, -1.0F, 0.0F), new Vector3f(-1.0F, 1.0F, 0.0F), new Vector3f(1.0F, 1.0F, 0.0F), new Vector3f(1.0F, -1.0F, 0.0F)
        };
        float i = this.getQuadSize(partialTicks);

        for (int j = 0; j < 4; j++) {
            Vector3f vector3f3 = vector3fs[j];
            vector3f3.transform(quaternion);
            vector3f3.mul(i);
            vector3f3.add(f, g, h);
        }

        float k = this.getU0();
        float l = this.getU1();
        float m = this.getV0();
        float n = this.getV1();
        int o = this.getLightColor(partialTicks);
        buffer.vertex(vector3fs[0].x(), vector3fs[0].y(), vector3fs[0].z()).uv(l, n).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(o).endVertex();
        buffer.vertex(vector3fs[1].x(), vector3fs[1].y(), vector3fs[1].z()).uv(l, m).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(o).endVertex();
        buffer.vertex(vector3fs[2].x(), vector3fs[2].y(), vector3fs[2].z()).uv(k, m).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(o).endVertex();
        buffer.vertex(vector3fs[3].x(), vector3fs[3].y(), vector3fs[3].z()).uv(k, n).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(o).endVertex();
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
        super.tick();
        Optional<BlockPos> optional = this.vibrationPath.getDestination().getPosition(this.level);
        if (!optional.isPresent()) {
            this.remove();
        } else {
            double d = (double)this.age / this.lifetime;
            BlockPos blockPos = this.vibrationPath.getOrigin();
            BlockPos blockPos2 = optional.get();
            this.x = Mth.lerp(d, blockPos.getX() + 0.5, blockPos2.getX() + 0.5);
            this.y = Mth.lerp(d, blockPos.getY() + 0.5, blockPos2.getY() + 0.5);
            this.z = Mth.lerp(d, blockPos.getZ() + 0.5, blockPos2.getZ() + 0.5);
            this.yRotO = this.yRot;
            this.yRot = (float)Mth.atan2(this.x - blockPos2.getX(), this.z - blockPos2.getZ());
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Provider implements ParticleProvider<VibrationParticleOption> {
        private final SpriteSet sprite;

        public Provider(SpriteSet sprites) {
            this.sprite = sprites;
        }

        public Particle createParticle(
            VibrationParticleOption type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed
        ) {
            VibrationSignalParticle vibrationSignalParticle = new VibrationSignalParticle(
                level, type.getVibrationPath(), type.getVibrationPath().getArrivalInTicks()
            );
            vibrationSignalParticle.pickSprite(this.sprite);
            vibrationSignalParticle.setAlpha(1.0F);
            return vibrationSignalParticle;
        }
    }
}

