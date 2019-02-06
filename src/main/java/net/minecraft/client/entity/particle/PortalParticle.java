package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_2206606;
import net.minecraft.unmapped.C_3465323;
import net.minecraft.unmapped.C_3535095;
import net.minecraft.unmapped.C_9201077;
import net.minecraft.unmapped.C_9875924;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class PortalParticle extends C_3465323 {
    private final double initialX;
    private final double initialY;
    private final double initialZ;

    private PortalParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f);
        this.velocityX = g;
        this.velocityY = h;
        this.velocityZ = i;
        this.x = d;
        this.y = e;
        this.z = f;
        this.initialX = this.x;
        this.initialY = this.y;
        this.initialZ = this.z;
        this.f_2472743 = 0.1F * (this.random.nextFloat() * 0.2F + 0.5F);
        float j = this.random.nextFloat() * 0.6F + 0.4F;
        this.red = j * 0.9F;
        this.green = j * 0.3F;
        this.blue = j;
        this.lifetime = (int)(Math.random() * 10.0) + 40;
    }

    @Override
    public C_2206606 m_7185001() {
        return C_2206606.f_2208636;
    }

    @Override
    public void move(double d, double e, double f) {
        this.setShape(this.getShape().moved(d, e, f));
        this.setPosFromShape();
    }

    @Override
    public float m_9721070(float f) {
        float g = (this.age + f) / this.lifetime;
        g = 1.0F - g;
        g *= g;
        g = 1.0F - g;
        return this.f_2472743 * g;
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
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            float f = (float)this.age / this.lifetime;
            float g = f;
            f = -f + f * f * 2.0F;
            f = 1.0F - f;
            this.x = this.initialX + this.velocityX * f;
            this.y = this.initialY + this.velocityY * f + (1.0F - g);
            this.z = this.initialZ + this.velocityZ * f;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_5958141;

        public Factory(C_9201077 c_9201077) {
            this.f_5958141 = c_9201077.register(C_3535095.f_7857434);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            PortalParticle portalParticle = new PortalParticle(world, d, e, f, g, h, i);
            portalParticle.m_2412347(this.f_5958141);
            return portalParticle;
        }
    }
}

