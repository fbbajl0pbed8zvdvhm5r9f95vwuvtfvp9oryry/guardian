package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_27478844;
import net.minecraft.unmapped.C_36462708;
import net.minecraft.unmapped.C_47379217;
import net.minecraft.unmapped.C_82176092;
import net.minecraft.unmapped.C_89347655;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class PortalParticle extends C_36462708 {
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
        this.f_76916121 = 0.1F * (this.random.nextFloat() * 0.2F + 0.5F);
        float j = this.random.nextFloat() * 0.6F + 0.4F;
        this.red = j * 0.9F;
        this.green = j * 0.3F;
        this.blue = j;
        this.lifetime = (int)(Math.random() * 10.0) + 40;
    }

    @Override
    public C_47379217 m_14529142() {
        return C_47379217.f_61215766;
    }

    @Override
    public void move(double d, double e, double f) {
        this.setShape(this.getShape().moved(d, e, f));
        this.setPosFromShape();
    }

    @Override
    public float m_30958363(float f) {
        float g = (this.age + f) / this.lifetime;
        g = 1.0F - g;
        g *= g;
        g = 1.0F - g;
        return this.f_76916121 * g;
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
        private final C_89347655 f_20916453;

        public Factory(C_82176092 c_82176092) {
            this.f_20916453 = c_82176092.m_25969236(C_27478844.f_43546992);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            PortalParticle portalParticle = new PortalParticle(world, d, e, f, g, h, i);
            portalParticle.m_63049113(this.f_20916453);
            return portalParticle;
        }
    }
}

