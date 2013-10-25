package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.projectile.ExplosiveProjectileEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class FireballEntityRenderer extends EntityRenderer {
    private float speed;

    public FireballEntityRenderer(float var1) {
        this.speed = var1;
    }

    public void render(ExplosiveProjectileEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        this.method_5746(var1);
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        GL11.glEnable(32826);
        float var10 = this.speed;
        GL11.glScalef(var10 / 1.0F, var10 / 1.0F, var10 / 1.0F);
        Texture var11 = Items.FIRE_CHARGE.getTexture(0);
        Tessellator var12 = Tessellator.INSTANCE;
        float var13 = var11.getMinU();
        float var14 = var11.getMaxU();
        float var15 = var11.getMinV();
        float var16 = var11.getMaxV();
        float var17 = 1.0F;
        float var18 = 0.5F;
        float var19 = 0.25F;
        GL11.glRotatef(180.0F - this.dispatcher.yaw, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-this.dispatcher.pitch, 1.0F, 0.0F, 0.0F);
        var12.begin();
        var12.normal(0.0F, 1.0F, 0.0F);
        var12.vertex(0.0F - var18, 0.0F - var19, 0.0, var13, var16);
        var12.vertex(var17 - var18, 0.0F - var19, 0.0, var14, var16);
        var12.vertex(var17 - var18, 1.0F - var19, 0.0, var14, var15);
        var12.vertex(0.0F - var18, 1.0F - var19, 0.0, var13, var15);
        var12.end();
        GL11.glDisable(32826);
        GL11.glPopMatrix();
    }

    protected Identifier getTexture(ExplosiveProjectileEntity var1) {
        return SpriteAtlasTexture.field_6557;
    }
}

