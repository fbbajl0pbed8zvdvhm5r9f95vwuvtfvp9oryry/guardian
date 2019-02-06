package net.minecraft.client.entity.particle;

import com.google.common.collect.Lists;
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
public class ExplosionParticle extends C_3465323 {
    private final C_9875924 f_2864062;

    protected ExplosionParticle(World world, double d, double e, double f, double g, double h, double i, C_9875924 c_9875924) {
        super(world, d, e, f);
        this.f_2864062 = c_9875924;
        this.velocityX = g + (Math.random() * 2.0 - 1.0) * 0.05F;
        this.velocityY = h + (Math.random() * 2.0 - 1.0) * 0.05F;
        this.velocityZ = i + (Math.random() * 2.0 - 1.0) * 0.05F;
        float j = this.random.nextFloat() * 0.3F + 0.7F;
        this.red = j;
        this.green = j;
        this.blue = j;
        this.f_2472743 = 0.1F * (this.random.nextFloat() * this.random.nextFloat() * 6.0F + 1.0F);
        this.lifetime = (int)(16.0 / (this.random.nextFloat() * 0.8 + 0.2)) + 2;
        this.m_2443314(c_9875924);
    }

    @Override
    public C_2206606 m_7185001() {
        return C_2206606.f_2208636;
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.m_2443314(this.f_2864062);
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
        private final C_9875924 f_2608109;

        public Factory(C_9201077 c_9201077) {
            this.f_2608109 = c_9201077.register(Lists.reverse(C_3535095.f_7857434));
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new ExplosionParticle(world, d, e, f, g, h, i, this.f_2608109);
        }
    }
}

