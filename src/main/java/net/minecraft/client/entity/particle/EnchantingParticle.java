package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class EnchantingParticle extends Particle {
    private final double startX;
    private final double startY;
    private final double startZ;

    protected EnchantingParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, g, h, i);
        this.velocityX = g;
        this.velocityY = h;
        this.velocityZ = i;
        this.startX = d;
        this.startY = e;
        this.startZ = f;
        this.lastX = d + g;
        this.lastY = e + h;
        this.lastZ = f + i;
        this.x = this.lastX;
        this.y = this.lastY;
        this.z = this.lastZ;
        float j = this.random.nextFloat() * 0.6F + 0.4F;
        this.size = this.random.nextFloat() * 0.5F + 0.2F;
        this.red = 0.9F * j;
        this.green = 0.9F * j;
        this.blue = j;
        this.hasPhysics = false;
        this.lifetime = (int)(Math.random() * 10.0) + 30;
        this.setTextureCoordinates((int)(Math.random() * 26.0 + 1.0 + 224.0));
    }

    @Override
    public void move(double d, double e, double f) {
        this.setShape(this.getShape().moved(d, e, f));
        this.setPosFromShape();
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
        f = 1.0F - f;
        float g = 1.0F - f;
        g *= g;
        g *= g;
        this.x = this.startX + this.velocityX * f;
        this.y = this.startY + this.velocityY * f - g * 1.2F;
        this.z = this.startZ + this.velocityZ * f;
        if (this.age++ >= this.lifetime) {
            this.remove();
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new EnchantingParticle(world, d, e, f, g, h, i);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class NautilusFactory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            EnchantingParticle enchantingParticle = new EnchantingParticle(world, d, e, f, g, h, i);
            enchantingParticle.setTextureCoordinates(208);
            return enchantingParticle;
        }
    }
}

