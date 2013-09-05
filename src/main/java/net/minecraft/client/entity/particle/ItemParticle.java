package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.item.Item;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ItemParticle extends Particle {
    public ItemParticle(World var1, double var2, double var4, double var6, Item var8) {
        this(var1, var2, var4, var6, var8, 0);
    }

    public ItemParticle(World var1, double var2, double var4, double var6, Item var8, int var9) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.setTexture(var8.getSprite(var9));
        this.red = this.green = this.blue = 1.0F;
        this.gravity = Blocks.SNOW.gravity;
        this.size /= 2.0F;
    }

    public ItemParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12, Item var14, int var15) {
        this(var1, var2, var4, var6, var14, var15);
        this.velocityX *= 0.1F;
        this.velocityY *= 0.1F;
        this.velocityZ *= 0.1F;
        this.velocityX += var8;
        this.velocityY += var10;
        this.velocityZ += var12;
    }

    @Override
    public int getAtlasType() {
        return 2;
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

