package net.minecraft.unmapped;

import com.mojang.blaze3d.vertex.BufferBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.particle.Particle;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public abstract class C_49686641 extends Particle {
    protected float f_76916121 = 0.1F * (this.random.nextFloat() * 0.5F + 0.5F) * 2.0F;

    protected C_49686641(World world, double d, double e, double f) {
        super(world, d, e, f);
    }

    protected C_49686641(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, g, h, i);
    }

    @Override
    public void render(BufferBuilder bufferBuilder, Camera camera, float f, float g, float h, float i, float j, float k) {
        float l = this.m_30958363(f);
        float m = this.m_88347102();
        float n = this.m_09923853();
        float o = this.m_08353743();
        float p = this.m_87273612();
        float q = (float)(MathHelper.m_23874002(f, this.lastX, this.x) - lerpCameraX);
        float r = (float)(MathHelper.m_23874002(f, this.lastY, this.y) - lerpCameraY);
        float s = (float)(MathHelper.m_23874002(f, this.lastZ, this.z) - lerpCameraZ);
        int t = this.getLightColor(f);
        int u = t >> 16 & 65535;
        int v = t & 65535;
        Vec3d[] vec3ds = new Vec3d[]{
            new Vec3d(-g * l - j * l, -h * l, -i * l - k * l),
            new Vec3d(-g * l + j * l, h * l, -i * l + k * l),
            new Vec3d(g * l + j * l, h * l, i * l + k * l),
            new Vec3d(g * l - j * l, -h * l, i * l - k * l)
        };
        if (this.roll != 0.0F) {
            float w = MathHelper.m_59757993(f, this.lastRoll, this.roll);
            float x = MathHelper.cos(w * 0.5F);
            float y = (float)(MathHelper.sin(w * 0.5F) * camera.m_49958644().x);
            float z = (float)(MathHelper.sin(w * 0.5F) * camera.m_49958644().y);
            float ab = (float)(MathHelper.sin(w * 0.5F) * camera.m_49958644().z);
            Vec3d vec3d = new Vec3d(y, z, ab);

            for (int bb = 0; bb < 4; bb++) {
                vec3ds[bb] = vec3d.scale(2.0 * vec3ds[bb].dot(vec3d))
                    .add(vec3ds[bb].scale(x * x - vec3d.dot(vec3d)))
                    .add(vec3d.cross(vec3ds[bb]).scale(2.0F * x));
            }
        }

        bufferBuilder.vertex(q + vec3ds[0].x, r + vec3ds[0].y, s + vec3ds[0].z)
            .texture(n, p)
            .color(this.red, this.green, this.blue, this.alpha)
            .texture(u, v)
            .nextVertex();
        bufferBuilder.vertex(q + vec3ds[1].x, r + vec3ds[1].y, s + vec3ds[1].z)
            .texture(n, o)
            .color(this.red, this.green, this.blue, this.alpha)
            .texture(u, v)
            .nextVertex();
        bufferBuilder.vertex(q + vec3ds[2].x, r + vec3ds[2].y, s + vec3ds[2].z)
            .texture(m, o)
            .color(this.red, this.green, this.blue, this.alpha)
            .texture(u, v)
            .nextVertex();
        bufferBuilder.vertex(q + vec3ds[3].x, r + vec3ds[3].y, s + vec3ds[3].z)
            .texture(m, p)
            .color(this.red, this.green, this.blue, this.alpha)
            .texture(u, v)
            .nextVertex();
    }

    public float m_30958363(float f) {
        return this.f_76916121;
    }

    @Override
    public Particle multiplySize(float f) {
        this.f_76916121 *= f;
        return super.multiplySize(f);
    }

    protected abstract float m_88347102();

    protected abstract float m_09923853();

    protected abstract float m_08353743();

    protected abstract float m_87273612();
}

