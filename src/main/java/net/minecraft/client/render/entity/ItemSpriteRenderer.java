package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import org.apache.logging.log4j.LogManager;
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
        LogManager.getLogger().debug("FIX BEFORE 1.8");
        TextureAtlasSprite var10 = Minecraft.getInstance().getItemRenderer().getModelShaper().getParticleIcon(this.item, this.sprite);
        if (var10 != null) {
            GL11.glPushMatrix();
            GL11.glTranslatef((float)var2, (float)var4, (float)var6);
            GL11.glEnable(32826);
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            this.bindTexture(var1);
            Tesselator var11 = Tesselator.INSTANCE;
            this.renderSprite(var11, var10);
            GL11.glDisable(32826);
            GL11.glPopMatrix();
            super.render(var1, var2, var4, var6, var8, var9);
        }
    }

    @Override
    protected Identifier getTextureLocation(Entity var1) {
        return TextureAtlas.BLOCKS_LOCATION;
    }

    private void renderSprite(Tesselator var1, TextureAtlasSprite var2) {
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

