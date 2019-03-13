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
public abstract class C_9680243 extends Particle {
    protected float f_2472743 = 0.1F * (this.random.nextFloat() * 0.5F + 0.5F) * 2.0F;

    protected C_9680243(World world, double d, double e, double f) {
        super(world, d, e, f);
    }

    protected C_9680243(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, g, h, i);
    }

    @Override
    public void render(BufferBuilder bufferBuilder, Camera camera, float f, float g, float h, float i, float j, float k) {
        float l = this.m_9721070(f);
        float m = this.m_0783457();
        float n = this.m_9318665();
        float o = this.m_9900573();
        float p = this.m_8079442();
        float q = (float)(MathHelper.m_4848186(f, this.lastX, this.x) - lerpCameraX);
        float r = (float)(MathHelper.m_4848186(f, this.lastY, this.y) - lerpCameraY);
        float s = (float)(MathHelper.m_4848186(f, this.lastZ, this.z) - lerpCameraZ);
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
            float w = MathHelper.m_0266501(f, this.lastRoll, this.roll);
            float x = MathHelper.cos(w * 0.5F);
            float y = (float)(MathHelper.sin(w * 0.5F) * camera.m_3585668().x);
            float z = (float)(MathHelper.sin(w * 0.5F) * camera.m_3585668().y);
            float ab = (float)(MathHelper.sin(w * 0.5F) * camera.m_3585668().z);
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

    public float m_9721070(float f) {
        return this.f_2472743;
    }

    @Override
    public Particle multiplySize(float f) {
        this.f_2472743 *= f;
        return super.multiplySize(f);
    }

    protected abstract float m_0783457();

    protected abstract float m_9318665();

    protected abstract float m_9900573();

    protected abstract float m_8079442();
}

