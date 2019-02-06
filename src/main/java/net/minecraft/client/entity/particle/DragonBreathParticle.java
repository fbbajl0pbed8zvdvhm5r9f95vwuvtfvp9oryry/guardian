package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_27478844;
import net.minecraft.unmapped.C_36462708;
import net.minecraft.unmapped.C_47379217;
import net.minecraft.unmapped.C_82176092;
import net.minecraft.unmapped.C_89347655;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class DragonBreathParticle extends C_36462708 {
    private boolean onGround;
    private final C_89347655 f_40002622;

    private DragonBreathParticle(World world, double d, double e, double f, double g, double h, double i, C_89347655 c_89347655) {
        super(world, d, e, f);
        this.velocityX = g;
        this.velocityY = h;
        this.velocityZ = i;
        this.red = MathHelper.nextFloat(this.random, 0.7176471F, 0.8745098F);
        this.green = MathHelper.nextFloat(this.random, 0.0F, 0.0F);
        this.blue = MathHelper.nextFloat(this.random, 0.8235294F, 0.9764706F);
        this.f_76916121 *= 0.75F;
        this.lifetime = (int)(20.0 / (this.random.nextFloat() * 0.8 + 0.2));
        this.onGround = false;
        this.hasPhysics = false;
        this.f_40002622 = c_89347655;
        this.m_74392424(c_89347655);
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.m_74392424(this.f_40002622);
            if (this.onGround) {
                this.velocityY = 0.0;
                this.onGround = true;
            }

            if (this.onGround) {
                this.velocityY += 0.002;
            }

            this.move(this.velocityX, this.velocityY, this.velocityZ);
            if (this.y == this.lastY) {
                this.velocityX *= 1.1;
                this.velocityZ *= 1.1;
            }

            this.velocityX *= 0.96F;
            this.velocityZ *= 0.96F;
            if (this.onGround) {
                this.velocityY *= 0.96F;
            }
        }
    }

    @Override
    public C_47379217 m_14529142() {
        return C_47379217.f_61215766;
    }

    @Override
    public float m_30958363(float f) {
        return this.f_76916121 * MathHelper.clamp((this.age + f) / this.lifetime * 32.0F, 0.0F, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_30017866;

        public Factory(C_82176092 c_82176092) {
            this.f_30017866 = c_82176092.m_25969236(C_27478844.f_67614674);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new DragonBreathParticle(world, d, e, f, g, h, i, this.f_30017866);
        }
    }
}

