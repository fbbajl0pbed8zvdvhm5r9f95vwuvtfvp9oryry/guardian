package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class RainSplashParticle extends Particle {
    protected RainSplashParticle(World world, double d, double e, double f) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.velocityX *= 0.3F;
        this.velocityY = Math.random() * 0.2F + 0.1F;
        this.velocityZ *= 0.3F;
        this.red = 1.0F;
        this.green = 1.0F;
        this.blue = 1.0F;
        this.setTextureCoordinates(19 + this.random.nextInt(4));
        this.setShape(0.01F, 0.01F);
        this.gravity = 0.06F;
        this.lifetime = (int)(8.0 / (Math.random() * 0.8 + 0.2));
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.velocityY = this.velocityY - this.gravity;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.velocityX *= 0.98F;
        this.velocityY *= 0.98F;
        this.velocityZ *= 0.98F;
        if (this.lifetime-- <= 0) {
            this.remove();
        }

        if (this.onGround) {
            if (Math.random() < 0.5) {
                this.remove();
            }

            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }

        BlockPos blockPos = new BlockPos(this.x, this.y, this.z);
        BlockState blockState = this.world.getBlockState(blockPos);
        Material material = blockState.getMaterial();
        FluidState fluidState = this.world.getFluidState(blockPos);
        if (!fluidState.isEmpty() || material.isSolid()) {
            double d;
            if (fluidState.getHeight() > 0.0F) {
                d = fluidState.getHeight();
            } else {
                d = blockState.getCollisionShape(this.world, blockPos)
                    .getEndingCoord(Direction.Axis.Y, this.x - Math.floor(this.x), this.z - Math.floor(this.z));
            }

            double f = MathHelper.floor(this.y) + d;
            if (this.y < f) {
                this.remove();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new RainSplashParticle(world, d, e, f);
        }
    }
}

