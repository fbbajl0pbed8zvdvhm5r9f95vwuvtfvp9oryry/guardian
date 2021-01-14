package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class ItemEntityRenderer extends EntityRenderer<ItemEntity> {
    private final ItemRenderer itemRenderer;
    private final Random random = new Random();

    public ItemEntityRenderer(EntityRenderDispatcher entityRenderDispatcher, ItemRenderer itemRenderer) {
        super(entityRenderDispatcher);
        this.itemRenderer = itemRenderer;
        this.shadowRadius = 0.15F;
        this.shadowStrength = 0.75F;
    }

    private int getRenderAmount(ItemStack stack) {
        int i = 1;
        if (stack.getCount() > 48) {
            i = 5;
        } else if (stack.getCount() > 32) {
            i = 4;
        } else if (stack.getCount() > 16) {
            i = 3;
        } else if (stack.getCount() > 1) {
            i = 2;
        }

        return i;
    }

    public void render(ItemEntity entity, float entityYaw, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int packedLight) {
        matrixStack.pushPose();
        ItemStack itemStack = entity.getItem();
        int i = itemStack.isEmpty() ? 187 : Item.getId(itemStack.getItem()) + itemStack.getDamageValue();
        this.random.setSeed(i);
        BakedModel bakedModel = this.itemRenderer.getModel(itemStack, entity.level, null);
        boolean bl = bakedModel.isGui3d();
        int j = this.getRenderAmount(itemStack);
        float f = 0.25F;
        float g = Mth.sin((entity.getAge() + partialTicks) / 10.0F + entity.bobOffs) * 0.1F + 0.1F;
        float h = bakedModel.getTransforms().getTransform(ItemTransforms.TransformType.GROUND).scale.y();
        matrixStack.translate(0.0, g + 0.25F * h, 0.0);
        float k = entity.getSpin(partialTicks);
        matrixStack.mulPose(Vector3f.YP.rotation(k));
        float l = bakedModel.getTransforms().ground.scale.x();
        float m = bakedModel.getTransforms().ground.scale.y();
        float n = bakedModel.getTransforms().ground.scale.z();
        if (!bl) {
            float o = -0.0F * (j - 1) * 0.5F * l;
            float p = -0.0F * (j - 1) * 0.5F * m;
            float q = -0.09375F * (j - 1) * 0.5F * n;
            matrixStack.translate(o, p, q);
        }

        for (int r = 0; r < j; r++) {
            matrixStack.pushPose();
            if (r > 0) {
                if (bl) {
                    float s = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                    float t = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                    float u = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                    matrixStack.translate(s, t, u);
                } else {
                    float v = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F;
                    float w = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F;
                    matrixStack.translate(v, w, 0.0);
                }
            }

            this.itemRenderer
                .render(itemStack, ItemTransforms.TransformType.GROUND, false, matrixStack, buffer, packedLight, OverlayTexture.NO_OVERLAY, bakedModel);
            matrixStack.popPose();
            if (!bl) {
                matrixStack.translate(0.0F * l, 0.0F * m, 0.09375F * n);
            }
        }

        matrixStack.popPose();
        super.render(entity, entityYaw, partialTicks, matrixStack, buffer, packedLight);
    }

    /**
     * Returns the location of an entity's texture.
     */
    public ResourceLocation getTextureLocation(ItemEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}

