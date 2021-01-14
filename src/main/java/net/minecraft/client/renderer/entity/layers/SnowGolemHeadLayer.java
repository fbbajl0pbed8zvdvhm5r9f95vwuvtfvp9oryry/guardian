package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.SnowGolemModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

@Environment(EnvType.CLIENT)
public class SnowGolemHeadLayer extends RenderLayer<SnowGolem, SnowGolemModel<SnowGolem>> {
    public SnowGolemHeadLayer(RenderLayerParent<SnowGolem, SnowGolemModel<SnowGolem>> renderLayerParent) {
        super(renderLayerParent);
    }

    public void render(
        PoseStack matrixStack,
        MultiBufferSource buffer,
        int packedLight,
        SnowGolem livingEntity,
        float limbSwing,
        float limbSwingAmount,
        float partialTicks,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
        if (!livingEntity.isInvisible() && livingEntity.hasPumpkin()) {
            matrixStack.pushPose();
            this.getParentModel().getHead().translateAndRotate(matrixStack);
            float f = 0.625F;
            matrixStack.translate(0.0, -0.34375, 0.0);
            matrixStack.mulPose(Vector3f.YP.rotationDegrees(180.0F));
            matrixStack.scale(0.625F, -0.625F, -0.625F);
            ItemStack itemStack = new ItemStack(Blocks.CARVED_PUMPKIN);
            Minecraft.getInstance()
                .getItemRenderer()
                .renderStatic(
                    livingEntity,
                    itemStack,
                    ItemTransforms.TransformType.HEAD,
                    false,
                    matrixStack,
                    buffer,
                    livingEntity.level,
                    packedLight,
                    LivingEntityRenderer.getOverlayCoords(livingEntity, 0.0F)
                );
            matrixStack.popPose();
        }
    }
}

