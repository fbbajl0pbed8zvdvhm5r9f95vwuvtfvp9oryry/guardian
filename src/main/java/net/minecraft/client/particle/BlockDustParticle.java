package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.TextureManager;
import net.minecraft.client.render.Tessellator;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BlockDustParticle extends Particle {
    private Block field_1752;

    public BlockDustParticle(
        World var1, double var2, double var4, double var6, double var8, double var10, double var12, Block var14, int var15, int var16, TextureManager var17
    ) {
        super(var1, var2, var4, var6, var8, var10, var12);
        this.field_1752 = var14;
        this.method_5132(var17, var14.getTexture(0, var16));
        this.gravityStrength = var14.particleGravity;
        this.red = this.green = this.blue = 0.6F;
        this.scale /= 2.0F;
    }

    public BlockDustParticle method_1301(int var1, int var2, int var3) {
        if (this.field_1752 == Block.GRASS_BLOCK) {
            return this;
        }

        int var4 = this.field_1752.getTint(this.world, var1, var2, var3);
        this.red *= (var4 >> 16 & 0xFF) / 255.0F;
        this.green *= (var4 >> 8 & 0xFF) / 255.0F;
        this.blue *= (var4 & 0xFF) / 255.0F;
        return this;
    }

    public BlockDustParticle method_4297(int var1) {
        if (this.field_1752 == Block.GRASS_BLOCK) {
            return this;
        }

        int var2 = this.field_1752.method_459(var1);
        this.red *= (var2 >> 16 & 0xFF) / 255.0F;
        this.green *= (var2 >> 8 & 0xFF) / 255.0F;
        this.blue *= (var2 & 0xFF) / 255.0F;
        return this;
    }

    @Override
    public int getLayer() {
        return 1;
    }

    @Override
    public void method_1283(Tessellator var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = (this.field_5935 + this.field_1725 / 4.0F) / 16.0F;
        float var9 = var8 + 0.015609375F;
        float var10 = (this.field_5936 + this.field_1726 / 4.0F) / 16.0F;
        float var11 = var10 + 0.015609375F;
        float var12 = 0.1F * this.scale;
        if (this.field_5934 != null) {
            var8 = this.field_5934.getFrameU(this.field_1725 / 4.0F * 16.0F);
            var9 = this.field_5934.getFrameU((this.field_1725 + 1.0F) / 4.0F * 16.0F);
            var10 = this.field_5934.getFrameV(this.field_1726 / 4.0F * 16.0F);
            var11 = this.field_5934.getFrameV((this.field_1726 + 1.0F) / 4.0F * 16.0F);
        }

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

