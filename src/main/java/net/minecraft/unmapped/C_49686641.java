package net.minecraft.unmapped;

import com.mojang.blaze3d.vertex.BufferBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.particle.Particle;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class C_49686641 extends Particle {
    public C_49686641(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, g, h, i);
    }

    @Override
    public void render(BufferBuilder bufferBuilder, Entity entity, float f, float g, float h, float i, float j, float k) {
        float l = this.spriteRow / 32.0F;
        float m = l + 0.0624375F;
        float n = this.spriteColumn / 32.0F;
        float o = n + 0.0624375F;
        float p = 0.1F * this.size;
        if (this.sprite != null) {
            l = this.sprite.getUMin();
            m = this.sprite.getUMax();
            n = this.sprite.getVMin();
            o = this.sprite.getVMax();
        }

        float q = (float)(MathHelper.m_23874002(f, this.lastX, this.x) - lerpCameraX);
        float r = (float)(MathHelper.m_23874002(f, this.lastY, this.y) - lerpCameraY);
        float s = (float)(MathHelper.m_23874002(f, this.lastZ, this.z) - lerpCameraZ);
        int t = this.getLightColor(f);
        int u = t >> 16 & 65535;
        int v = t & 65535;
        Vec3d[] vec3ds = new Vec3d[]{
            new Vec3d(-g * p - j * p, -h * p, -i * p - k * p),
            new Vec3d(-g * p + j * p, h * p, -i * p + k * p),
            new Vec3d(g * p + j * p, h * p, i * p + k * p),
            new Vec3d(g * p - j * p, -h * p, i * p - k * p)
        };
        bufferBuilder.vertex(q + vec3ds[0].x, r + vec3ds[0].y, s + vec3ds[0].z)
            .texture(m, o)
            .color(this.red, this.green, this.blue, this.alpha)
            .texture(u, v)
            .nextVertex();
        bufferBuilder.vertex(q + vec3ds[1].x, r + vec3ds[1].y, s + vec3ds[1].z)
            .texture(m, n)
            .color(this.red, this.green, this.blue, this.alpha)
            .texture(u, v)
            .nextVertex();
        bufferBuilder.vertex(q + vec3ds[2].x, r + vec3ds[2].y, s + vec3ds[2].z)
            .texture(l, n)
            .color(this.red, this.green, this.blue, this.alpha)
            .texture(u, v)
            .nextVertex();
        bufferBuilder.vertex(q + vec3ds[3].x, r + vec3ds[3].y, s + vec3ds[3].z)
            .texture(l, o)
            .color(this.red, this.green, this.blue, this.alpha)
            .texture(u, v)
            .nextVertex();
    }

    @Override
    public void setTextureCoordinates(int i) {
        if (this.getAtlasType() != 0) {
            throw new RuntimeException("Invalid call to Particle.setMiscTex");
        }

        this.spriteRow = 2 * i % 16;
        this.spriteColumn = i / 16;
    }
}

