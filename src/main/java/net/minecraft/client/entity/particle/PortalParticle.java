package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class PortalParticle extends Particle {
    private final float initialSize;
    private final double initialX;
    private final double initialY;
    private final double initialZ;

    protected PortalParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, g, h, i);
        this.velocityX = g;
        this.velocityY = h;
        this.velocityZ = i;
        this.x = d;
        this.y = e;
        this.z = f;
        this.initialX = this.x;
        this.initialY = this.y;
        this.initialZ = this.z;
        float j = this.random.nextFloat() * 0.6F + 0.4F;
        this.size = this.random.nextFloat() * 0.2F + 0.5F;
        this.initialSize = this.size;
        this.red = j * 0.9F;
        this.green = j * 0.3F;
        this.blue = j;
        this.lifetime = (int)(Math.random() * 10.0) + 40;
        this.setTextureCoordinates((int)(Math.random() * 8.0));
    }

    @Override
    public void move(double d, double e, double f) {
        this.setShape(this.getShape().moved(d, e, f));
        this.setPosFromShape();
    }

    @Override
    public void render(BufferBuilder bufferBuilder, Entity entity, float f, float g, float h, float i, float j, float k) {
        float l = (this.age + f) / this.lifetime;
        l = 1.0F - l;
        l *= l;
        l = 1.0F - l;
        this.size = this.initialSize * l;
        super.render(bufferBuilder, entity, f, g, h, i, j, k);
    }

    @Override
    public int getLightColor(float f) {
        int i = super.getLightColor(f);
        float g = (float)this.age / this.lifetime;
        g *= g;
        g *= g;
        int j = i & 0xFF;
        int k = i >> 16 & 0xFF;
        k += (int)(g * 15.0F * 16.0F);
        if (k > 240) {
            k = 240;
        }

        return j | k << 16;
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        float f = (float)this.age / this.lifetime;
        float g = f;
        f = -f + f * f * 2.0F;
        f = 1.0F - f;
        this.x = this.initialX + this.velocityX * f;
        this.y = this.initialY + this.velocityY * f + (1.0F - g);
        this.z = this.initialZ + this.velocityZ * f;
        if (this.age++ >= this.lifetime) {
            this.remove();
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new PortalParticle(world, d, e, f, g, h, i);
        }
    }
}

