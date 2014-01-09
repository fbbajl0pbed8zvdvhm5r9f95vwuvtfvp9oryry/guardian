package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.TextRenderer;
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
import net.minecraft.item.Items;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Facings;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.map.SavedMapData;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ItemFrameRenderer extends EntityRenderer {
    private static final Identifier MAP_BACKGROUND_LOCATION = new Identifier("textures/map/map_background.png");
    private final BlockRenderer blockRenderer = new BlockRenderer();
    private final Minecraft minecraft = Minecraft.getInstance();
    private Sprite backgroundSprite;

    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.backgroundSprite = var1.registerSprite("itemframe_background");
    }

    public void render(ItemFrameEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        double var10 = var1.x - var2 - 0.5;
        double var12 = var1.y - var4 - 0.5;
        double var14 = var1.z - var6 - 0.5;
        int var16 = var1.blockX + Facings.X_OFFSET[var1.dir];
        int var17 = var1.blockY;
        int var18 = var1.blockZ + Facings.Z_OFFSET[var1.dir];
        GL11.glTranslated(var16 - var10, var17 - var12, var18 - var14);
        if (var1.getDisplayItem() != null && var1.getDisplayItem().getItem() == Items.FILLED_MAP) {
            this.renderItemFrame(var1);
        } else {
            this.renderDefaultFrame(var1);
        }

        this.renderDisplayItem(var1);
        GL11.glPopMatrix();
        this.renderNameTag(var1, var2 + Facings.X_OFFSET[var1.dir] * 0.3F, var4 - 0.25, var6 + Facings.Z_OFFSET[var1.dir] * 0.3F);
    }

    protected Identifier getTextureLocation(ItemFrameEntity var1) {
        return null;
    }

    private void renderItemFrame(ItemFrameEntity var1) {
        GL11.glPushMatrix();
        GL11.glRotatef(var1.yaw, 0.0F, 1.0F, 0.0F);
        this.dispatcher.textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
        Block var2 = Blocks.PLANKS;
        float var3 = 0.0625F;
        float var4 = 1.0F;
        float var5 = var4 / 2.0F;
        GL11.glPushMatrix();
        this.blockRenderer.prepareItemFrame(0.0, 0.5F - var5 + 0.0625F, 0.5F - var5 + 0.0625F, var3, 0.5F + var5 - 0.0625F, 0.5F + var5 - 0.0625F);
        this.blockRenderer.setForcedSprite(this.backgroundSprite);
        this.blockRenderer.renderAsItem(var2, 0, 1.0F);
        this.blockRenderer.clearForcedSprite();
        this.blockRenderer.clearInItemFrame();
        GL11.glPopMatrix();
        this.blockRenderer.setForcedSprite(Blocks.PLANKS.getSprite(Direction.UP, 2));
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

    private void renderDefaultFrame(ItemFrameEntity var1) {
        GL11.glPushMatrix();
        GL11.glRotatef(var1.yaw, 0.0F, 1.0F, 0.0F);
        this.dispatcher.textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
        Block var2 = Blocks.PLANKS;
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
        this.blockRenderer.setForcedSprite(Blocks.PLANKS.getSprite(Direction.UP, 2));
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
            Item var4 = var3.getItem().getItem();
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

            if (var4 == Items.FILLED_MAP) {
                this.dispatcher.textureManager.bind(MAP_BACKGROUND_LOCATION);
                Tesselator var5 = Tesselator.INSTANCE;
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                float var6 = 0.0078125F;
                GL11.glScalef(var6, var6, var6);
                switch (var1.rotation()) {
                    case 0:
                        GL11.glTranslatef(-64.0F, -87.0F, -1.5F);
                        break;
                    case 1:
                        GL11.glTranslatef(-66.5F, -84.5F, -1.5F);
                        break;
                    case 2:
                        GL11.glTranslatef(-64.0F, -82.0F, -1.5F);
                        break;
                    case 3:
                        GL11.glTranslatef(-61.5F, -84.5F, -1.5F);
                }

                GL11.glNormal3f(0.0F, 0.0F, -1.0F);
                SavedMapData var7 = Items.FILLED_MAP.getSavedMapData(var3.getItem(), var1.world);
                GL11.glTranslatef(0.0F, 0.0F, -1.0F);
                if (var7 != null) {
                    this.minecraft.gameRenderer.getMapRenderer().draw(var7, true);
                }
            } else {
                if (var4 == Items.COMPASS) {
                    TextureManager var12 = Minecraft.getInstance().getTextureManager();
                    var12.bind(TextureAtlas.ITEMS_LOCATION);
                    TextureAtlasSprite var14 = ((TextureAtlas)var12.get(TextureAtlas.ITEMS_LOCATION))
                        .getSprite(Items.COMPASS.getSprite(var3.getItem()).getName());
                    if (var14 instanceof CompassSprite) {
                        CompassSprite var15 = (CompassSprite)var14;
                        double var8 = var15.angle;
                        double var10 = var15.angleDelta;
                        var15.angle = 0.0;
                        var15.angleDelta = 0.0;
                        var15.tick(var1.world, var1.x, var1.z, MathHelper.wrapDegrees(180 + var1.dir * 90), false, true);
                        var15.angle = var8;
                        var15.angleDelta = var10;
                    }
                }

                ItemRenderer.forceRotation = true;
                EntityRenderDispatcher.INSTANCE.render(var3, 0.0, 0.0, 0.0, 0.0F, 0.0F);
                ItemRenderer.forceRotation = false;
                if (var4 == Items.COMPASS) {
                    TextureAtlasSprite var13 = ((TextureAtlas)Minecraft.getInstance().getTextureManager().get(TextureAtlas.ITEMS_LOCATION))
                        .getSprite(Items.COMPASS.getSprite(var3.getItem()).getName());
                    if (var13.getFrameCount() > 0) {
                        var13.tick();
                    }
                }
            }

            GL11.glPopMatrix();
        }
    }

    protected void renderNameTag(ItemFrameEntity var1, double var2, double var4, double var6) {
        if (Minecraft.isDisplayGui() && var1.getDisplayItem() != null && var1.getDisplayItem().hasCustomHoverName() && this.dispatcher.targetEntity == var1) {
            float var8 = 1.6F;
            float var9 = 0.016666668F * var8;
            double var10 = var1.squaredDistanceTo(this.dispatcher.camera);
            float var12 = var1.isSneaking() ? 32.0F : 64.0F;
            if (var10 < var12 * var12) {
                String var13 = var1.getDisplayItem().getHoverName();
                if (var1.isSneaking()) {
                    TextRenderer var14 = this.getTextRenderer();
                    GL11.glPushMatrix();
                    GL11.glTranslatef((float)var2 + 0.0F, (float)var4 + var1.height + 0.5F, (float)var6);
                    GL11.glNormal3f(0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(-this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
                    GL11.glScalef(-var9, -var9, var9);
                    GL11.glDisable(2896);
                    GL11.glTranslatef(0.0F, 0.25F / var9, 0.0F);
                    GL11.glDepthMask(false);
                    GL11.glEnable(3042);
                    GL11.glBlendFunc(770, 771);
                    Tesselator var15 = Tesselator.INSTANCE;
                    GL11.glDisable(3553);
                    var15.begin();
                    int var16 = var14.getWidth(var13) / 2;
                    var15.color(0.0F, 0.0F, 0.0F, 0.25F);
                    var15.vertex(-var16 - 1, -1.0, 0.0);
                    var15.vertex(-var16 - 1, 8.0, 0.0);
                    var15.vertex(var16 + 1, 8.0, 0.0);
                    var15.vertex(var16 + 1, -1.0, 0.0);
                    var15.end();
                    GL11.glEnable(3553);
                    GL11.glDepthMask(true);
                    var14.draw(var13, -var14.getWidth(var13) / 2, 0, 553648127);
                    GL11.glEnable(2896);
                    GL11.glDisable(3042);
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GL11.glPopMatrix();
                } else {
                    this.renderNameTag(var1, var13, var2, var4, var6, 64);
                }
            }
        }
    }
}

