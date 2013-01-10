package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BlockParticle extends Particle {
    private Block block;

    public BlockParticle(
        World var1, double var2, double var4, double var6, double var8, double var10, double var12, Block var14, int var15, int var16, TextureManager var17
    ) {
        super(var1, var2, var4, var6, var8, var10, var12);
        this.block = var14;
        this.setTexture(var17, var14.getSprite(0, var16));
        this.gravity = var14.gravity;
        this.red = this.green = this.blue = 0.6F;
        this.size /= 2.0F;
    }

    public BlockParticle init(int var1, int var2, int var3) {
        if (this.block == Block.GRASS) {
            return this;
        }

        int var4 = this.block.getColor(this.world, var1, var2, var3);
        this.red *= (var4 >> 16 & 0xFF) / 255.0F;
        this.green *= (var4 >> 8 & 0xFF) / 255.0F;
        this.blue *= (var4 & 0xFF) / 255.0F;
        return this;
    }

    public BlockParticle updateColor(int var1) {
        if (this.block == Block.GRASS) {
            return this;
        }

        int var2 = this.block.getColor(var1);
        this.red *= (var2 >> 16 & 0xFF) / 255.0F;
        this.green *= (var2 >> 8 & 0xFF) / 255.0F;
        this.blue *= (var2 & 0xFF) / 255.0F;
        return this;
    }

    @Override
    public int getAtlasType() {
        return 1;
    }

    @Override
    public void render(Tesselator var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = (this.spriteRow + this.offsetU / 4.0F) / 16.0F;
        float var9 = var8 + 0.015609375F;
        float var10 = (this.spriteColumn + this.offsetV / 4.0F) / 16.0F;
        float var11 = var10 + 0.015609375F;
        float var12 = 0.1F * this.size;
        if (this.sprite != null) {
            var8 = this.sprite.getU(this.offsetU / 4.0F * 16.0F);
            var9 = this.sprite.getU((this.offsetU + 1.0F) / 4.0F * 16.0F);
            var10 = this.sprite.getV(this.offsetV / 4.0F * 16.0F);
            var11 = this.sprite.getV((this.offsetV + 1.0F) / 4.0F * 16.0F);
        }

        float var13 = (float)(this.lastX + (this.x - this.lastX) * var2 - lerpCameraX);
        float var14 = (float)(this.lastY + (this.y - this.lastY) * var2 - lerpCameraY);
        float var15 = (float)(this.lastZ + (this.z - this.lastZ) * var2 - lerpCameraZ);
        float var16 = 1.0F;
        var1.color(var16 * this.red, var16 * this.green, var16 * this.blue);
        var1.vertex(var13 - var3 * var12 - var6 * var12, var14 - var4 * var12, var15 - var5 * var12 - var7 * var12, var8, var11);
        var1.vertex(var13 - var3 * var12 + var6 * var12, var14 + var4 * var12, var15 - var5 * var12 + var7 * var12, var8, var10);
        var1.vertex(var13 + var3 * var12 + var6 * var12, var14 + var4 * var12, var15 + var5 * var12 + var7 * var12, var9, var10);
        var1.vertex(var13 + var3 * var12 - var6 * var12, var14 - var4 * var12, var15 + var5 * var12 - var7 * var12, var9, var11);
    }
}

