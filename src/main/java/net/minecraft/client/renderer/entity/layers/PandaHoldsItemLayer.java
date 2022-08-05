package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.PandaModel;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class PandaHoldsItemLayer extends RenderLayer<Panda, PandaModel<Panda>> {
    private final ItemInHandRenderer itemInHandRenderer;

    public PandaHoldsItemLayer(RenderLayerParent<Panda, PandaModel<Panda>> renderLayerParent, ItemInHandRenderer itemInHandRenderer) {
        super(renderLayerParent);
        this.itemInHandRenderer = itemInHandRenderer;
    }

    public void render(
        PoseStack matrixStack,
        MultiBufferSource buffer,
        int packedLight,
        Panda livingEntity,
        float limbSwing,
        float limbSwingAmount,
        float partialTicks,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
        ItemStack itemStack = livingEntity.getItemBySlot(EquipmentSlot.MAINHAND);
        if (livingEntity.isSitting() && !livingEntity.isScared()) {
            float f = -0.6F;
            float g = 1.4F;
            if (livingEntity.isEating()) {
                f -= 0.2F * Mth.sin(ageInTicks * 0.6F) + 0.2F;
                g -= 0.09F * Mth.sin(ageInTicks * 0.6F);
            }

            matrixStack.pushPose();
            matrixStack.translate(0.1F, g, f);
            this.itemInHandRenderer.renderItem(livingEntity, itemStack, ItemTransforms.TransformType.GROUND, false, matrixStack, buffer, packedLight);
            matrixStack.popPose();
        }
    }
}

