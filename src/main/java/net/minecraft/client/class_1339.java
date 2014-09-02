package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class class_1339 extends Particle {
    protected class_1339(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
        this.maxAge = 4;
    }

    @Override
    public void draw(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        float var9 = 0.25F;
        float var10 = var9 + 0.25F;
        float var11 = 0.125F;
        float var12 = var11 + 0.25F;
        float var13 = 7.1F * MathHelper.sin((this.age + var3 - 1.0F) * 0.25F * (float) Math.PI);
        this.alpha = 0.6F - (this.age + var3 - 1.0F) * 0.25F * 0.5F;
        float var14 = (float)(this.prevX + (this.x - this.prevX) * var3 - field_1722);
        float var15 = (float)(this.prevY + (this.y - this.prevY) * var3 - field_1723);
        float var16 = (float)(this.prevZ + (this.z - this.prevZ) * var3 - field_1724);
        var1.method_9731(this.red, this.green, this.blue, this.alpha);
        var1.method_9728(var14 - var4 * var13 - var7 * var13, var15 - var5 * var13, var16 - var6 * var13 - var8 * var13, var10, var12);
        var1.method_9728(var14 - var4 * var13 + var7 * var13, var15 + var5 * var13, var16 - var6 * var13 + var8 * var13, var10, var11);
        var1.method_9728(var14 + var4 * var13 + var7 * var13, var15 + var5 * var13, var16 + var6 * var13 + var8 * var13, var9, var11);
        var1.method_9728(var14 + var4 * var13 - var7 * var13, var15 - var5 * var13, var16 + var6 * var13 - var8 * var13, var9, var12);
    }
}

