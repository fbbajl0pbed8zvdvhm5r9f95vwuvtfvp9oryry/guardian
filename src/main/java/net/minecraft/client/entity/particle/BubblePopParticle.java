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
public class BubblePopParticle extends C_3465323 {
    private final C_9875924 f_5952398;

    private BubblePopParticle(World world, double d, double e, double f, double g, double h, double i, C_9875924 c_9875924) {
        super(world, d, e, f);
        this.f_5952398 = c_9875924;
        this.lifetime = 4;
        this.gravity = 0.008F;
        this.velocityX = g;
        this.velocityY = h;
        this.velocityZ = i;
        this.m_2443314(c_9875924);
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.velocityY = this.velocityY - this.gravity;
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.m_2443314(this.f_5952398);
        }
    }

    @Override
    public C_2206606 m_7185001() {
        return C_2206606.f_2208636;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_8703053;

        public Factory(C_9201077 c_9201077) {
            this.f_8703053 = c_9201077.register(C_3535095.f_8355617);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new BubblePopParticle(world, d, e, f, g, h, i, this.f_8703053);
        }
    }
}

