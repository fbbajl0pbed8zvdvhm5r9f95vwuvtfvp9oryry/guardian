package net.minecraft.client.entity.particle;

import com.google.common.collect.Lists;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_27478844;
import net.minecraft.unmapped.C_36462708;
import net.minecraft.unmapped.C_47379217;
import net.minecraft.unmapped.C_82176092;
import net.minecraft.unmapped.C_89347655;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class CloudParticle extends C_36462708 {
    private final C_89347655 f_31127713;

    private CloudParticle(World world, double d, double e, double f, double g, double h, double i, C_89347655 c_89347655) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.f_31127713 = c_89347655;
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
        this.f_76916121 *= 1.875F;
        int l = (int)(8.0 / (Math.random() * 0.8 + 0.3));
        this.lifetime = (int)Math.max(l * 2.5F, 1.0F);
        this.hasPhysics = false;
        this.m_74392424(c_89347655);
    }

    @Override
    public C_47379217 m_14529142() {
        return C_47379217.f_61215766;
    }

    @Override
    public float m_30958363(float f) {
        return this.f_76916121 * MathHelper.clamp((this.age + f) / this.lifetime * 32.0F, 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.m_74392424(this.f_31127713);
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
    public static class C_76890541 implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_21190444;

        public C_76890541(C_82176092 c_82176092) {
            this.f_21190444 = c_82176092.m_25969236(Lists.reverse(C_27478844.f_43546992));
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            Particle particle = new CloudParticle(world, d, e, f, g, h, i, this.f_21190444);
            particle.setColor(200.0F, 50.0F, 120.0F);
            particle.setAlpha(0.4F);
            return particle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_85931303;

        public Factory(C_82176092 c_82176092) {
            this.f_85931303 = c_82176092.m_25969236(Lists.reverse(C_27478844.f_43546992));
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new CloudParticle(world, d, e, f, g, h, i, this.f_85931303);
        }
    }
}

