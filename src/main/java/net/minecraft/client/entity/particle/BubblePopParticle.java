package net.minecraft.client.entity.particle;

import com.mojang.blaze3d.vertex.BufferBuilder;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BubblePopParticle extends Particle {
    protected BubblePopParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.red = 1.0F;
        this.green = 1.0F;
        this.blue = 1.0F;
        this.setTextureCoordinates(256);
        this.lifetime = 4;
        this.gravity = 0.008F;
        this.velocityX = g;
        this.velocityY = h;
        this.velocityZ = i;
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.velocityY = this.velocityY - this.gravity;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            int i = this.age * 5 / this.lifetime;
            if (i <= 4) {
                this.setTextureCoordinates(256 + i);
            }
        }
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

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        @Nullable
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new BubblePopParticle(world, d, e, f, g, h, i);
        }
    }
}

