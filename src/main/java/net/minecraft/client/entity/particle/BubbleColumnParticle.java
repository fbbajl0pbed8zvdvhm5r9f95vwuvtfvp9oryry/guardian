package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BubbleColumnParticle extends Particle {
    protected BubbleColumnParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, g, h, i);
        this.red = 1.0F;
        this.green = 1.0F;
        this.blue = 1.0F;
        this.setTextureCoordinates(32);
        this.setShape(0.02F, 0.02F);
        this.size = this.size * (this.random.nextFloat() * 0.6F + 0.2F);
        this.velocityX = g * 0.2F + (Math.random() * 2.0 - 1.0) * 0.02F;
        this.velocityY = h * 0.2F + (Math.random() * 2.0 - 1.0) * 0.02F;
        this.velocityZ = i * 0.2F + (Math.random() * 2.0 - 1.0) * 0.02F;
        this.lifetime = (int)(40.0 / (Math.random() * 0.8 + 0.2));
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.velocityY += 0.005;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.velocityX *= 0.85F;
        this.velocityY *= 0.85F;
        this.velocityZ *= 0.85F;
        if (this.world.getBlockState(new BlockPos(this.x, this.y, this.z)).getFluidState().getFluid() != Fluids.EMPTY) {
            this.remove();
        }

        if (this.lifetime-- <= 0) {
            this.remove();
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new BubbleColumnParticle(world, d, e, f, g, h, i);
        }
    }
}

