package net.minecraft.client.entity.particle;

import com.google.common.collect.Lists;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_2206606;
import net.minecraft.unmapped.C_3465323;
import net.minecraft.unmapped.C_3535095;
import net.minecraft.unmapped.C_9201077;
import net.minecraft.unmapped.C_9875924;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class CloudParticle extends C_3465323 {
    private final C_9875924 f_9146451;

    private CloudParticle(World world, double d, double e, double f, double g, double h, double i, C_9875924 c_9875924) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.f_9146451 = c_9875924;
        float j = 2.5F;
        this.velocityX *= 0.1F;
        this.velocityY *= 0.1F;
        this.velocityZ *= 0.1F;
        this.velocityX += g;
        this.velocityY += h;
        this.velocityZ += i;
        float k = 1.0F - (float)(Math.random() * 0.3F);
        this.red = k;
        this.green = k;
        this.blue = k;
        this.f_2472743 *= 1.875F;
        int l = (int)(8.0 / (Math.random() * 0.8 + 0.3));
        this.lifetime = (int)Math.max(l * 2.5F, 1.0F);
        this.hasPhysics = false;
        this.m_2443314(c_9875924);
    }

    @Override
    public C_2206606 m_7185001() {
        return C_2206606.f_2208636;
    }

    @Override
    public float m_9721070(float f) {
        return this.f_2472743 * MathHelper.clamp((this.age + f) / this.lifetime * 32.0F, 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.m_2443314(this.f_9146451);
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.96F;
            this.velocityY *= 0.96F;
            this.velocityZ *= 0.96F;
            PlayerEntity playerEntity = this.world.getNearestPlayer(this.x, this.y, this.z, 2.0, false);
            if (playerEntity != null) {
                Box box = playerEntity.getShape();
                if (this.y > box.minY) {
                    this.y = this.y + (box.minY - this.y) * 0.2;
                    this.velocityY = this.velocityY + (playerEntity.velocityY - this.velocityY) * 0.2;
                    this.setPos(this.x, this.y, this.z);
                }
            }

            if (this.onGround) {
                this.velocityX *= 0.7F;
                this.velocityZ *= 0.7F;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_5388741 implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_1164676;

        public C_5388741(C_9201077 c_9201077) {
            this.f_1164676 = c_9201077.register(Lists.reverse(C_3535095.f_7857434));
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            Particle particle = new CloudParticle(world, d, e, f, g, h, i, this.f_1164676);
            particle.setColor(200.0F, 50.0F, 120.0F);
            particle.setAlpha(0.4F);
            return particle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_9811838;

        public Factory(C_9201077 c_9201077) {
            this.f_9811838 = c_9201077.register(Lists.reverse(C_3535095.f_7857434));
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new CloudParticle(world, d, e, f, g, h, i, this.f_9811838);
        }
    }
}

