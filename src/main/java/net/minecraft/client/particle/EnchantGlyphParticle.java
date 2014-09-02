package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class EnchantGlyphParticle extends Particle {
    private float field_1703;
    private double startX;
    private double startY;
    private double startZ;

    protected EnchantGlyphParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, var8, var10, var12);
        this.velocityX = var8;
        this.velocityY = var10;
        this.velocityZ = var12;
        this.startX = var2;
        this.startY = var4;
        this.startZ = var6;
        this.x = this.prevX = var2 + var8;
        this.y = this.prevY = var4 + var10;
        this.z = this.prevZ = var6 + var12;
        float var14 = this.random.nextFloat() * 0.6F + 0.4F;
        this.field_1703 = this.scale = this.random.nextFloat() * 0.5F + 0.2F;
        this.red = this.green = this.blue = 1.0F * var14;
        this.green *= 0.9F;
        this.red *= 0.9F;
        this.maxAge = (int)(Math.random() * 10.0) + 30;
        this.noClip = true;
        this.setMiscTexture((int)(Math.random() * 26.0 + 1.0 + 224.0));
    }

    @Override
    public int getLightmapCoordinates(float var1) {
        int var2 = super.getLightmapCoordinates(var1);
        float var3 = (float)this.age / this.maxAge;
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
    public float getBrightnessAtEyes(float var1) {
        float var2 = super.getBrightnessAtEyes(var1);
        float var3 = (float)this.age / this.maxAge;
        var3 *= var3;
        var3 *= var3;
        return var2 * (1.0F - var3) + var3;
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        float var1 = (float)this.age / this.maxAge;
        var1 = 1.0F - var1;
        float var2 = 1.0F - var1;
        var2 *= var2;
        var2 *= var2;
        this.x = this.startX + this.velocityX * var1;
        this.y = this.startY + this.velocityY * var1 - var2 * 1.2F;
        this.z = this.startZ + this.velocityZ * var1;
        if (this.age++ >= this.maxAge) {
            this.remove();
        }
    }
}

