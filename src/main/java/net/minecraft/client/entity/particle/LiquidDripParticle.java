package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class LiquidDripParticle extends Particle {
    private Material material;
    private int leakTime;

    protected LiquidDripParticle(World var1, double var2, double var4, double var6, Material var8) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.velocityX = this.velocityY = this.velocityZ = 0.0;
        if (var8 == Material.WATER) {
            this.red = 0.0F;
            this.green = 0.0F;
            this.blue = 1.0F;
        } else {
            this.red = 1.0F;
            this.green = 0.0F;
            this.blue = 0.0F;
        }

        this.setTextureCoordinates(113);
        this.setSize(0.01F, 0.01F);
        this.gravity = 0.06F;
        this.material = var8;
        this.leakTime = 40;
        this.lifetime = (int)(64.0 / (Math.random() * 0.8 + 0.2));
        this.velocityX = this.velocityY = this.velocityZ = 0.0;
    }

    @Override
    public int getLightLevel(float var1) {
        return this.material == Material.WATER ? super.getLightLevel(var1) : 257;
    }

    @Override
    public float getBrightness(float var1) {
        return this.material == Material.WATER ? super.getBrightness(var1) : 1.0F;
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
                this.world.addParticle(ParticleType.WATER_SPLASH, this.x, this.y, this.z, 0.0, 0.0, 0.0);
            } else {
                this.setTextureCoordinates(114);
            }

            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }

        BlockPos var1 = new BlockPos(this);
        BlockState var2 = this.world.getBlockState(var1);
        Material var3 = var2.getBlock().getMaterial();
        if (var3.isLiquid() || var3.isSolid()) {
            double var4 = 0.0;
            if (var2.getBlock() instanceof LiquidBlock) {
                var4 = LiquidBlock.getHeightLoss((Integer)var2.get(LiquidBlock.LEVEL));
            }

            double var6 = MathHelper.floor(this.y) + 1 - var4;
            if (this.y < var6) {
                this.remove();
            }
        }
    }
}

