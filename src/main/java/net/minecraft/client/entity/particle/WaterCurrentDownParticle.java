package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_27478844;
import net.minecraft.unmapped.C_36462708;
import net.minecraft.unmapped.C_47379217;
import net.minecraft.unmapped.C_82176092;
import net.minecraft.unmapped.C_89347655;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class WaterCurrentDownParticle extends C_36462708 {
    private float angle;

    private WaterCurrentDownParticle(World world, double d, double e, double f) {
        super(world, d, e, f);
        this.lifetime = (int)(Math.random() * 60.0) + 30;
        this.hasPhysics = false;
        this.velocityX = 0.0;
        this.velocityY = -0.05;
        this.velocityZ = 0.0;
        this.setShape(0.02F, 0.02F);
        this.f_76916121 = this.f_76916121 * (this.random.nextFloat() * 0.6F + 0.2F);
        this.gravity = 0.002F;
    }

    @Override
    public C_47379217 m_14529142() {
        return C_47379217.f_61215766;
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            float f = 0.6F;
            this.velocityX = this.velocityX + 0.6F * MathHelper.cos(this.angle);
            this.velocityZ = this.velocityZ + 0.6F * MathHelper.sin(this.angle);
            this.velocityX *= 0.07;
            this.velocityZ *= 0.07;
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            if (!this.world.getFluidState(new BlockPos(this.x, this.y, this.z)).is(FluidTags.WATER) || this.onGround) {
                this.remove();
            }

            this.angle = (float)(this.angle + 0.08);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_54778590;

        public Factory(C_82176092 c_82176092) {
            this.f_54778590 = c_82176092.m_49994395(C_27478844.f_18295686);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            WaterCurrentDownParticle waterCurrentDownParticle = new WaterCurrentDownParticle(world, d, e, f);
            waterCurrentDownParticle.m_63049113(this.f_54778590);
            return waterCurrentDownParticle;
        }
    }
}

