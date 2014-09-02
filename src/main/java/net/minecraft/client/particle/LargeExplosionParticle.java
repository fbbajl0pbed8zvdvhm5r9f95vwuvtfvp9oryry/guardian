package net.minecraft.client.particle;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class LargeExplosionParticle extends Particle {
    private static final Identifier EXPLOSION = new Identifier("textures/entity/explosion.png");
    private int field_1712;
    private int field_1713;
    private TextureManager textureManager;
    private float field_1715;

    protected LargeExplosionParticle(TextureManager var1, World var2, double var3, double var5, double var7, double var9, double var11, double var13) {
        super(var2, var3, var5, var7, 0.0, 0.0, 0.0);
        this.textureManager = var1;
        this.field_1713 = 6 + this.random.nextInt(4);
        this.red = this.green = this.blue = this.random.nextFloat() * 0.6F + 0.4F;
        this.field_1715 = 1.0F - (float)var9 * 0.5F;
    }

    @Override
    public void draw(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        int var9 = (int)((this.field_1712 + var3) * 15.0F / this.field_1713);
        if (var9 <= 15) {
            this.textureManager.bindTexture(EXPLOSION);
            float var10 = var9 % 4 / 4.0F;
            float var11 = var10 + 0.24975F;
            float var12 = var9 / 4 / 4.0F;
            float var13 = var12 + 0.24975F;
            float var14 = 2.0F * this.field_1715;
            float var15 = (float)(this.prevX + (this.x - this.prevX) * var3 - field_1722);
            float var16 = (float)(this.prevY + (this.y - this.prevY) * var3 - field_1723);
            float var17 = (float)(this.prevZ + (this.z - this.prevZ) * var3 - field_1724);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableLighting();
            DiffuseLighting.disable();
            var1.method_21806();
            var1.method_9731(this.red, this.green, this.blue, 1.0F);
            var1.method_21808(0.0F, 1.0F, 0.0F);
            var1.method_21804(240);
            var1.method_9728(var15 - var4 * var14 - var7 * var14, var16 - var5 * var14, var17 - var6 * var14 - var8 * var14, var11, var13);
            var1.method_9728(var15 - var4 * var14 + var7 * var14, var16 + var5 * var14, var17 - var6 * var14 + var8 * var14, var11, var12);
            var1.method_9728(var15 + var4 * var14 + var7 * var14, var16 + var5 * var14, var17 + var6 * var14 + var8 * var14, var10, var12);
            var1.method_9728(var15 + var4 * var14 - var7 * var14, var16 - var5 * var14, var17 + var6 * var14 - var8 * var14, var10, var13);
            Tessellator.getInstance().method_9927();
            GlStateManager.polygonOffset(0.0F, 0.0F);
            GlStateManager.enableLighting();
        }
    }

    @Override
    public int getLightmapCoordinates(float var1) {
        return 61680;
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        this.field_1712++;
        if (this.field_1712 == this.field_1713) {
            this.remove();
        }
    }

    @Override
    public int getLayer() {
        return 3;
    }
}

