package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_27478844;
import net.minecraft.unmapped.C_36462708;
import net.minecraft.unmapped.C_47379217;
import net.minecraft.unmapped.C_82176092;
import net.minecraft.unmapped.C_89347655;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class LavaParticle extends C_36462708 {
    private LavaParticle(World world, double d, double e, double f) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.velocityX *= 0.8F;
        this.velocityY *= 0.8F;
        this.velocityZ *= 0.8F;
        this.velocityY = this.random.nextFloat() * 0.4F + 0.05F;
        this.f_76916121 = this.f_76916121 * (this.random.nextFloat() * 2.0F + 0.2F);
        this.lifetime = (int)(16.0 / (Math.random() * 0.8 + 0.2));
    }

    @Override
    public C_47379217 m_14529142() {
        return C_47379217.f_61215766;
    }

    @Override
    public int getLightColor(float f) {
        int i = super.getLightColor(f);
        int j = 240;
        int k = i >> 16 & 0xFF;
        return 240 | k << 16;
    }

    @Override
    public float m_30958363(float f) {
        float g = (this.age + f) / this.lifetime;
        return this.f_76916121 * (1.0F - g * g);
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        float f = (float)this.age / this.lifetime;
        if (this.random.nextFloat() > f) {
            this.world.addParticle(ParticleTypes.SMOKE, this.x, this.y, this.z, this.velocityX, this.velocityY, this.velocityZ);
        }

        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.velocityY -= 0.03;
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.999F;
            this.velocityY *= 0.999F;
            this.velocityZ *= 0.999F;
            if (this.onGround) {
                this.velocityX *= 0.7F;
                this.velocityZ *= 0.7F;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_88794022;

        public Factory(C_82176092 c_82176092) {
            this.f_88794022 = c_82176092.m_49994395(C_27478844.f_25264479);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            LavaParticle lavaParticle = new LavaParticle(world, d, e, f);
            lavaParticle.m_63049113(this.f_88794022);
            return lavaParticle;
        }
    }
}

