package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_2206606;
import net.minecraft.unmapped.C_3465323;
import net.minecraft.unmapped.C_3535095;
import net.minecraft.unmapped.C_9201077;
import net.minecraft.unmapped.C_9875924;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class WaterCurrentDownParticle extends C_3465323 {
    private float angle;

    private WaterCurrentDownParticle(World world, double d, double e, double f) {
        super(world, d, e, f);
        this.lifetime = (int)(Math.random() * 60.0) + 30;
        this.hasPhysics = false;
        this.velocityX = 0.0;
        this.velocityY = -0.05;
        this.velocityZ = 0.0;
        this.setShape(0.02F, 0.02F);
        this.f_2472743 = this.f_2472743 * (this.random.nextFloat() * 0.6F + 0.2F);
        this.gravity = 0.002F;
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
        private final C_9875924 f_7045968;

        public Factory(C_9201077 c_9201077) {
            this.f_7045968 = c_9201077.m_6444482(C_3535095.f_8010853);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            WaterCurrentDownParticle waterCurrentDownParticle = new WaterCurrentDownParticle(world, d, e, f);
            waterCurrentDownParticle.m_2412347(this.f_7045968);
            return waterCurrentDownParticle;
        }
    }
}

