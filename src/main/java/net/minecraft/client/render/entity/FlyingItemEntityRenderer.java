package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectStrings;
import net.minecraft.entity.thrown.PotionEntity;
import net.minecraft.item.Item;
import net.minecraft.item.PotionItem;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class FlyingItemEntityRenderer extends EntityRenderer {
    private Item field_5951;
    private int field_2127;

    public FlyingItemEntityRenderer(Item var1, int var2) {
        this.field_5951 = var1;
        this.field_2127 = var2;
    }

    public FlyingItemEntityRenderer(Item var1) {
        this(var1, 0);
    }

    @Override
    public void render(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        Texture var10 = this.field_5951.getTexture(this.field_2127);
        if (var10 != null) {
            GL11.glPushMatrix();
            GL11.glTranslatef((float)var2, (float)var4, (float)var6);
            GL11.glEnable(32826);
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            this.method_5746(var1);
            Tessellator var11 = Tessellator.INSTANCE;
            if (var10 == PotionItem.method_5466("bottle_splash")) {
                int var12 = StatusEffectStrings.getColor(((PotionEntity)var1).method_3237(), false);
                float var13 = (var12 >> 16 & 0xFF) / 255.0F;
                float var14 = (var12 >> 8 & 0xFF) / 255.0F;
                float var15 = (var12 & 0xFF) / 255.0F;
                GL11.glColor3f(var13, var14, var15);
                GL11.glPushMatrix();
                this.method_5179(var11, PotionItem.method_5466("overlay"));
                GL11.glPopMatrix();
                GL11.glColor3f(1.0F, 1.0F, 1.0F);
            }

            this.method_5179(var11, var10);
            GL11.glDisable(32826);
            GL11.glPopMatrix();
        }
    }

    @Override
    protected Identifier getTexture(Entity var1) {
        return SpriteAtlasTexture.field_6557;
    }

    private void method_5179(Tessellator var1, Texture var2) {
        float var3 = var2.getMinU();
        float var4 = var2.getMaxU();
        float var5 = var2.getMinV();
        float var6 = var2.getMaxV();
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

