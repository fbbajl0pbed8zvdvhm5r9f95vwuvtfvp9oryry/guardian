package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class WaterBubbleParticle extends Particle {
    public WaterBubbleParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, var8, var10, var12);
        this.red = 1.0F;
        this.green = 1.0F;
        this.blue = 1.0F;
        this.setTextureCoordinates(32);
        this.setSize(0.02F, 0.02F);
        this.size = this.size * (this.random.nextFloat() * 0.6F + 0.2F);
        this.velocityX = var8 * 0.2F + (float)(Math.random() * 2.0 - 1.0) * 0.02F;
        this.velocityY = var10 * 0.2F + (float)(Math.random() * 2.0 - 1.0) * 0.02F;
        this.velocityZ = var12 * 0.2F + (float)(Math.random() * 2.0 - 1.0) * 0.02F;
        this.lifetime = (int)(8.0 / (Math.random() * 0.8 + 0.2));
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.velocityY += 0.002;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.velocityX *= 0.85F;
        this.velocityY *= 0.85F;
        this.velocityZ *= 0.85F;
        if (this.world.getBlock(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z)).getMaterial() != Material.WATER) {
            this.remove();
        }

        if (this.lifetime-- <= 0) {
            this.remove();
        }
    }
}

