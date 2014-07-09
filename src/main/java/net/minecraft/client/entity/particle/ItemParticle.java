package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ItemParticle extends Particle {
    protected ItemParticle(World var1, double var2, double var4, double var6, Item var8) {
        this(var1, var2, var4, var6, var8, 0);
    }

    protected ItemParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12, Item var14, int var15) {
        this(var1, var2, var4, var6, var14, var15);
        this.velocityX *= 0.1F;
        this.velocityY *= 0.1F;
        this.velocityZ *= 0.1F;
        this.velocityX += var8;
        this.velocityY += var10;
        this.velocityZ += var12;
    }

    protected ItemParticle(World var1, double var2, double var4, double var6, Item var8, int var9) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.setTexture(Minecraft.getInstance().getItemRenderer().getModelShaper().getParticleIcon(var8, var9));
        this.red = this.green = this.blue = 1.0F;
        this.gravity = Blocks.SNOW.gravity;
        this.size /= 2.0F;
    }

    @Override
    public int getAtlasType() {
        return 1;
    }

    @Override
    public void render(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        float var9 = (this.spriteRow + this.offsetU / 4.0F) / 16.0F;
        float var10 = var9 + 0.015609375F;
        float var11 = (this.spriteColumn + this.offsetV / 4.0F) / 16.0F;
        float var12 = var11 + 0.015609375F;
        float var13 = 0.1F * this.size;
        if (this.sprite != null) {
            var9 = this.sprite.getU(this.offsetU / 4.0F * 16.0F);
            var10 = this.sprite.getU((this.offsetU + 1.0F) / 4.0F * 16.0F);
            var11 = this.sprite.getV(this.offsetV / 4.0F * 16.0F);
            var12 = this.sprite.getV((this.offsetV + 1.0F) / 4.0F * 16.0F);
        }

        float var14 = (float)(this.lastX + (this.x - this.lastX) * var3 - lerpCameraX);
        float var15 = (float)(this.lastY + (this.y - this.lastY) * var3 - lerpCameraY);
        float var16 = (float)(this.lastZ + (this.z - this.lastZ) * var3 - lerpCameraZ);
        var1.color(this.red, this.green, this.blue);
        var1.vertex(var14 - var4 * var13 - var7 * var13, var15 - var5 * var13, var16 - var6 * var13 - var8 * var13, var9, var12);
        var1.vertex(var14 - var4 * var13 + var7 * var13, var15 + var5 * var13, var16 - var6 * var13 + var8 * var13, var9, var11);
        var1.vertex(var14 + var4 * var13 + var7 * var13, var15 + var5 * var13, var16 + var6 * var13 + var8 * var13, var10, var11);
        var1.vertex(var14 + var4 * var13 - var7 * var13, var15 - var5 * var13, var16 + var6 * var13 - var8 * var13, var10, var12);
    }
}

