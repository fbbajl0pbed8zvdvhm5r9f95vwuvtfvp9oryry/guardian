package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.texture.CompassSprite;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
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
public class ItemFrameRenderer extends EntityRenderer<ItemFrameEntity> {
    private static final Identifier MAP_BACKGROUND_LOCATION = new Identifier("textures/map/map_background.png");
    private final Minecraft minecraft = Minecraft.getInstance();
    private final ModelIdentifier NORMAL_ITEM_FRAME_LOCATION = new ModelIdentifier("item_frame", "normal");
    private final ModelIdentifier MAP_ITEM_FRAME_LOCATION = new ModelIdentifier("item_frame", "map");
    private ItemRenderer itemRenderer;

    public ItemFrameRenderer(EntityRenderDispatcher entityRenderDispatcher, ItemRenderer itemRenderer) {
        super(entityRenderDispatcher);
        this.itemRenderer = itemRenderer;
    }

    public void render(ItemFrameEntity itemFrameEntity, double d, double e, double f, float g, float h) {
        GlStateManager.pushMatrix();
        BlockPos blockPos = itemFrameEntity.getBlockPos();
        double i = blockPos.getX() - itemFrameEntity.x + d;
        double j = blockPos.getY() - itemFrameEntity.y + e;
        double k = blockPos.getZ() - itemFrameEntity.z + f;
        GlStateManager.translated(i + 0.5, j + 0.5, k + 0.5);
        GlStateManager.rotatef(180.0F - itemFrameEntity.yaw, 0.0F, 1.0F, 0.0F);
        this.dispatcher.textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
        BlockRenderDispatcher blockRenderDispatcher = this.minecraft.getBlockRenderDispatcher();
        ModelManager modelManager = blockRenderDispatcher.getModelShaper().getManager();
        BakedModel bakedModel;
        if (itemFrameEntity.getDisplayItem() != null && itemFrameEntity.getDisplayItem().getItem() == Items.FILLED_MAP) {
            bakedModel = modelManager.getModel(this.MAP_ITEM_FRAME_LOCATION);
        } else {
            bakedModel = modelManager.getModel(this.NORMAL_ITEM_FRAME_LOCATION);
        }

        GlStateManager.pushMatrix();
        GlStateManager.translatef(-0.5F, -0.5F, -0.5F);
        blockRenderDispatcher.getModelRenderer().render(bakedModel, 1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
        GlStateManager.translatef(0.0F, 0.0F, 0.4375F);
        this.renderDisplayItem(itemFrameEntity);
        GlStateManager.popMatrix();
        this.renderNameTag(itemFrameEntity, d + itemFrameEntity.dir.getOffsetX() * 0.3F, e - 0.25, f + itemFrameEntity.dir.getOffsetZ() * 0.3F);
    }

    protected Identifier getTextureLocation(ItemFrameEntity itemFrameEntity) {
        return null;
    }

    private void renderDisplayItem(ItemFrameEntity itemFrameEntity) {
        ItemStack itemStack = itemFrameEntity.getDisplayItem();
        if (itemStack != null) {
            ItemEntity itemEntity = new ItemEntity(itemFrameEntity.world, 0.0, 0.0, 0.0, itemStack);
            Item item = itemEntity.getItem().getItem();
            itemEntity.getItem().size = 1;
            itemEntity.bobOffset = 0.0F;
            GlStateManager.pushMatrix();
            GlStateManager.disableLighting();
            int i = itemFrameEntity.rotation();
            if (item == Items.FILLED_MAP) {
                i = i % 4 * 2;
            }

            GlStateManager.rotatef(i * 360.0F / 8.0F, 0.0F, 0.0F, 1.0F);
            if (item == Items.FILLED_MAP) {
                this.dispatcher.textureManager.bind(MAP_BACKGROUND_LOCATION);
                GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
                float f = 0.0078125F;
                GlStateManager.scalef(f, f, f);
                GlStateManager.translatef(-64.0F, -64.0F, 0.0F);
                SavedMapData savedMapData = Items.FILLED_MAP.getSavedMapData(itemEntity.getItem(), itemFrameEntity.world);
                GlStateManager.translatef(0.0F, 0.0F, -1.0F);
                if (savedMapData != null) {
                    this.minecraft.gameRenderer.getMapRenderer().draw(savedMapData, true);
                }
            } else {
                TextureAtlasSprite textureAtlasSprite = null;
                if (item == Items.COMPASS) {
                    textureAtlasSprite = this.minecraft.getBlocksAtlas().getSprite(CompassSprite.name);
                    this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
                    if (textureAtlasSprite instanceof CompassSprite) {
                        CompassSprite compassSprite = (CompassSprite)textureAtlasSprite;
                        double d = compassSprite.angle;
                        double e = compassSprite.angleDelta;
                        compassSprite.angle = 0.0;
                        compassSprite.angleDelta = 0.0;
                        compassSprite.tick(
                            itemFrameEntity.world,
                            itemFrameEntity.x,
                            itemFrameEntity.z,
                            MathHelper.wrapDegrees(180 + itemFrameEntity.dir.getIdHorizontal() * 90),
                            false,
                            true
                        );
                        compassSprite.angle = d;
                        compassSprite.angleDelta = e;
                    } else {
                        textureAtlasSprite = null;
                    }
                }

                GlStateManager.scalef(0.5F, 0.5F, 0.5F);
                if (!this.itemRenderer.isGui3d(itemEntity.getItem()) || item instanceof SkullItem) {
                    GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
                }

                GlStateManager.pushLightingAttributes();
                Lighting.turnOn();
                this.itemRenderer.renderItemInHand(itemEntity.getItem(), ModelTransformations.Type.FIXED);
                Lighting.turnOff();
                GlStateManager.popAttributes();
                if (textureAtlasSprite != null && textureAtlasSprite.getFrameCount() > 0) {
                    textureAtlasSprite.tick();
                }
            }

            GlStateManager.enableLighting();
            GlStateManager.popMatrix();
        }
    }

    protected void renderNameTag(ItemFrameEntity itemFrameEntity, double d, double e, double f) {
        if (Minecraft.isDisplayGui()
            && itemFrameEntity.getDisplayItem() != null
            && itemFrameEntity.getDisplayItem().hasCustomHoverName()
            && this.dispatcher.targetEntity == itemFrameEntity) {
            float g = 1.6F;
            float h = 0.016666668F * g;
            double i = itemFrameEntity.squaredDistanceTo(this.dispatcher.camera);
            float j = itemFrameEntity.isSneaking() ? 32.0F : 64.0F;
            if (i < j * j) {
                String string = itemFrameEntity.getDisplayItem().getHoverName();
                if (itemFrameEntity.isSneaking()) {
                    TextRenderer textRenderer = this.getTextRenderer();
                    GlStateManager.pushMatrix();
                    GlStateManager.translatef((float)d + 0.0F, (float)e + itemFrameEntity.height + 0.5F, (float)f);
                    GL11.glNormal3f(0.0F, 1.0F, 0.0F);
                    GlStateManager.rotatef(-this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
                    GlStateManager.rotatef(this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
                    GlStateManager.scalef(-h, -h, h);
                    GlStateManager.disableLighting();
                    GlStateManager.translatef(0.0F, 0.25F / h, 0.0F);
                    GlStateManager.depthMask(false);
                    GlStateManager.enableBlend();
                    GlStateManager.blendFunc(770, 771);
                    Tesselator tesselator = Tesselator.getInstance();
                    BufferBuilder bufferBuilder = tesselator.getBuffer();
                    int k = textRenderer.getWidth(string) / 2;
                    GlStateManager.disableTexture();
                    bufferBuilder.begin(7, DefaultVertexFormat.POSITION_COLOR);
                    bufferBuilder.vertex(-k - 1, -1.0, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).nextVertex();
                    bufferBuilder.vertex(-k - 1, 8.0, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).nextVertex();
                    bufferBuilder.vertex(k + 1, 8.0, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).nextVertex();
                    bufferBuilder.vertex(k + 1, -1.0, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).nextVertex();
                    tesselator.end();
                    GlStateManager.enableTexture();
                    GlStateManager.depthMask(true);
                    textRenderer.draw(string, -textRenderer.getWidth(string) / 2, 0, 553648127);
                    GlStateManager.enableLighting();
                    GlStateManager.disableBlend();
                    GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GlStateManager.popMatrix();
                } else {
                    this.renderNameTag(itemFrameEntity, string, d, e, f, 64);
                }
            }
        }
    }
}

