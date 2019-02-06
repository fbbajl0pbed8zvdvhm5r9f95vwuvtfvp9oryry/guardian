package net.minecraft.client.entity.particle;

import com.google.common.collect.Lists;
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
public class ExplosionParticle extends C_36462708 {
    private final C_89347655 f_44007566;

    protected ExplosionParticle(World world, double d, double e, double f, double g, double h, double i, C_89347655 c_89347655) {
        super(world, d, e, f);
        this.f_44007566 = c_89347655;
        this.velocityX = g + (Math.random() * 2.0 - 1.0) * 0.05F;
        this.velocityY = h + (Math.random() * 2.0 - 1.0) * 0.05F;
        this.velocityZ = i + (Math.random() * 2.0 - 1.0) * 0.05F;
        float j = this.random.nextFloat() * 0.3F + 0.7F;
        this.red = j;
        this.green = j;
        this.blue = j;
        this.f_76916121 = 0.1F * (this.random.nextFloat() * this.random.nextFloat() * 6.0F + 1.0F);
        this.lifetime = (int)(16.0 / (this.random.nextFloat() * 0.8 + 0.2)) + 2;
        this.m_74392424(c_89347655);
    }

    @Override
    public C_47379217 m_14529142() {
        return C_47379217.f_61215766;
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.m_74392424(this.f_44007566);
            this.velocityY += 0.004;
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.9F;
            this.velocityY *= 0.9F;
            this.velocityZ *= 0.9F;
            if (this.onGround) {
                this.velocityX *= 0.7F;
                this.velocityZ *= 0.7F;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_19841771;

        public Factory(C_82176092 c_82176092) {
            this.f_19841771 = c_82176092.m_25969236(Lists.reverse(C_27478844.f_43546992));
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new ExplosionParticle(world, d, e, f, g, h, i, this.f_19841771);
        }
    }
}

