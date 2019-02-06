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
public class LargeExplosionParticle extends C_36462708 {
    private final C_89347655 f_43231166;

    private LargeExplosionParticle(World world, double d, double e, double f, double g, C_89347655 c_89347655) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.lifetime = 6 + this.random.nextInt(4);
        float h = this.random.nextFloat() * 0.6F + 0.4F;
        this.red = h;
        this.green = h;
        this.blue = h;
        this.f_76916121 = 2.0F * (1.0F - (float)g * 0.5F);
        this.f_43231166 = c_89347655;
        this.m_74392424(c_89347655);
    }

    @Override
    public int getLightColor(float f) {
        return 15728880;
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.m_74392424(this.f_43231166);
        }
    }

    @Override
    public C_47379217 m_14529142() {
        return C_47379217.f_99474980;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_55306280;

        public Factory(C_82176092 c_82176092) {
            this.f_55306280 = c_82176092.m_25969236(C_27478844.f_42107416);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new LargeExplosionParticle(world, d, e, f, g, this.f_55306280);
        }
    }
}

