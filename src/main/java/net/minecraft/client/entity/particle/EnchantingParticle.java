package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class EnchantingParticle extends Particle {
    private float baseScale;
    private double startX;
    private double startY;
    private double startZ;

    protected EnchantingParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, var8, var10, var12);
        this.velocityX = var8;
        this.velocityY = var10;
        this.velocityZ = var12;
        this.startX = var2;
        this.startY = var4;
        this.startZ = var6;
        this.x = this.lastX = var2 + var8;
        this.y = this.lastY = var4 + var10;
        this.z = this.lastZ = var6 + var12;
        float var14 = this.random.nextFloat() * 0.6F + 0.4F;
        this.baseScale = this.size = this.random.nextFloat() * 0.5F + 0.2F;
        this.red = this.green = this.blue = 1.0F * var14;
        this.green *= 0.9F;
        this.red *= 0.9F;
        this.lifetime = (int)(Math.random() * 10.0) + 30;
        this.noClip = true;
        this.setTextureCoordinates((int)(Math.random() * 26.0 + 1.0 + 224.0));
    }

    @Override
    public int getLightLevel(float var1) {
        int var2 = super.getLightLevel(var1);
        float var3 = (float)this.age / this.lifetime;
        var3 *= var3;
        var3 *= var3;
        int var4 = var2 & 0xFF;
        int var5 = var2 >> 16 & 0xFF;
        var5 += (int)(var3 * 15.0F * 16.0F);
        if (var5 > 240) {
            var5 = 240;
        }

        return var4 | var5 << 16;
    }

    @Override
    public float getBrightness(float var1) {
        float var2 = super.getBrightness(var1);
        float var3 = (float)this.age / this.lifetime;
        var3 *= var3;
        var3 *= var3;
        return var2 * (1.0F - var3) + var3;
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        float var1 = (float)this.age / this.lifetime;
        var1 = 1.0F - var1;
        float var2 = 1.0F - var1;
        var2 *= var2;
        var2 *= var2;
        this.x = this.startX + this.velocityX * var1;
        this.y = this.startY + this.velocityY * var1 - var2 * 1.2F;
        this.z = this.startZ + this.velocityZ * var1;
        if (this.age++ >= this.lifetime) {
            this.remove();
        }
    }
}

