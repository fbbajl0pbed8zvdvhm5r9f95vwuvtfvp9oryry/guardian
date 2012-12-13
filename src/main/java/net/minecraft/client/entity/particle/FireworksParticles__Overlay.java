package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class FireworksParticles__Overlay extends Particle {
    protected FireworksParticles__Overlay(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
        this.lifetime = 4;
    }

    @Override
    public void render(Tesselator var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = 0.25F;
        float var9 = var8 + 0.25F;
        float var10 = 0.125F;
        float var11 = var10 + 0.25F;
        float var12 = 7.1F * MathHelper.sin((this.age + var2 - 1.0F) * 0.25F * (float) Math.PI);
        this.alpha = 0.6F - (this.age + var2 - 1.0F) * 0.25F * 0.5F;
        float var13 = (float)(this.lastX + (this.x - this.lastX) * var2 - lerpCameraX);
        float var14 = (float)(this.lastY + (this.y - this.lastY) * var2 - lerpCameraY);
        float var15 = (float)(this.lastZ + (this.z - this.lastZ) * var2 - lerpCameraZ);
        var1.color(this.red, this.green, this.blue, this.alpha);
        var1.vertex(var13 - var3 * var12 - var6 * var12, var14 - var4 * var12, var15 - var5 * var12 - var7 * var12, var9, var11);
        var1.vertex(var13 - var3 * var12 + var6 * var12, var14 + var4 * var12, var15 - var5 * var12 + var7 * var12, var9, var10);
        var1.vertex(var13 + var3 * var12 + var6 * var12, var14 + var4 * var12, var15 + var5 * var12 + var7 * var12, var8, var10);
        var1.vertex(var13 + var3 * var12 - var6 * var12, var14 - var4 * var12, var15 + var5 * var12 - var7 * var12, var8, var11);
    }
}

