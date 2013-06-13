package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.client.render.texture.CompassSprite;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Facings;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.map.SavedMapData;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ItemFrameRenderer extends EntityRenderer {
    private static final Identifier MAP_BACKGROUND_LOCATION = new Identifier("textures/map/map_background.png");
    private final BlockRenderer blockRenderer = new BlockRenderer();
    private Sprite backgroundSprite;

    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.backgroundSprite = var1.registerSprite("itemframe_background");
    }

    public void render(ItemFrameEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        float var10 = (float)(var1.x - var2) - 0.5F;
        float var11 = (float)(var1.y - var4) - 0.5F;
        float var12 = (float)(var1.z - var6) - 0.5F;
        int var13 = var1.blockX + Facings.X_OFFSET[var1.dir];
        int var14 = var1.blockY;
        int var15 = var1.blockZ + Facings.Z_OFFSET[var1.dir];
        GL11.glTranslatef(var13 - var10, var14 - var11, var15 - var12);
        this.renderItemFrame(var1);
        this.renderDisplayItem(var1);
        GL11.glPopMatrix();
    }

    protected Identifier getTextureLocation(ItemFrameEntity var1) {
        return null;
    }

    private void renderItemFrame(ItemFrameEntity var1) {
        GL11.glPushMatrix();
        this.dispatcher.textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
        GL11.glRotatef(var1.yaw, 0.0F, 1.0F, 0.0F);
        Block var2 = Block.PLANKS;
        float var3 = 0.0625F;
        float var4 = 0.75F;
        float var5 = var4 / 2.0F;
        GL11.glPushMatrix();
        this.blockRenderer.prepareItemFrame(0.0, 0.5F - var5 + 0.0625F, 0.5F - var5 + 0.0625F, var3 * 0.5F, 0.5F + var5 - 0.0625F, 0.5F + var5 - 0.0625F);
        this.blockRenderer.setForcedSprite(this.backgroundSprite);
        this.blockRenderer.renderAsItem(var2, 0, 1.0F);
        this.blockRenderer.clearForcedSprite();
        this.blockRenderer.clearInItemFrame();
        GL11.glPopMatrix();
        this.blockRenderer.setForcedSprite(Block.PLANKS.getSprite(1, 2));
        GL11.glPushMatrix();
        this.blockRenderer.prepareItemFrame(0.0, 0.5F - var5, 0.5F - var5, var3 + 1.0E-4F, var3 + 0.5F - var5, 0.5F + var5);
        this.blockRenderer.renderAsItem(var2, 0, 1.0F);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        this.blockRenderer.prepareItemFrame(0.0, 0.5F + var5 - var3, 0.5F - var5, var3 + 1.0E-4F, 0.5F + var5, 0.5F + var5);
        this.blockRenderer.renderAsItem(var2, 0, 1.0F);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        this.blockRenderer.prepareItemFrame(0.0, 0.5F - var5, 0.5F - var5, var3, 0.5F + var5, var3 + 0.5F - var5);
        this.blockRenderer.renderAsItem(var2, 0, 1.0F);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        this.blockRenderer.prepareItemFrame(0.0, 0.5F - var5, 0.5F + var5 - var3, var3, 0.5F + var5, 0.5F + var5);
        this.blockRenderer.renderAsItem(var2, 0, 1.0F);
        GL11.glPopMatrix();
        this.blockRenderer.clearInItemFrame();
        this.blockRenderer.clearForcedSprite();
        GL11.glPopMatrix();
    }

    private void renderDisplayItem(ItemFrameEntity var1) {
        ItemStack var2 = var1.getDisplayItem();
        if (var2 != null) {
            ItemEntity var3 = new ItemEntity(var1.world, 0.0, 0.0, 0.0, var2);
            var3.getItem().size = 1;
            var3.bobOffset = 0.0F;
            GL11.glPushMatrix();
            GL11.glTranslatef(-0.453125F * Facings.X_OFFSET[var1.dir], -0.18F, -0.453125F * Facings.Z_OFFSET[var1.dir]);
            GL11.glRotatef(180.0F + var1.yaw, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-90 * var1.rotation(), 0.0F, 0.0F, 1.0F);
            switch (var1.rotation()) {
                case 1:
                    GL11.glTranslatef(-0.16F, -0.16F, 0.0F);
                    break;
                case 2:
                    GL11.glTranslatef(0.0F, -0.32F, 0.0F);
                    break;
                case 3:
                    GL11.glTranslatef(0.16F, -0.16F, 0.0F);
            }

            if (var3.getItem().getItem() == Item.FILLED_MAP) {
                this.dispatcher.textureManager.bind(MAP_BACKGROUND_LOCATION);
                Tesselator var4 = Tesselator.INSTANCE;
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                GL11.glScalef(0.00390625F, 0.00390625F, 0.00390625F);
                GL11.glTranslatef(-65.0F, -107.0F, -3.0F);
                GL11.glNormal3f(0.0F, 0.0F, -1.0F);
                var4.begin();
                byte var5 = 7;
                var4.vertex(0 - var5, 128 + var5, 0.0, 0.0, 1.0);
                var4.vertex(128 + var5, 128 + var5, 0.0, 1.0, 1.0);
                var4.vertex(128 + var5, 0 - var5, 0.0, 1.0, 0.0);
                var4.vertex(0 - var5, 0 - var5, 0.0, 0.0, 0.0);
                var4.end();
                SavedMapData var6 = Item.FILLED_MAP.getSavedMapData(var3.getItem(), var1.world);
                GL11.glTranslatef(0.0F, 0.0F, -1.0F);
                if (var6 != null) {
                    this.dispatcher.itemInHandRenderer.mapRenderer.render(null, this.dispatcher.textureManager, var6);
                }
            } else {
                if (var3.getItem().getItem() == Item.COMPASS) {
                    TextureManager var11 = Minecraft.getInstance().getTextureManager();
                    var11.bind(TextureAtlas.ITEMS_LOCATION);
                    TextureAtlasSprite var13 = ((TextureAtlas)var11.get(TextureAtlas.ITEMS_LOCATION))
                        .getSprite(Item.COMPASS.getSprite(var3.getItem()).getName());
                    if (var13 instanceof CompassSprite) {
                        CompassSprite var14 = (CompassSprite)var13;
                        double var7 = var14.angle;
                        double var9 = var14.angleDelta;
                        var14.angle = 0.0;
                        var14.angleDelta = 0.0;
                        var14.tick(var1.world, var1.x, var1.z, MathHelper.wrapDegrees(180 + var1.dir * 90), false, true);
                        var14.angle = var7;
                        var14.angleDelta = var9;
                    }
                }

                ItemRenderer.forceRotation = true;
                EntityRenderDispatcher.INSTANCE.render(var3, 0.0, 0.0, 0.0, 0.0F, 0.0F);
                ItemRenderer.forceRotation = false;
                if (var3.getItem().getItem() == Item.COMPASS) {
                    TextureAtlasSprite var12 = ((TextureAtlas)Minecraft.getInstance().getTextureManager().get(TextureAtlas.ITEMS_LOCATION))
                        .getSprite(Item.COMPASS.getSprite(var3.getItem()).getName());
                    if (var12.getFrameCount() > 0) {
                        var12.tick();
                    }
                }
            }

            GL11.glPopMatrix();
        }
    }
}

