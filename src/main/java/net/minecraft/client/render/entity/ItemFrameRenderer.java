package net.minecraft.client.render.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.texture.TextureAtlas;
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
import net.minecraft.world.map.SavedMapData;

@Environment(EnvType.CLIENT)
public class ItemFrameRenderer extends EntityRenderer<ItemFrameEntity> {
    private static final Identifier MAP_BACKGROUND_LOCATION = new Identifier("textures/map/map_background.png");
    private final Minecraft minecraft = Minecraft.getInstance();
    private final ModelIdentifier NORMAL_ITEM_FRAME_LOCATION = new ModelIdentifier("item_frame", "normal");
    private final ModelIdentifier MAP_ITEM_FRAME_LOCATION = new ModelIdentifier("item_frame", "map");
    private final ItemRenderer itemRenderer;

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
        if (!itemFrameEntity.getDisplayItem().isEmpty() && itemFrameEntity.getDisplayItem().getItem() == Items.FILLED_MAP) {
            bakedModel = modelManager.getModel(this.MAP_ITEM_FRAME_LOCATION);
        } else {
            bakedModel = modelManager.getModel(this.NORMAL_ITEM_FRAME_LOCATION);
        }

        GlStateManager.pushMatrix();
        GlStateManager.translatef(-0.5F, -0.5F, -0.5F);
        if (this.solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(itemFrameEntity));
        }

        blockRenderDispatcher.getModelRenderer().render(bakedModel, 1.0F, 1.0F, 1.0F, 1.0F);
        if (this.solidRender) {
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.disableColorMaterial();
        }

        GlStateManager.popMatrix();
        GlStateManager.translatef(0.0F, 0.0F, 0.4375F);
        this.renderDisplayItem(itemFrameEntity);
        GlStateManager.popMatrix();
        this.renderNameTag(itemFrameEntity, d + itemFrameEntity.dir.getOffsetX() * 0.3F, e - 0.25, f + itemFrameEntity.dir.getOffsetZ() * 0.3F);
    }

    @Nullable
    protected Identifier getTextureLocation(ItemFrameEntity itemFrameEntity) {
        return null;
    }

    private void renderDisplayItem(ItemFrameEntity itemFrameEntity) {
        ItemStack itemStack = itemFrameEntity.getDisplayItem();
        if (!itemStack.isEmpty()) {
            ItemEntity itemEntity = new ItemEntity(itemFrameEntity.world, 0.0, 0.0, 0.0, itemStack);
            Item item = itemEntity.getItem().getItem();
            itemEntity.getItem().setSize(1);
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
                GlStateManager.scalef(0.0078125F, 0.0078125F, 0.0078125F);
                GlStateManager.translatef(-64.0F, -64.0F, 0.0F);
                SavedMapData savedMapData = Items.FILLED_MAP.getSavedMapData(itemEntity.getItem(), itemFrameEntity.world);
                GlStateManager.translatef(0.0F, 0.0F, -1.0F);
                if (savedMapData != null) {
                    this.minecraft.gameRenderer.getMapRenderer().draw(savedMapData, true);
                }
            } else {
                GlStateManager.scalef(0.5F, 0.5F, 0.5F);
                if (!this.itemRenderer.isGui3d(itemEntity.getItem()) || item instanceof SkullItem) {
                    GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
                }

                GlStateManager.pushLightingAttributes();
                Lighting.turnOn();
                this.itemRenderer.renderItemInHand(itemEntity.getItem(), ModelTransformations.Type.FIXED);
                Lighting.turnOff();
                GlStateManager.popAttributes();
            }

            GlStateManager.enableLighting();
            GlStateManager.popMatrix();
        }
    }

    protected void renderNameTag(ItemFrameEntity itemFrameEntity, double d, double e, double f) {
        if (Minecraft.isDisplayGui()
            && !itemFrameEntity.getDisplayItem().isEmpty()
            && itemFrameEntity.getDisplayItem().hasCustomHoverName()
            && this.dispatcher.targetEntity == itemFrameEntity) {
            double g = itemFrameEntity.squaredDistanceTo(this.dispatcher.camera);
            float h = itemFrameEntity.isSneaking() ? 32.0F : 64.0F;
            if (!(g >= h * h)) {
                String string = itemFrameEntity.getDisplayItem().getHoverName();
                this.renderNameTag(itemFrameEntity, string, d, e, f, 64);
            }
        }
    }
}

