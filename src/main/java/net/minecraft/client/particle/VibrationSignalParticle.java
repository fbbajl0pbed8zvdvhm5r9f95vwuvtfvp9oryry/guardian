package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Optional;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.VibrationParticleOption;
import net.minecraft.util.Mth;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class VibrationSignalParticle extends TextureSheetParticle {
    private final PositionSource target;
    private float rot;
    private float rotO;
    private float pitch;
    private float pitchO;

    VibrationSignalParticle(ClientLevel level, double x, double y, double z, PositionSource target, int lifetime) {
        super(level, x, y, z, 0.0, 0.0, 0.0);
        this.quadSize = 0.3F;
        this.target = target;
        this.lifetime = lifetime;
        Optional<Vec3> optional = target.getPosition(level);
        if (optional.isPresent()) {
            Vec3 vec3 = optional.get();
            double d = x - vec3.x();
            double e = y - vec3.y();
            double f = z - vec3.z();
            this.rotO = this.rot = (float)Mth.atan2(d, f);
            this.pitchO = this.pitch = (float)Mth.atan2(e, Math.sqrt(d * d + f * f));
        }
    }

    @Override
    public void render(VertexConsumer buffer, Camera renderInfo, float partialTicks) {
        float f = Mth.sin((this.age + partialTicks - (float) (Math.PI * 2)) * 0.05F) * 2.0F;
        float g = Mth.lerp(partialTicks, this.rotO, this.rot);
        float h = Mth.lerp(partialTicks, this.pitchO, this.pitch) + (float) (Math.PI / 2);
        this.renderSignal(buffer, renderInfo, partialTicks, quaternion -> quaternion.rotateY(g).rotateX(-h).rotateY(f));
        this.renderSignal(buffer, renderInfo, partialTicks, quaternion -> quaternion.rotateY((float) -Math.PI + g).rotateX(h).rotateY(f));
    }

    private void renderSignal(VertexConsumer buffer, Camera renderInfo, float partialTicks, Consumer<Quaternionf> quaternionConsumer) {
        Vec3 vec3 = renderInfo.getPosition();
        float f = (float)(Mth.lerp(partialTicks, this.xo, this.x) - vec3.x());
        float g = (float)(Mth.lerp(partialTicks, this.yo, this.y) - vec3.y());
        float h = (float)(Mth.lerp(partialTicks, this.zo, this.z) - vec3.z());
        Vector3f vector3f = new Vector3f(0.5F, 0.5F, 0.5F).normalize();
        Quaternionf quaternionf = new Quaternionf().setAngleAxis(0.0F, vector3f.x(), vector3f.y(), vector3f.z());
        quaternionConsumer.accept(quaternionf);
        Vector3f[] vector3fs = new Vector3f[]{
            new Vector3f(-1.0F, -1.0F, 0.0F), new Vector3f(-1.0F, 1.0F, 0.0F), new Vector3f(1.0F, 1.0F, 0.0F), new Vector3f(1.0F, -1.0F, 0.0F)
        };
        float i = this.getQuadSize(partialTicks);

        for (int j = 0; j < 4; j++) {
            Vector3f vector3f2 = vector3fs[j];
            vector3f2.rotate(quaternionf);
            vector3f2.mul(i);
            vector3f2.add(f, g, h);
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
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            Optional<Vec3> optional = this.target.getPosition(this.level);
            if (optional.isEmpty()) {
                this.remove();
            } else {
                int i = this.lifetime - this.age;
                double d = 1.0 / i;
                Vec3 vec3 = optional.get();
                this.x = Mth.lerp(d, this.x, vec3.x());
                this.y = Mth.lerp(d, this.y, vec3.y());
                this.z = Mth.lerp(d, this.z, vec3.z());
                double e = this.x - vec3.x();
                double f = this.y - vec3.y();
                double g = this.z - vec3.z();
                this.rotO = this.rot;
                this.rot = (float)Mth.atan2(e, g);
                this.pitchO = this.pitch;
                this.pitch = (float)Mth.atan2(f, Math.sqrt(e * e + g * g));
            }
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
            VibrationSignalParticle vibrationSignalParticle = new VibrationSignalParticle(level, x, y, z, type.getDestination(), type.getArrivalInTicks());
            vibrationSignalParticle.pickSprite(this.sprite);
            vibrationSignalParticle.setAlpha(1.0F);
            return vibrationSignalParticle;
        }
    }
}

