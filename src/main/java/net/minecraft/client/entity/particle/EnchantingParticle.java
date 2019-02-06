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
public class EnchantingParticle extends C_36462708 {
    private final double startX;
    private final double startY;
    private final double startZ;

    private EnchantingParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f);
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
        this.f_76916121 = 0.1F * (this.random.nextFloat() * 0.5F + 0.2F);
        float j = this.random.nextFloat() * 0.6F + 0.4F;
        this.red = 0.9F * j;
        this.green = 0.9F * j;
        this.blue = j;
        this.hasPhysics = false;
        this.lifetime = (int)(Math.random() * 10.0) + 30;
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
            f = 1.0F - f;
            float g = 1.0F - f;
            g *= g;
            g *= g;
            this.x = this.startX + this.velocityX * f;
            this.y = this.startY + this.velocityY * f - g * 1.2F;
            this.z = this.startZ + this.velocityZ * f;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_84796503;

        public Factory(C_82176092 c_82176092) {
            this.f_84796503 = c_82176092.m_49994395(C_27478844.f_05184157);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            EnchantingParticle enchantingParticle = new EnchantingParticle(world, d, e, f, g, h, i);
            enchantingParticle.m_63049113(this.f_84796503);
            return enchantingParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class NautilusFactory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_39220368;

        public NautilusFactory(C_82176092 c_82176092) {
            this.f_39220368 = c_82176092.m_25969236(C_27478844.f_16905208);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            EnchantingParticle enchantingParticle = new EnchantingParticle(world, d, e, f, g, h, i);
            enchantingParticle.m_63049113(this.f_39220368);
            return enchantingParticle;
        }
    }
}

