package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.effect.PotionHelper;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.item.Item;
import net.minecraft.item.PotionItem;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ItemSpriteRenderer extends EntityRenderer<Entity> {
    private Item item;
    private int sprite;
    private Sprite cachedSprite;

    public ItemSpriteRenderer(Item var1, int var2) {
        this.item = var1;
        this.sprite = var2;
    }

    public ItemSpriteRenderer(Item var1) {
        this(var1, 0);
    }

    @Override
    public void render(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        if (this.cachedSprite == null) {
            this.cachedSprite = this.item.getSprite(this.sprite);
        }

        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        GL11.glEnable(32826);
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.bindTexture("/gui/items.png");
        Tesselator var10 = Tesselator.INSTANCE;
        if (this.cachedSprite == PotionItem.getPotionSprite("potion_splash")) {
            int var11 = PotionHelper.getColor(((PotionEntity)var1).getStatusEffect(), false);
            float var12 = (var11 >> 16 & 0xFF) / 255.0F;
            float var13 = (var11 >> 8 & 0xFF) / 255.0F;
            float var14 = (var11 & 0xFF) / 255.0F;
            GL11.glColor3f(var12, var13, var14);
            GL11.glPushMatrix();
            this.renderSprite(var10, PotionItem.getPotionSprite("potion_contents"));
            GL11.glPopMatrix();
            GL11.glColor3f(1.0F, 1.0F, 1.0F);
        }

        this.renderSprite(var10, this.cachedSprite);
        GL11.glDisable(32826);
        GL11.glPopMatrix();
    }

    private void renderSprite(Tesselator var1, Sprite var2) {
        float var3 = var2.getUMin();
        float var4 = var2.getUMax();
        float var5 = var2.getVMin();
        float var6 = var2.getVMax();
        float var7 = 1.0F;
        float var8 = 0.5F;
        float var9 = 0.25F;
        GL11.glRotatef(180.0F - this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
        var1.begin();
        var1.normal(0.0F, 1.0F, 0.0F);
        var1.vertex(0.0F - var8, 0.0F - var9, 0.0, var3, var6);
        var1.vertex(var7 - var8, 0.0F - var9, 0.0, var4, var6);
        var1.vertex(var7 - var8, var7 - var9, 0.0, var4, var5);
        var1.vertex(0.0F - var8, var7 - var9, 0.0, var3, var5);
        var1.end();
    }
}

