package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.particle.Particle;
import net.minecraft.client.entity.particle.ParticleFactory;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class C_13134743 extends C_49686641 {
    private C_13134743(World world, double d, double e, double f, double g, double h, double i, boolean bl) {
        super(world, d, e, f, g, h, i);
        this.red = 1.0F;
        this.green = 1.0F;
        this.blue = 1.0F;
        this.multiplySize(3.0F);
        this.setShape(0.25F, 0.25F);
        if (bl) {
            this.lifetime = this.random.nextInt(50) + 280;
        } else {
            this.lifetime = this.random.nextInt(50) + 80;
        }

        this.gravity = 3.0E-6F;
        this.velocityX = g;
        this.velocityY = h + this.random.nextFloat() / 500.0F;
        this.velocityZ = i;
        this.setTextureCoordinates(304 + this.random.nextInt(10));
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.velocityX = this.velocityX + this.random.nextFloat() / 5000.0F * (this.random.nextBoolean() ? 1 : -1);
        this.velocityZ = this.velocityZ + this.random.nextFloat() / 5000.0F * (this.random.nextBoolean() ? 1 : -1);
        this.velocityY = this.velocityY - this.gravity;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        if (this.age++ < this.lifetime && !(this.alpha <= 0.0F)) {
            if (this.age >= this.lifetime - 60 && this.alpha > 0.01F) {
                this.alpha -= 0.015F;
            }
        } else {
            this.remove();
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_53270990 implements ParticleFactory<SimpleParticleType> {
        public Particle m_82977882(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            Particle particle = new C_13134743(world, d, e, f, g, h, i, true);
            particle.setAlpha(0.95F);
            return particle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_95757717 implements ParticleFactory<SimpleParticleType> {
        public Particle m_05408751(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            Particle particle = new C_13134743(world, d, e, f, g, h, i, false);
            particle.setAlpha(0.9F);
            return particle;
        }
    }
}

