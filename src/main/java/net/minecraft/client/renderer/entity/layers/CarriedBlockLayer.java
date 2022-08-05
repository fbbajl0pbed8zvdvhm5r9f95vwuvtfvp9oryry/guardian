package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EndermanModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class CarriedBlockLayer extends RenderLayer<EnderMan, EndermanModel<EnderMan>> {
    private final BlockRenderDispatcher blockRenderer;

    public CarriedBlockLayer(RenderLayerParent<EnderMan, EndermanModel<EnderMan>> renderLayerParent, BlockRenderDispatcher blockRenderDispatcher) {
        super(renderLayerParent);
        this.blockRenderer = blockRenderDispatcher;
    }

    public void render(
        PoseStack matrixStack,
        MultiBufferSource buffer,
        int packedLight,
        EnderMan livingEntity,
        float limbSwing,
        float limbSwingAmount,
        float partialTicks,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
        BlockState blockState = livingEntity.getCarriedBlock();
        if (blockState != null) {
            matrixStack.pushPose();
            matrixStack.translate(0.0, 0.6875, -0.75);
            matrixStack.mulPose(Vector3f.XP.rotationDegrees(20.0F));
            matrixStack.mulPose(Vector3f.YP.rotationDegrees(45.0F));
            matrixStack.translate(0.25, 0.1875, 0.25);
            float f = 0.5F;
            matrixStack.scale(-0.5F, -0.5F, 0.5F);
            matrixStack.mulPose(Vector3f.YP.rotationDegrees(90.0F));
            this.blockRenderer.renderSingleBlock(blockState, matrixStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
            matrixStack.popPose();
        }
    }
}

