package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class LargeExplosionParticle extends Particle {
    private static final Identifier EXPLOSION = new Identifier("textures/entity/explosion.png");
    private int field_1712;
    private int field_1713;
    private TextureManager textureManager;
    private float field_1715;

    public LargeExplosionParticle(TextureManager var1, World var2, double var3, double var5, double var7, double var9, double var11, double var13) {
        super(var2, var3, var5, var7, 0.0, 0.0, 0.0);
        this.textureManager = var1;
        this.field_1713 = 6 + this.random.nextInt(4);
        this.red = this.green = this.blue = this.random.nextFloat() * 0.6F + 0.4F;
        this.field_1715 = 1.0F - (float)var9 * 0.5F;
    }

    @Override
    public void method_1283(Tessellator var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        int var8 = (int)((this.field_1712 + var2) * 15.0F / this.field_1713);
        if (var8 <= 15) {
            this.textureManager.bindTexture(EXPLOSION);
            float var9 = var8 % 4 / 4.0F;
            float var10 = var9 + 0.24975F;
            float var11 = var8 / 4 / 4.0F;
            float var12 = var11 + 0.24975F;
            float var13 = 2.0F * this.field_1715;
            float var14 = (float)(this.prevX + (this.x - this.prevX) * var2 - field_1722);
            float var15 = (float)(this.prevY + (this.y - this.prevY) * var2 - field_1723);
            float var16 = (float)(this.prevZ + (this.z - this.prevZ) * var2 - field_1724);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDisable(2896);
            DiffuseLighting.disable();
            var1.begin();
            var1.color(this.red, this.green, this.blue, 1.0F);
            var1.normal(0.0F, 1.0F, 0.0F);
            var1.setLight(240);
            var1.vertex(var14 - var3 * var13 - var6 * var13, var15 - var4 * var13, var16 - var5 * var13 - var7 * var13, var10, var12);
            var1.vertex(var14 - var3 * var13 + var6 * var13, var15 + var4 * var13, var16 - var5 * var13 + var7 * var13, var10, var11);
            var1.vertex(var14 + var3 * var13 + var6 * var13, var15 + var4 * var13, var16 + var5 * var13 + var7 * var13, var9, var11);
            var1.vertex(var14 + var3 * var13 - var6 * var13, var15 - var4 * var13, var16 + var5 * var13 - var7 * var13, var9, var12);
            var1.end();
            GL11.glPolygonOffset(0.0F, 0.0F);
            GL11.glEnable(2896);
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

