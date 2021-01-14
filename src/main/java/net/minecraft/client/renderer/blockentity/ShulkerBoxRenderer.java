package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ShulkerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class ShulkerBoxRenderer extends BlockEntityRenderer<ShulkerBoxBlockEntity> {
    private final ShulkerModel<?> model;

    public ShulkerBoxRenderer(ShulkerModel<?> shulkerModel, BlockEntityRenderDispatcher blockEntityRenderDispatcher) {
        super(blockEntityRenderDispatcher);
        this.model = shulkerModel;
    }

    public void render(
        ShulkerBoxBlockEntity blockEntity, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay
    ) {
        Direction direction = Direction.UP;
        if (blockEntity.hasLevel()) {
            BlockState blockState = blockEntity.getLevel().getBlockState(blockEntity.getBlockPos());
            if (blockState.getBlock() instanceof ShulkerBoxBlock) {
                direction = blockState.getValue(ShulkerBoxBlock.FACING);
            }
        }

        DyeColor dyeColor = blockEntity.getColor();
        Material material;
        if (dyeColor == null) {
            material = Sheets.DEFAULT_SHULKER_TEXTURE_LOCATION;
        } else {
            material = Sheets.SHULKER_TEXTURE_LOCATION.get(dyeColor.getId());
        }

        matrixStack.pushPose();
        matrixStack.translate(0.5, 0.5, 0.5);
        float f = 0.9995F;
        matrixStack.scale(0.9995F, 0.9995F, 0.9995F);
        matrixStack.mulPose(direction.getRotation());
        matrixStack.scale(1.0F, -1.0F, -1.0F);
        matrixStack.translate(0.0, -1.0, 0.0);
        VertexConsumer vertexConsumer = material.buffer(buffer, RenderType::entityCutoutNoCull);
        this.model.getBase().render(matrixStack, vertexConsumer, combinedLight, combinedOverlay);
        matrixStack.translate(0.0, -blockEntity.getProgress(partialTicks) * 0.5F, 0.0);
        matrixStack.mulPose(Vector3f.YP.rotationDegrees(270.0F * blockEntity.getProgress(partialTicks)));
        this.model.getLid().render(matrixStack, vertexConsumer, combinedLight, combinedOverlay);
        matrixStack.popPose();
    }
}

