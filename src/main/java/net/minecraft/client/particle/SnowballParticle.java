package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.Tessellator;
import net.minecraft.item.Item;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class SnowballParticle extends Particle {
    public SnowballParticle(World var1, double var2, double var4, double var6, Item var8) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.setMiscTexture(var8.method_3343(0));
        this.red = this.green = this.blue = 1.0F;
        this.gravityStrength = Block.SNOW_BLOCK.particleGravity;
        this.scale /= 2.0F;
    }

    public SnowballParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12, Item var14) {
        this(var1, var2, var4, var6, var14);
        this.velocityX *= 0.1F;
        this.velocityY *= 0.1F;
        this.velocityZ *= 0.1F;
        this.velocityX += var8;
        this.velocityY += var10;
        this.velocityZ += var12;
    }

    @Override
    public int getLayer() {
        return 2;
    }

    @Override
    public void method_1283(Tessellator var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = (this.method_1291() % 16 + this.field_1725 / 4.0F) / 16.0F;
        float var9 = var8 + 0.015609375F;
        float var10 = (this.method_1291() / 16 + this.field_1726 / 4.0F) / 16.0F;
        float var11 = var10 + 0.015609375F;
        float var12 = 0.1F * this.scale;
        float var13 = (float)(this.prevX + (this.x - this.prevX) * var2 - field_1722);
        float var14 = (float)(this.prevY + (this.y - this.prevY) * var2 - field_1723);
        float var15 = (float)(this.prevZ + (this.z - this.prevZ) * var2 - field_1724);
        float var16 = 1.0F;
        var1.color(var16 * this.red, var16 * this.green, var16 * this.blue);
        var1.vertex(var13 - var3 * var12 - var6 * var12, var14 - var4 * var12, var15 - var5 * var12 - var7 * var12, var8, var11);
        var1.vertex(var13 - var3 * var12 + var6 * var12, var14 + var4 * var12, var15 - var5 * var12 + var7 * var12, var8, var10);
        var1.vertex(var13 + var3 * var12 + var6 * var12, var14 + var4 * var12, var15 + var5 * var12 + var7 * var12, var9, var10);
        var1.vertex(var13 + var3 * var12 - var6 * var12, var14 - var4 * var12, var15 + var5 * var12 - var7 * var12, var9, var11);
    }
}

