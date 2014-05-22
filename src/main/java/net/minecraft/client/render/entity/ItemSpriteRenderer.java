package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.effect.PotionHelper;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.item.Item;
import net.minecraft.item.PotionItem;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ItemSpriteRenderer extends EntityRenderer {
    private final Item item;
    private final int sprite;

    public ItemSpriteRenderer(EntityRenderDispatcher var1, Item var2, int var3) {
        super(var1);
        this.item = var2;
        this.sprite = var3;
    }

    public ItemSpriteRenderer(EntityRenderDispatcher var1, Item var2) {
        this(var1, var2, 0);
    }

    @Override
    public void render(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        Sprite var10 = this.item.getSprite(this.sprite);
        if (var10 != null) {
            GL11.glPushMatrix();
            GL11.glTranslatef((float)var2, (float)var4, (float)var6);
            GL11.glEnable(32826);
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            this.bindTexture(var1);
            Tesselator var11 = Tesselator.INSTANCE;
            if (var10 == PotionItem.getPotionSprite("bottle_splash")) {
                int var12 = PotionHelper.getColor(((PotionEntity)var1).getStatusEffect(), false);
                float var13 = (var12 >> 16 & 0xFF) / 255.0F;
                float var14 = (var12 >> 8 & 0xFF) / 255.0F;
                float var15 = (var12 & 0xFF) / 255.0F;
                GL11.glColor3f(var13, var14, var15);
                GL11.glPushMatrix();
                this.renderSprite(var11, PotionItem.getPotionSprite("overlay"));
                GL11.glPopMatrix();
                GL11.glColor3f(1.0F, 1.0F, 1.0F);
            }

            this.renderSprite(var11, var10);
            GL11.glDisable(32826);
            GL11.glPopMatrix();
            super.render(var1, var2, var4, var6, var8, var9);
        }
    }

    @Override
    protected Identifier getTextureLocation(Entity var1) {
        return TextureAtlas.ITEMS_LOCATION;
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

