package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class ItemInHandLayer<T extends LivingEntity, M extends EntityModel<T> & ArmedModel> extends RenderLayer<T, M> {
    private final ItemInHandRenderer itemInHandRenderer;

    public ItemInHandLayer(RenderLayerParent<T, M> renderLayerParent, ItemInHandRenderer itemInHandRenderer) {
        super(renderLayerParent);
        this.itemInHandRenderer = itemInHandRenderer;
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
        boolean bl = livingEntity.getMainArm() == HumanoidArm.RIGHT;
        ItemStack itemStack = bl ? livingEntity.getOffhandItem() : livingEntity.getMainHandItem();
        ItemStack itemStack2 = bl ? livingEntity.getMainHandItem() : livingEntity.getOffhandItem();
        if (!itemStack.isEmpty() || !itemStack2.isEmpty()) {
            matrixStack.pushPose();
            if (this.getParentModel().young) {
                float f = 0.5F;
                matrixStack.translate(0.0, 0.75, 0.0);
                matrixStack.scale(0.5F, 0.5F, 0.5F);
            }

            this.renderArmWithItem(
                livingEntity, itemStack2, ItemTransforms.TransformType.THIRD_PERSON_RIGHT_HAND, HumanoidArm.RIGHT, matrixStack, buffer, packedLight
            );
            this.renderArmWithItem(
                livingEntity, itemStack, ItemTransforms.TransformType.THIRD_PERSON_LEFT_HAND, HumanoidArm.LEFT, matrixStack, buffer, packedLight
            );
            matrixStack.popPose();
        }
    }

    protected void renderArmWithItem(
        LivingEntity livingEntity,
        ItemStack itemStack,
        ItemTransforms.TransformType transformType,
        HumanoidArm arm,
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight
    ) {
        if (!itemStack.isEmpty()) {
            poseStack.pushPose();
            this.getParentModel().translateToHand(arm, poseStack);
            poseStack.mulPose(Vector3f.XP.rotationDegrees(-90.0F));
            poseStack.mulPose(Vector3f.YP.rotationDegrees(180.0F));
            boolean bl = arm == HumanoidArm.LEFT;
            poseStack.translate((bl ? -1 : 1) / 16.0F, 0.125, -0.625);
            this.itemInHandRenderer.renderItem(livingEntity, itemStack, transformType, bl, poseStack, buffer, packedLight);
            poseStack.popPose();
        }
    }
}

