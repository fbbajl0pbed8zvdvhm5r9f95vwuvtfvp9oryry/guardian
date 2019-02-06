package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.particle.Particle;
import net.minecraft.client.entity.particle.ParticleFactory;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class C_13134743 extends C_36462708 {
    private C_13134743(World world, double d, double e, double f, double g, double h, double i, boolean bl) {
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
    public C_47379217 m_14529142() {
        return C_47379217.f_98102352;
    }

    @Environment(EnvType.CLIENT)
    public static class C_53270990 extends C_13134743.C_88538034 {
        public C_53270990(C_82176092 c_82176092) {
            super(c_82176092);
        }

        public Particle m_82977882(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            C_13134743 c_13134743 = new C_13134743(world, d, e, f, g, h, i, true);
            c_13134743.setAlpha(0.95F);
            c_13134743.m_63049113(this.f_77045913);
            return c_13134743;
        }
    }

    @Environment(EnvType.CLIENT)
    abstract static class C_88538034 implements ParticleFactory<SimpleParticleType> {
        protected final C_89347655 f_77045913;

        public C_88538034(C_82176092 c_82176092) {
            this.f_77045913 = c_82176092.m_25969236(C_27478844.f_63616885);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_95757717 extends C_13134743.C_88538034 {
        public C_95757717(C_82176092 c_82176092) {
            super(c_82176092);
        }

        public Particle m_05408751(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            C_13134743 c_13134743 = new C_13134743(world, d, e, f, g, h, i, false);
            c_13134743.setAlpha(0.9F);
            c_13134743.m_63049113(this.f_77045913);
            return c_13134743;
        }
    }
}

