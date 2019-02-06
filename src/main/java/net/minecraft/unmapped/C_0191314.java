package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.particle.Particle;
import net.minecraft.client.entity.particle.ParticleFactory;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class C_0191314 extends C_3465323 {
    private C_0191314(World world, double d, double e, double f, double g, double h, double i, boolean bl) {
        super(world, d, e, f);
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
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ < this.lifetime && !(this.alpha <= 0.0F)) {
            this.velocityX = this.velocityX + this.random.nextFloat() / 5000.0F * (this.random.nextBoolean() ? 1 : -1);
            this.velocityZ = this.velocityZ + this.random.nextFloat() / 5000.0F * (this.random.nextBoolean() ? 1 : -1);
            this.velocityY = this.velocityY - this.gravity;
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            if (this.age >= this.lifetime - 60 && this.alpha > 0.01F) {
                this.alpha -= 0.015F;
            }
        } else {
            this.remove();
        }
    }

    @Override
    public C_2206606 m_7185001() {
        return C_2206606.f_0247475;
    }

    @Environment(EnvType.CLIENT)
    public static class C_4040728 extends C_0191314.C_5835686 {
        public C_4040728(C_9201077 c_9201077) {
            super(c_9201077);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            C_0191314 c_0191314 = new C_0191314(world, d, e, f, g, h, i, true);
            c_0191314.setAlpha(0.95F);
            c_0191314.m_2412347(this.f_4613150);
            return c_0191314;
        }
    }

    @Environment(EnvType.CLIENT)
    abstract static class C_5835686 implements ParticleFactory<SimpleParticleType> {
        protected final C_9875924 f_4613150;

        public C_5835686(C_9201077 c_9201077) {
            this.f_4613150 = c_9201077.register(C_3535095.f_3880475);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_6716143 extends C_0191314.C_5835686 {
        public C_6716143(C_9201077 c_9201077) {
            super(c_9201077);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            C_0191314 c_0191314 = new C_0191314(world, d, e, f, g, h, i, false);
            c_0191314.setAlpha(0.9F);
            c_0191314.m_2412347(this.f_4613150);
            return c_0191314;
        }
    }
}

