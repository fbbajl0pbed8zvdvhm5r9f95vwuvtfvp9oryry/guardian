package net.minecraft.client.entity.particle;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class WaterCurrentDownParticle extends Particle {
    float angle;

    protected WaterCurrentDownParticle(World world, double d, double e, double f) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.setTextureCoordinates(32);
        this.lifetime = (int)(Math.random() * 60.0) + 30;
        this.hasPhysics = false;
        this.velocityX = 0.0;
        this.velocityY = -0.05;
        this.velocityZ = 0.0;
        this.setShape(0.02F, 0.02F);
        this.size = this.size * (this.random.nextFloat() * 0.6F + 0.2F);
        this.gravity = 0.002F;
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        float f = 0.6F;
        this.velocityX = this.velocityX + 0.6F * MathHelper.cos(this.angle);
        this.velocityZ = this.velocityZ + 0.6F * MathHelper.sin(this.angle);
        this.velocityX *= 0.07;
        this.velocityZ *= 0.07;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        if (this.world.getBlockState(new BlockPos(this.x, this.y, this.z)).getFluidState().getFluid() != Fluids.EMPTY) {
            this.remove();
        }

        if (this.age++ >= this.lifetime || this.onGround) {
            this.remove();
        }

        this.angle = (float)(this.angle + 0.08);
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        @Nullable
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new WaterCurrentDownParticle(world, d, e, f);
        }
    }
}

