package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.texture.CompassSprite;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.ModelManager;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SkullItem;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.map.SavedMapData;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ItemFrameRenderer extends EntityRenderer {
    private static final Identifier MAP_BACKGROUND_LOCATION = new Identifier("textures/map/map_background.png");
    private final Minecraft minecraft = Minecraft.getInstance();
    private final ModelIdentifier NORMAL_ITEM_FRAME_LOCATION = new ModelIdentifier("item_frame", "normal");
    private final ModelIdentifier MAP_ITEM_FRAME_LOCATION = new ModelIdentifier("item_frame", "map");
    private ItemRenderer itemRenderer;

    public ItemFrameRenderer(EntityRenderDispatcher var1, ItemRenderer var2) {
        super(var1);
        this.itemRenderer = var2;
    }

    public void render(ItemFrameEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GlStateManager.pushMatrix();
        BlockPos var10 = var1.getBlockPos();
        double var11 = var10.getX() - var1.x + var2;
        double var13 = var10.getY() - var1.y + var4;
        double var15 = var10.getZ() - var1.z + var6;
        GlStateManager.translated(var11 + 0.5, var13 + 0.5, var15 + 0.5);
        GlStateManager.rotatef(180.0F - var1.yaw, 0.0F, 1.0F, 0.0F);
        this.dispatcher.textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
        BlockRenderDispatcher var17 = this.minecraft.getBlockRenderDispatcher();
        ModelManager var18 = var17.getModelShaper().getManager();
        BakedModel var19;
        if (var1.getDisplayItem() != null && var1.getDisplayItem().getItem() == Items.FILLED_MAP) {
            var19 = var18.getModel(this.MAP_ITEM_FRAME_LOCATION);
        } else {
            var19 = var18.getModel(this.NORMAL_ITEM_FRAME_LOCATION);
        }

        GlStateManager.pushMatrix();
        GlStateManager.translatef(-0.5F, -0.5F, -0.5F);
        var17.getModelRenderer().render(var19, 1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
        GlStateManager.translatef(0.0F, 0.0F, 0.4375F);
        this.renderDisplayItem(var1);
        GlStateManager.popMatrix();
        this.renderNameTag(var1, var2 + var1.dir.getOffsetX() * 0.3F, var4 - 0.25, var6 + var1.dir.getOffsetZ() * 0.3F);
    }

    protected Identifier getTextureLocation(ItemFrameEntity var1) {
        return null;
    }

    private void renderDisplayItem(ItemFrameEntity var1) {
        ItemStack var2 = var1.getDisplayItem();
        if (var2 != null) {
            ItemEntity var3 = new ItemEntity(var1.world, 0.0, 0.0, 0.0, var2);
            Item var4 = var3.getItem().getItem();
            var3.getItem().size = 1;
            var3.bobOffset = 0.0F;
            GlStateManager.pushMatrix();
            GlStateManager.disableLighting();
            int var5 = var1.rotation();
            if (var4 == Items.FILLED_MAP) {
                var5 = var5 % 4 * 2;
            }

            GlStateManager.rotatef(var5 * 360.0F / 8.0F, 0.0F, 0.0F, 1.0F);
            if (var4 == Items.FILLED_MAP) {
                this.dispatcher.textureManager.bind(MAP_BACKGROUND_LOCATION);
                GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
                float var6 = 0.0078125F;
                GlStateManager.scalef(var6, var6, var6);
                GlStateManager.translatef(-64.0F, -64.0F, 0.0F);
                SavedMapData var7 = Items.FILLED_MAP.getSavedMapData(var3.getItem(), var1.world);
                GlStateManager.translatef(0.0F, 0.0F, -1.0F);
                if (var7 != null) {
                    this.minecraft.gameRenderer.getMapRenderer().draw(var7, true);
                }
            } else {
                TextureAtlasSprite var12 = null;
                if (var4 == Items.COMPASS) {
                    var12 = this.minecraft.getBlocksAtlas().getSprite(CompassSprite.name);
                    this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
                    if (var12 instanceof CompassSprite) {
                        CompassSprite var13 = (CompassSprite)var12;
                        double var8 = var13.angle;
                        double var10 = var13.angleDelta;
                        var13.angle = 0.0;
                        var13.angleDelta = 0.0;
                        var13.tick(var1.world, var1.x, var1.z, MathHelper.wrapDegrees(180 + var1.dir.getIdHorizontal() * 90), false, true);
                        var13.angle = var8;
                        var13.angleDelta = var10;
                    } else {
                        var12 = null;
                    }
                }

                GlStateManager.scalef(0.5F, 0.5F, 0.5F);
                if (!this.itemRenderer.isGui3d(var3.getItem()) || var4 instanceof SkullItem) {
                    GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
                }

                GlStateManager.pushLightingAttributes();
                Lighting.turnOn();
                this.itemRenderer.renderItemInHand(var3.getItem());
                Lighting.turnOff();
                GlStateManager.popAttributes();
                if (var12 != null && var12.getFrameCount() > 0) {
                    var12.tick();
                }
            }

            GlStateManager.enableLighting();
            GlStateManager.popMatrix();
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
                    GlStateManager.pushMatrix();
                    GlStateManager.translatef((float)var2 + 0.0F, (float)var4 + var1.height + 0.5F, (float)var6);
                    GL11.glNormal3f(0.0F, 1.0F, 0.0F);
                    GlStateManager.rotatef(-this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
                    GlStateManager.rotatef(this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
                    GlStateManager.scalef(-var9, -var9, var9);
                    GlStateManager.disableLighting();
                    GlStateManager.translatef(0.0F, 0.25F / var9, 0.0F);
                    GlStateManager.depthMask(false);
                    GlStateManager.enableBlend();
                    GlStateManager.blendFunc(770, 771);
                    Tesselator var15 = Tesselator.getInstance();
                    BufferBuilder var16 = var15.getBuffer();
                    GlStateManager.disableTexture();
                    var16.begin();
                    int var17 = var14.getWidth(var13) / 2;
                    var16.color(0.0F, 0.0F, 0.0F, 0.25F);
                    var16.vertex(-var17 - 1, -1.0, 0.0);
                    var16.vertex(-var17 - 1, 8.0, 0.0);
                    var16.vertex(var17 + 1, 8.0, 0.0);
                    var16.vertex(var17 + 1, -1.0, 0.0);
                    var15.end();
                    GlStateManager.enableTexture();
                    GlStateManager.depthMask(true);
                    var14.draw(var13, -var14.getWidth(var13) / 2, 0, 553648127);
                    GlStateManager.enableLighting();
                    GlStateManager.disableBlend();
                    GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GlStateManager.popMatrix();
                } else {
                    this.renderNameTag(var1, var13, var2, var4, var6, 64);
                }
            }
        }
    }
}

