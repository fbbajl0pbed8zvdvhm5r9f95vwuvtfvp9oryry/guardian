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
public class LargeExplosionParticle extends C_3465323 {
    private final C_9875924 f_7051342;

    private LargeExplosionParticle(World world, double d, double e, double f, double g, C_9875924 c_9875924) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.lifetime = 6 + this.random.nextInt(4);
        float h = this.random.nextFloat() * 0.6F + 0.4F;
        this.red = h;
        this.green = h;
        this.blue = h;
        this.f_2472743 = 2.0F * (1.0F - (float)g * 0.5F);
        this.f_7051342 = c_9875924;
        this.m_2443314(c_9875924);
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
            this.m_2443314(this.f_7051342);
        }
    }

    @Override
    public C_2206606 m_7185001() {
        return C_2206606.f_4999733;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_0906561;

        public Factory(C_9201077 c_9201077) {
            this.f_0906561 = c_9201077.register(C_3535095.f_7641119);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new LargeExplosionParticle(world, d, e, f, g, this.f_0906561);
        }
    }
}

