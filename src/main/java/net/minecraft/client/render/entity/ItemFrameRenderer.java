package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.block.BlockRenderDispatcher;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.map.SavedMapData;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ItemFrameRenderer extends EntityRenderer {
    private static final Identifier MAP_BACKGROUND_LOCATION = new Identifier("textures/map/map_background.png");
    private final Minecraft minecraft = Minecraft.getInstance();
    private Sprite backgroundSprite;

    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.backgroundSprite = var1.registerSprite("itemframe_background");
    }

    public void render(ItemFrameEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        BlockPos var10 = var1.getBlockPos();
        double var11 = var10.getX() - var1.x + var2;
        double var13 = var10.getY() - var1.y + var4;
        double var15 = var10.getZ() - var1.z + var6;
        GL11.glTranslated(var11 + 0.5, var13 + 0.5, var15 + 0.5);
        GL11.glRotatef(180.0F - var1.yaw, 0.0F, 1.0F, 0.0F);
        GL11.glPushMatrix();
        if (var1.getDisplayItem() != null && var1.getDisplayItem().getItem() == Items.FILLED_MAP) {
            this.renderItemFrame(var1);
        } else {
            this.renderDefaultFrame(var1);
        }

        GL11.glPopMatrix();
        GL11.glTranslatef(0.0F, 0.0F, 0.4375F);
        this.renderDisplayItem(var1);
        GL11.glPopMatrix();
        this.renderNameTag(var1, var2 + var1.dir.getOffsetX() * 0.3F, var4 - 0.25, var6 + var1.dir.getOffsetZ() * 0.3F);
    }

    protected Identifier getTextureLocation(ItemFrameEntity var1) {
        return null;
    }

    private void renderItemFrame(ItemFrameEntity var1) {
        GL11.glPushMatrix();
        this.dispatcher.textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
        Block var2 = Blocks.PLANKS;
        float var3 = 0.0625F;
        float var4 = 1.0F;
        float var5 = var4 / 2.0F;
        GL11.glPushMatrix();
        BlockRenderer var6 = BlockRenderDispatcher.INSTANCE.getRenderer(var2);
        var6.prepareItemFrame(0.0, 0.5F - var5 + 0.0625F, 0.5F - var5 + 0.0625F, var3, 0.5F + var5 - 0.0625F, 0.5F + var5 - 0.0625F);
        var6.setForcedSprite(this.backgroundSprite);
        var6.tesselateAsItem(var2, 0, 1.0F);
        var6.clearForcedSprite();
        var6.clearInItemFrame();
        GL11.glPopMatrix();
        var6.setForcedSprite(Blocks.PLANKS.getSprite(Direction.UP, 2));
        GL11.glPushMatrix();
        var6.prepareItemFrame(0.0, 0.5F - var5, 0.5F - var5, var3 + 1.0E-4F, var3 + 0.5F - var5, 0.5F + var5);
        var6.tesselateAsItem(var2, 0, 1.0F);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        var6.prepareItemFrame(0.0, 0.5F + var5 - var3, 0.5F - var5, var3 + 1.0E-4F, 0.5F + var5, 0.5F + var5);
        var6.tesselateAsItem(var2, 0, 1.0F);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        var6.prepareItemFrame(0.0, 0.5F - var5, 0.5F - var5, var3, 0.5F + var5, var3 + 0.5F - var5);
        var6.tesselateAsItem(var2, 0, 1.0F);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        var6.prepareItemFrame(0.0, 0.5F - var5, 0.5F + var5 - var3, var3, 0.5F + var5, 0.5F + var5);
        var6.tesselateAsItem(var2, 0, 1.0F);
        GL11.glPopMatrix();
        var6.clearInItemFrame();
        var6.clearForcedSprite();
        GL11.glPopMatrix();
    }

    private void renderDefaultFrame(ItemFrameEntity var1) {
        GL11.glPushMatrix();
        this.dispatcher.textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
        Block var2 = Blocks.PLANKS;
        float var3 = 0.0625F;
        float var4 = 0.75F;
        float var5 = var4 / 2.0F;
        GL11.glPushMatrix();
        BlockRenderer var6 = BlockRenderDispatcher.INSTANCE.getRenderer(var2);
        var6.prepareItemFrame(0.0, 0.5F - var5 + 0.0625F, 0.5F - var5 + 0.0625F, var3 * 0.5F, 0.5F + var5 - 0.0625F, 0.5F + var5 - 0.0625F);
        var6.setForcedSprite(this.backgroundSprite);
        var6.tesselateAsItem(var2, 0, 1.0F);
        var6.clearForcedSprite();
        var6.clearInItemFrame();
        GL11.glPopMatrix();
        var6.setForcedSprite(Blocks.PLANKS.getSprite(Direction.UP, 2));
        GL11.glPushMatrix();
        var6.prepareItemFrame(0.0, 0.5F - var5, 0.5F - var5, var3 + 1.0E-4F, var3 + 0.5F - var5, 0.5F + var5);
        var6.tesselateAsItem(var2, 0, 1.0F);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        var6.prepareItemFrame(0.0, 0.5F + var5 - var3, 0.5F - var5, var3 + 1.0E-4F, 0.5F + var5, 0.5F + var5);
        var6.tesselateAsItem(var2, 0, 1.0F);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        var6.prepareItemFrame(0.0, 0.5F - var5, 0.5F - var5, var3, 0.5F + var5, var3 + 0.5F - var5);
        var6.tesselateAsItem(var2, 0, 1.0F);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        var6.prepareItemFrame(0.0, 0.5F - var5, 0.5F + var5 - var3, var3, 0.5F + var5, 0.5F + var5);
        var6.tesselateAsItem(var2, 0, 1.0F);
        GL11.glPopMatrix();
        var6.clearInItemFrame();
        var6.clearForcedSprite();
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
            GL11.glDisable(2896);
            int var5 = var1.rotation();
            if (var4 == Items.FILLED_MAP) {
                var5 = var5 % 4 * 2;
            }

            GL11.glRotatef(var5 * 360.0F / 8.0F, 0.0F, 0.0F, 1.0F);
            if (var4 == Items.FILLED_MAP) {
                this.dispatcher.textureManager.bind(MAP_BACKGROUND_LOCATION);
                Tesselator var6 = Tesselator.INSTANCE;
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                float var7 = 0.0078125F;
                GL11.glScalef(var7, var7, var7);
                GL11.glTranslatef(-64.0F, -64.0F, 0.0F);
                SavedMapData var8 = Items.FILLED_MAP.getSavedMapData(var3.getItem(), var1.world);
                GL11.glTranslatef(0.0F, 0.0F, -1.0F);
                if (var8 != null) {
                    this.minecraft.gameRenderer.getMapRenderer().draw(var8, true);
                }
            } else {
                if (var4 == Items.COMPASS) {
                    TextureManager var13 = Minecraft.getInstance().getTextureManager();
                    var13.bind(TextureAtlas.ITEMS_LOCATION);
                    TextureAtlasSprite var15 = ((TextureAtlas)var13.get(TextureAtlas.ITEMS_LOCATION))
                        .getSprite(Items.COMPASS.getSprite(var3.getItem()).getName());
                    if (var15 instanceof CompassSprite) {
                        CompassSprite var16 = (CompassSprite)var15;
                        double var9 = var16.angle;
                        double var11 = var16.angleDelta;
                        var16.angle = 0.0;
                        var16.angleDelta = 0.0;
                        var16.tick(var1.world, var1.x, var1.z, MathHelper.wrapDegrees(180 + var1.dir.getIdHorizontal() * 90), false, true);
                        var16.angle = var9;
                        var16.angleDelta = var11;
                    }
                }

                ItemRenderer.forceRotation = true;
                EntityRenderDispatcher.INSTANCE.render(var3, 0.0, 0.0, 0.0, 0.0F, 0.0F);
                ItemRenderer.forceRotation = false;
                if (var4 == Items.COMPASS) {
                    TextureAtlasSprite var14 = ((TextureAtlas)Minecraft.getInstance().getTextureManager().get(TextureAtlas.ITEMS_LOCATION))
                        .getSprite(Items.COMPASS.getSprite(var3.getItem()).getName());
                    if (var14.getFrameCount() > 0) {
                        var14.tick();
                    }
                }
            }

            GL11.glEnable(2896);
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

