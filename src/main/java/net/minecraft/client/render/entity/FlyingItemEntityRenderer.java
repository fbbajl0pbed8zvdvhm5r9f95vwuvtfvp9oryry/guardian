package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectStrings;
import net.minecraft.entity.thrown.PotionEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class FlyingItemEntityRenderer extends EntityRenderer {
    private int field_2127;

    public FlyingItemEntityRenderer(int var1) {
        this.field_2127 = var1;
    }

    @Override
    public void render(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        GL11.glEnable(32826);
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.method_1529("/gui/items.png");
        Tessellator var10 = Tessellator.INSTANCE;
        if (this.field_2127 == 154) {
            int var11 = StatusEffectStrings.getColor(((PotionEntity)var1).method_3237(), false);
            float var12 = (var11 >> 16 & 0xFF) / 255.0F;
            float var13 = (var11 >> 8 & 0xFF) / 255.0F;
            float var14 = (var11 & 0xFF) / 255.0F;
            GL11.glColor3f(var12, var13, var14);
            GL11.glPushMatrix();
            this.method_1550(var10, 141);
            GL11.glPopMatrix();
            GL11.glColor3f(1.0F, 1.0F, 1.0F);
        }

        this.method_1550(var10, this.field_2127);
        GL11.glDisable(32826);
        GL11.glPopMatrix();
    }

    private void method_1550(Tessellator var1, int var2) {
        float var3 = (var2 % 16 * 16 + 0) / 256.0F;
        float var4 = (var2 % 16 * 16 + 16) / 256.0F;
        float var5 = (var2 / 16 * 16 + 0) / 256.0F;
        float var6 = (var2 / 16 * 16 + 16) / 256.0F;
        float var7 = 1.0F;
        float var8 = 0.5F;
        float var9 = 0.25F;
        GL11.glRotatef(180.0F - this.dispatcher.yaw, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-this.dispatcher.pitch, 1.0F, 0.0F, 0.0F);
        var1.begin();
        var1.normal(0.0F, 1.0F, 0.0F);
        var1.vertex(0.0F - var8, 0.0F - var9, 0.0, var3, var6);
        var1.vertex(var7 - var8, 0.0F - var9, 0.0, var4, var6);
        var1.vertex(var7 - var8, var7 - var9, 0.0, var4, var5);
        var1.vertex(0.0F - var8, var7 - var9, 0.0, var3, var5);
        var1.end();
    }
}

