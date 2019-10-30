package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public abstract class BillboardParticle extends Particle {
    protected float scale = 0.1F * (this.random.nextFloat() * 0.5F + 0.5F) * 2.0F;

    protected BillboardParticle(World world, double d, double e, double f) {
        super(world, d, e, f);
    }

    protected BillboardParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, g, h, i);
    }

    @Override
    public void buildGeometry(VertexConsumer vertexConsumer, Camera camera, float tickDelta, float f, float g, float h, float i, float j) {
        float k = this.getSize(tickDelta);
        float l = this.getMinU();
        float m = this.getMaxU();
        float n = this.getMinV();
        float o = this.getMaxV();
        float p = (float)(MathHelper.lerp(tickDelta, this.prevPosX, this.x) - cameraX);
        float q = (float)(MathHelper.lerp(tickDelta, this.prevPosY, this.y) - cameraY);
        float r = (float)(MathHelper.lerp(tickDelta, this.prevPosZ, this.z) - cameraZ);
        int s = this.getColorMultiplier(tickDelta);
        Vec3d[] vec3ds = new Vec3d[]{
            new Vec3d(-f * k - i * k, -g * k, -h * k - j * k),
            new Vec3d(-f * k + i * k, g * k, -h * k + j * k),
            new Vec3d(f * k + i * k, g * k, h * k + j * k),
            new Vec3d(f * k - i * k, -g * k, h * k - j * k)
        };
        if (this.angle != 0.0F) {
            float t = MathHelper.lerp(tickDelta, this.prevAngle, this.angle);
            float u = MathHelper.cos(t * 0.5F);
            float v = (float)(MathHelper.sin(t * 0.5F) * camera.getHorizontalPlane().x);
            float w = (float)(MathHelper.sin(t * 0.5F) * camera.getHorizontalPlane().y);
            float x = (float)(MathHelper.sin(t * 0.5F) * camera.getHorizontalPlane().z);
            Vec3d vec3d = new Vec3d(v, w, x);

            for (int y = 0; y < 4; y++) {
                vec3ds[y] = vec3d.multiply(2.0 * vec3ds[y].dotProduct(vec3d))
                    .add(vec3ds[y].multiply(u * u - vec3d.dotProduct(vec3d)))
                    .add(vec3d.crossProduct(vec3ds[y]).multiply(2.0F * u));
            }
        }

        vertexConsumer.vertex(p + vec3ds[0].x, q + vec3ds[0].y, r + vec3ds[0].z)
            .texture(m, o)
            .color(this.colorRed, this.colorGreen, this.colorBlue, this.colorAlpha)
            .light(s)
            .next();
        vertexConsumer.vertex(p + vec3ds[1].x, q + vec3ds[1].y, r + vec3ds[1].z)
            .texture(m, n)
            .color(this.colorRed, this.colorGreen, this.colorBlue, this.colorAlpha)
            .light(s)
            .next();
        vertexConsumer.vertex(p + vec3ds[2].x, q + vec3ds[2].y, r + vec3ds[2].z)
            .texture(l, n)
            .color(this.colorRed, this.colorGreen, this.colorBlue, this.colorAlpha)
            .light(s)
            .next();
        vertexConsumer.vertex(p + vec3ds[3].x, q + vec3ds[3].y, r + vec3ds[3].z)
            .texture(l, o)
            .color(this.colorRed, this.colorGreen, this.colorBlue, this.colorAlpha)
            .light(s)
            .next();
    }

    public float getSize(float tickDelta) {
        return this.scale;
    }

    @Override
    public Particle scale(float scale) {
        this.scale *= scale;
        return super.scale(scale);
    }

    protected abstract float getMinU();

    protected abstract float getMaxU();

    protected abstract float getMinV();

    protected abstract float getMaxV();
}

