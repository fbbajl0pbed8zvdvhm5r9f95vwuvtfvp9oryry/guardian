package net.minecraft.client.entity.particle;

import com.google.common.collect.Lists;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_3535095;
import net.minecraft.unmapped.C_9201077;
import net.minecraft.unmapped.C_9875924;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class SquidInkParticle extends AnimatedParticle {
    private SquidInkParticle(World world, double d, double e, double f, double g, double h, double i, C_9875924 c_9875924) {
        super(world, d, e, f, c_9875924, 0.0F);
        this.f_2472743 = 0.5F;
        this.setAlpha(1.0F);
        this.setColor(0.0F, 0.0F, 0.0F);
        this.lifetime = (int)(this.f_2472743 * 12.0F / (Math.random() * 0.8F + 0.2F));
        this.m_2443314(c_9875924);
        this.hasPhysics = false;
        this.velocityX = g;
        this.velocityY = h;
        this.velocityZ = i;
        this.setFriction(0.0F);
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.m_2443314(this.f_5919408);
            if (this.age > this.lifetime / 2) {
                this.setAlpha(1.0F - ((float)this.age - this.lifetime / 2) / this.lifetime);
            }

            this.move(this.velocityX, this.velocityY, this.velocityZ);
            if (this.world.getBlockState(new BlockPos(this.x, this.y, this.z)).isAir()) {
                this.velocityY -= 0.008F;
            }

            this.velocityX *= 0.92F;
            this.velocityY *= 0.92F;
            this.velocityZ *= 0.92F;
            if (this.onGround) {
                this.velocityX *= 0.7F;
                this.velocityZ *= 0.7F;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_1836885;

        public Factory(C_9201077 c_9201077) {
            this.f_1836885 = c_9201077.register(Lists.reverse(C_3535095.f_7857434));
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new SquidInkParticle(world, d, e, f, g, h, i, this.f_1836885);
        }
    }
}

