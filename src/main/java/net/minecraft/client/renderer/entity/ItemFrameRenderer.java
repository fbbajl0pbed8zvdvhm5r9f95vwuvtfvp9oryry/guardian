package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class ItemFrameRenderer<T extends ItemFrame> extends EntityRenderer<T> {
    private static final ModelResourceLocation FRAME_LOCATION = new ModelResourceLocation("item_frame", "map=false");
    private static final ModelResourceLocation MAP_FRAME_LOCATION = new ModelResourceLocation("item_frame", "map=true");
    private static final ModelResourceLocation GLOW_FRAME_LOCATION = new ModelResourceLocation("glow_item_frame", "map=false");
    private static final ModelResourceLocation GLOW_MAP_FRAME_LOCATION = new ModelResourceLocation("glow_item_frame", "map=true");
    public static final int GLOW_FRAME_BRIGHTNESS = 5;
    public static final int BRIGHT_MAP_LIGHT_ADJUSTMENT = 30;
    private final Minecraft minecraft = Minecraft.getInstance();
    private final ItemRenderer itemRenderer;

    public ItemFrameRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    protected int getBlockLightLevel(T itemFrame, BlockPos blockPos) {
        return itemFrame.getType() == EntityType.GLOW_ITEM_FRAME
            ? Math.max(5, super.getBlockLightLevel(itemFrame, blockPos))
            : super.getBlockLightLevel(itemFrame, blockPos);
    }

    public void render(T entity, float entityYaw, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, matrixStack, buffer, packedLight);
        matrixStack.pushPose();
        Direction direction = entity.getDirection();
        Vec3 vec3 = this.getRenderOffset(entity, partialTicks);
        matrixStack.translate(-vec3.x(), -vec3.y(), -vec3.z());
        double d = 0.46875;
        matrixStack.translate(direction.getStepX() * 0.46875, direction.getStepY() * 0.46875, direction.getStepZ() * 0.46875);
        matrixStack.mulPose(Vector3f.XP.rotationDegrees(entity.getXRot()));
        matrixStack.mulPose(Vector3f.YP.rotationDegrees(180.0F - entity.getYRot()));
        boolean bl = entity.isInvisible();
        ItemStack itemStack = entity.getItem();
        if (!bl) {
            BlockRenderDispatcher blockRenderDispatcher = this.minecraft.getBlockRenderer();
            ModelManager modelManager = blockRenderDispatcher.getBlockModelShaper().getModelManager();
            ModelResourceLocation modelResourceLocation = this.getFrameModelResourceLoc(entity, itemStack);
            matrixStack.pushPose();
            matrixStack.translate(-0.5, -0.5, -0.5);
            blockRenderDispatcher.getModelRenderer()
                .renderModel(
                    matrixStack.last(),
                    buffer.getBuffer(Sheets.solidBlockSheet()),
                    null,
                    modelManager.getModel(modelResourceLocation),
                    1.0F,
                    1.0F,
                    1.0F,
                    packedLight,
                    OverlayTexture.NO_OVERLAY
                );
            matrixStack.popPose();
        }

        if (!itemStack.isEmpty()) {
            boolean bl2 = itemStack.is(Items.FILLED_MAP);
            if (bl) {
                matrixStack.translate(0.0, 0.0, 0.5);
            } else {
                matrixStack.translate(0.0, 0.0, 0.4375);
            }

            int i = bl2 ? entity.getRotation() % 4 * 2 : entity.getRotation();
            matrixStack.mulPose(Vector3f.ZP.rotationDegrees(i * 360.0F / 8.0F));
            if (bl2) {
                matrixStack.mulPose(Vector3f.ZP.rotationDegrees(180.0F));
                float f = 0.0078125F;
                matrixStack.scale(0.0078125F, 0.0078125F, 0.0078125F);
                matrixStack.translate(-64.0, -64.0, 0.0);
                Integer integer = MapItem.getMapId(itemStack);
                MapItemSavedData mapItemSavedData = MapItem.getSavedData(integer, entity.level);
                matrixStack.translate(0.0, 0.0, -1.0);
                if (mapItemSavedData != null) {
                    int j = this.getLightVal(entity, 15728850, packedLight);
                    this.minecraft.gameRenderer.getMapRenderer().render(matrixStack, buffer, integer, mapItemSavedData, true, j);
                }
            } else {
                int k = this.getLightVal(entity, 15728880, packedLight);
                matrixStack.scale(0.5F, 0.5F, 0.5F);
                this.itemRenderer
                    .renderStatic(itemStack, ItemTransforms.TransformType.FIXED, k, OverlayTexture.NO_OVERLAY, matrixStack, buffer, entity.getId());
            }
        }

        matrixStack.popPose();
    }

    private int getLightVal(T itemFrame, int i, int j) {
        return itemFrame.getType() == EntityType.GLOW_ITEM_FRAME ? i : j;
    }

    private ModelResourceLocation getFrameModelResourceLoc(T itemFrame, ItemStack itemStack) {
        boolean bl = itemFrame.getType() == EntityType.GLOW_ITEM_FRAME;
        if (itemStack.is(Items.FILLED_MAP)) {
            return bl ? GLOW_MAP_FRAME_LOCATION : MAP_FRAME_LOCATION;
        } else {
            return bl ? GLOW_FRAME_LOCATION : FRAME_LOCATION;
        }
    }

    public Vec3 getRenderOffset(T entity, float partialTicks) {
        return new Vec3(entity.getDirection().getStepX() * 0.3F, -0.25, entity.getDirection().getStepZ() * 0.3F);
    }

    /**
     * Returns the location of an entity's texture.
     */
    public ResourceLocation getTextureLocation(T entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    protected boolean shouldShowName(T entity) {
        if (Minecraft.renderNames()
            && !entity.getItem().isEmpty()
            && entity.getItem().hasCustomHoverName()
            && this.entityRenderDispatcher.crosshairPickEntity == entity) {
            double d = this.entityRenderDispatcher.distanceToSqr(entity);
            float f = entity.isDiscrete() ? 32.0F : 64.0F;
            return d < f * f;
        } else {
            return false;
        }
    }

    protected void renderNameTag(T entity, Component displayName, PoseStack matrixStack, MultiBufferSource buffer, int packedLight) {
        super.renderNameTag(entity, entity.getItem().getHoverName(), matrixStack, buffer, packedLight);
    }
}

