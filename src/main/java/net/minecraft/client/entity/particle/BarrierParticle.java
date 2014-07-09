package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BarrierParticle extends Particle {
    protected BarrierParticle(World var1, double var2, double var4, double var6, Item var8) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.setTexture(Minecraft.getInstance().getItemRenderer().getModelShaper().getParticleIcon(var8));
        this.red = this.green = this.blue = 1.0F;
        this.velocityX = this.velocityY = this.velocityZ = 0.0;
        this.gravity = 0.0F;
        this.lifetime = 80;
    }

    @Override
    public int getAtlasType() {
        return 1;
    }

    @Override
    public void render(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        float var9 = this.sprite.getUMin();
        float var10 = this.sprite.getUMax();
        float var11 = this.sprite.getVMin();
        float var12 = this.sprite.getVMax();
        float var13 = (float)(this.lastX + (this.x - this.lastX) * var3 - lerpCameraX);
        float var14 = (float)(this.lastY + (this.y - this.lastY) * var3 - lerpCameraY);
        float var15 = (float)(this.lastZ + (this.z - this.lastZ) * var3 - lerpCameraZ);
        var1.color(this.red, this.green, this.blue);
        float var16 = 0.5F;
        var1.vertex(var13 - var4 * var16 - var7 * var16, var14 - var5 * var16, var15 - var6 * var16 - var8 * var16, var10, var12);
        var1.vertex(var13 - var4 * var16 + var7 * var16, var14 + var5 * var16, var15 - var6 * var16 + var8 * var16, var10, var11);
        var1.vertex(var13 + var4 * var16 + var7 * var16, var14 + var5 * var16, var15 + var6 * var16 + var8 * var16, var9, var11);
        var1.vertex(var13 + var4 * var16 - var7 * var16, var14 - var5 * var16, var15 + var6 * var16 - var8 * var16, var9, var12);
    }
}

