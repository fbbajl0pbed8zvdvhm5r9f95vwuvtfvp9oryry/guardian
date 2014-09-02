package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BarrierParticle extends Particle {
    protected BarrierParticle(World var1, double var2, double var4, double var6, Item var8) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.setTexture(MinecraftClient.getInstance().getItemRenderer().getModels().getSprite(var8));
        this.red = this.green = this.blue = 1.0F;
        this.velocityX = this.velocityY = this.velocityZ = 0.0;
        this.gravityStrength = 0.0F;
        this.maxAge = 80;
    }

    @Override
    public int getLayer() {
        return 1;
    }

    @Override
    public void draw(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        float var9 = this.sprite.getMinU();
        float var10 = this.sprite.getMaxU();
        float var11 = this.sprite.getMinV();
        float var12 = this.sprite.getMaxV();
        float var13 = (float)(this.prevX + (this.x - this.prevX) * var3 - field_1722);
        float var14 = (float)(this.prevY + (this.y - this.prevY) * var3 - field_1723);
        float var15 = (float)(this.prevZ + (this.z - this.prevZ) * var3 - field_1724);
        var1.method_21803(this.red, this.green, this.blue);
        float var16 = 0.5F;
        var1.method_9728(var13 - var4 * var16 - var7 * var16, var14 - var5 * var16, var15 - var6 * var16 - var8 * var16, var10, var12);
        var1.method_9728(var13 - var4 * var16 + var7 * var16, var14 + var5 * var16, var15 - var6 * var16 + var8 * var16, var10, var11);
        var1.method_9728(var13 + var4 * var16 + var7 * var16, var14 + var5 * var16, var15 + var6 * var16 + var8 * var16, var9, var11);
        var1.method_9728(var13 + var4 * var16 - var7 * var16, var14 - var5 * var16, var15 + var6 * var16 - var8 * var16, var9, var12);
    }
}

