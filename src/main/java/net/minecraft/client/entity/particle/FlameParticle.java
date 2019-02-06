package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_27478844;
import net.minecraft.unmapped.C_36462708;
import net.minecraft.unmapped.C_47379217;
import net.minecraft.unmapped.C_82176092;
import net.minecraft.unmapped.C_89347655;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class FlameParticle extends C_36462708 {
    private FlameParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, g, h, i);
        this.velocityX = this.velocityX * 0.01F + g;
        this.velocityY = this.velocityY * 0.01F + h;
        this.velocityZ = this.velocityZ * 0.01F + i;
        this.x = this.x + (this.random.nextFloat() - this.random.nextFloat()) * 0.05F;
        this.y = this.y + (this.random.nextFloat() - this.random.nextFloat()) * 0.05F;
        this.z = this.z + (this.random.nextFloat() - this.random.nextFloat()) * 0.05F;
        this.lifetime = (int)(8.0 / (Math.random() * 0.8 + 0.2)) + 4;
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
        return this.f_76916121 * (1.0F - g * g * 0.5F);
    }

    @Override
    public int getLightColor(float f) {
        float g = (this.age + f) / this.lifetime;
        g = MathHelper.clamp(g, 0.0F, 1.0F);
        int i = super.getLightColor(f);
        int j = i & 0xFF;
        int k = i >> 16 & 0xFF;
        j += (int)(g * 15.0F * 16.0F);
        if (j > 240) {
            j = 240;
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
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.96F;
            this.velocityY *= 0.96F;
            this.velocityZ *= 0.96F;
            if (this.onGround) {
                this.velocityX *= 0.7F;
                this.velocityZ *= 0.7F;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_10706757;

        public Factory(C_82176092 c_82176092) {
            this.f_10706757 = c_82176092.m_49994395(C_27478844.f_88325216);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            FlameParticle flameParticle = new FlameParticle(world, d, e, f, g, h, i);
            flameParticle.m_63049113(this.f_10706757);
            return flameParticle;
        }
    }
}

