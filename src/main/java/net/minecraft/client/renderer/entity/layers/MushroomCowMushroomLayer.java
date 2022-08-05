package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class MushroomCowMushroomLayer<T extends MushroomCow> extends RenderLayer<T, CowModel<T>> {
    private final BlockRenderDispatcher blockRenderer;

    public MushroomCowMushroomLayer(RenderLayerParent<T, CowModel<T>> renderLayerParent, BlockRenderDispatcher blockRenderDispatcher) {
        super(renderLayerParent);
        this.blockRenderer = blockRenderDispatcher;
    }

    public void render(
        PoseStack matrixStack,
        MultiBufferSource buffer,
        int packedLight,
        T livingEntity,
        float limbSwing,
        float limbSwingAmount,
        float partialTicks,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
        if (!livingEntity.isBaby()) {
            Minecraft minecraft = Minecraft.getInstance();
            boolean bl = minecraft.shouldEntityAppearGlowing(livingEntity) && livingEntity.isInvisible();
            if (!livingEntity.isInvisible() || bl) {
                BlockState blockState = livingEntity.getMushroomType().getBlockState();
                int i = LivingEntityRenderer.getOverlayCoords(livingEntity, 0.0F);
                BakedModel bakedModel = this.blockRenderer.getBlockModel(blockState);
                matrixStack.pushPose();
                matrixStack.translate(0.2F, -0.35F, 0.5);
                matrixStack.mulPose(Vector3f.YP.rotationDegrees(-48.0F));
                matrixStack.scale(-1.0F, -1.0F, 1.0F);
                matrixStack.translate(-0.5, -0.5, -0.5);
                this.renderMushroomBlock(matrixStack, buffer, packedLight, bl, blockState, i, bakedModel);
                matrixStack.popPose();
                matrixStack.pushPose();
                matrixStack.translate(0.2F, -0.35F, 0.5);
                matrixStack.mulPose(Vector3f.YP.rotationDegrees(42.0F));
                matrixStack.translate(0.1F, 0.0, -0.6F);
                matrixStack.mulPose(Vector3f.YP.rotationDegrees(-48.0F));
                matrixStack.scale(-1.0F, -1.0F, 1.0F);
                matrixStack.translate(-0.5, -0.5, -0.5);
                this.renderMushroomBlock(matrixStack, buffer, packedLight, bl, blockState, i, bakedModel);
                matrixStack.popPose();
                matrixStack.pushPose();
                this.getParentModel().getHead().translateAndRotate(matrixStack);
                matrixStack.translate(0.0, -0.7F, -0.2F);
                matrixStack.mulPose(Vector3f.YP.rotationDegrees(-78.0F));
                matrixStack.scale(-1.0F, -1.0F, 1.0F);
                matrixStack.translate(-0.5, -0.5, -0.5);
                this.renderMushroomBlock(matrixStack, buffer, packedLight, bl, blockState, i, bakedModel);
                matrixStack.popPose();
            }
        }
    }

    private void renderMushroomBlock(
        PoseStack poseStack, MultiBufferSource buffer, int packedLight, boolean outlineOnly, BlockState state, int packedOverlay, BakedModel model
    ) {
        if (outlineOnly) {
            this.blockRenderer
                .getModelRenderer()
                .renderModel(
                    poseStack.last(),
                    buffer.getBuffer(RenderType.outline(TextureAtlas.LOCATION_BLOCKS)),
                    state,
                    model,
                    0.0F,
                    0.0F,
                    0.0F,
                    packedLight,
                    packedOverlay
                );
        } else {
            this.blockRenderer.renderSingleBlock(state, poseStack, buffer, packedLight, packedOverlay);
        }
    }
}

