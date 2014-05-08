package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.item.Item;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BarrierParticle extends Particle {
    protected BarrierParticle(World var1, double var2, double var4, double var6, Item var8) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.setTexture(var8.getSprite(0));
        this.red = this.green = this.blue = 1.0F;
        this.velocityX = this.velocityY = this.velocityZ = 0.0;
        this.gravity = 0.0F;
        this.lifetime = 80;
    }

    @Override
    public int getAtlasType() {
        return 2;
    }

    @Override
    public void render(Tesselator var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = this.sprite.getUMin();
        float var9 = this.sprite.getUMax();
        float var10 = this.sprite.getVMin();
        float var11 = this.sprite.getVMax();
        float var12 = (float)(this.lastX + (this.x - this.lastX) * var2 - lerpCameraX);
        float var13 = (float)(this.lastY + (this.y - this.lastY) * var2 - lerpCameraY);
        float var14 = (float)(this.lastZ + (this.z - this.lastZ) * var2 - lerpCameraZ);
        var1.color(this.red, this.green, this.blue);
        float var15 = 0.5F;
        var1.vertex(var12 - var3 * var15 - var6 * var15, var13 - var4 * var15, var14 - var5 * var15 - var7 * var15, var9, var11);
        var1.vertex(var12 - var3 * var15 + var6 * var15, var13 + var4 * var15, var14 - var5 * var15 + var7 * var15, var9, var10);
        var1.vertex(var12 + var3 * var15 + var6 * var15, var13 + var4 * var15, var14 + var5 * var15 + var7 * var15, var8, var10);
        var1.vertex(var12 + var3 * var15 - var6 * var15, var13 - var4 * var15, var14 + var5 * var15 - var7 * var15, var8, var11);
    }
}

