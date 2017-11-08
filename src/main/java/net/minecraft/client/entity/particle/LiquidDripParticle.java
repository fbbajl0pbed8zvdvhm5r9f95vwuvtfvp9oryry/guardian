package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class LiquidDripParticle extends Particle {
    private final Material material;
    private int leakTime;

    protected LiquidDripParticle(World world, double d, double e, double f, Material material) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        if (material == Material.WATER) {
            this.red = 0.0F;
            this.green = 0.0F;
            this.blue = 1.0F;
        } else {
            this.red = 1.0F;
            this.green = 0.0F;
            this.blue = 0.0F;
        }

        this.setTextureCoordinates(113);
        this.setShape(0.01F, 0.01F);
        this.gravity = 0.06F;
        this.material = material;
        this.leakTime = 40;
        this.lifetime = (int)(64.0 / (Math.random() * 0.8 + 0.2));
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
    }

    @Override
    public int getLightColor(float f) {
        return this.material == Material.WATER ? super.getLightColor(f) : 257;
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.material == Material.WATER) {
            this.red = 0.2F;
            this.green = 0.3F;
            this.blue = 1.0F;
        } else {
            this.red = 1.0F;
            this.green = 16.0F / (40 - this.leakTime + 16);
            this.blue = 4.0F / (40 - this.leakTime + 8);
        }

        this.velocityY = this.velocityY - this.gravity;
        if (this.leakTime-- > 0) {
            this.velocityX *= 0.02;
            this.velocityY *= 0.02;
            this.velocityZ *= 0.02;
            this.setTextureCoordinates(113);
        } else {
            this.setTextureCoordinates(112);
        }

        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.velocityX *= 0.98F;
        this.velocityY *= 0.98F;
        this.velocityZ *= 0.98F;
        if (this.lifetime-- <= 0) {
            this.remove();
        }

        if (this.onGround) {
            if (this.material == Material.WATER) {
                this.remove();
                this.world.addParticle(ParticleTypes.SPLASH, this.x, this.y, this.z, 0.0, 0.0, 0.0);
            } else {
                this.setTextureCoordinates(114);
            }

            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }

        BlockPos blockPos = new BlockPos(this.x, this.y, this.z);
        BlockState blockState = this.world.getBlockState(blockPos);
        Material material = blockState.getMaterial();
        if (material.isLiquid() || material.isSolid()) {
            double d = 0.0;
            if (blockState.getBlock() instanceof LiquidBlock) {
                d = LiquidBlock.getHeightLoss(blockState.get(LiquidBlock.LEVEL));
            }

            double e = MathHelper.floor(this.y) + 1 - d;
            if (this.y < e) {
                this.remove();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class LavaFactory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new LiquidDripParticle(world, d, e, f, Material.LAVA);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class WaterFactory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new LiquidDripParticle(world, d, e, f, Material.WATER);
        }
    }
}

