package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.render.Tessellator;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class class_1339 extends Particle {
    protected class_1339(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
        this.maxAge = 4;
    }

    @Override
    public void method_1283(Tessellator var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = 0.25F;
        float var9 = var8 + 0.25F;
        float var10 = 0.125F;
        float var11 = var10 + 0.25F;
        float var12 = 7.1F * MathHelper.sin((this.age + var2 - 1.0F) * 0.25F * (float) Math.PI);
        this.alpha = 0.6F - (this.age + var2 - 1.0F) * 0.25F * 0.5F;
        float var13 = (float)(this.prevX + (this.x - this.prevX) * var2 - field_1722);
        float var14 = (float)(this.prevY + (this.y - this.prevY) * var2 - field_1723);
        float var15 = (float)(this.prevZ + (this.z - this.prevZ) * var2 - field_1724);
        var1.color(this.red, this.green, this.blue, this.alpha);
        var1.vertex(var13 - var3 * var12 - var6 * var12, var14 - var4 * var12, var15 - var5 * var12 - var7 * var12, var9, var11);
        var1.vertex(var13 - var3 * var12 + var6 * var12, var14 + var4 * var12, var15 - var5 * var12 + var7 * var12, var9, var10);
        var1.vertex(var13 + var3 * var12 + var6 * var12, var14 + var4 * var12, var15 + var5 * var12 + var7 * var12, var8, var10);
        var1.vertex(var13 + var3 * var12 - var6 * var12, var14 - var4 * var12, var15 + var5 * var12 - var7 * var12, var8, var11);
    }
}

