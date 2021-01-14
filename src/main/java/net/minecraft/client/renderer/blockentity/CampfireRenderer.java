package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;

@Environment(EnvType.CLIENT)
public class CampfireRenderer extends BlockEntityRenderer<CampfireBlockEntity> {
    public CampfireRenderer(BlockEntityRenderDispatcher blockEntityRenderDispatcher) {
        super(blockEntityRenderDispatcher);
    }

    public void render(
        CampfireBlockEntity blockEntity, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay
    ) {
        Direction direction = blockEntity.getBlockState().getValue(CampfireBlock.FACING);
        NonNullList<ItemStack> nonNullList = blockEntity.getItems();

        for (int i = 0; i < nonNullList.size(); i++) {
            ItemStack itemStack = nonNullList.get(i);
            if (itemStack != ItemStack.EMPTY) {
                matrixStack.pushPose();
                matrixStack.translate(0.5, 0.44921875, 0.5);
                Direction direction2 = Direction.from2DDataValue((i + direction.get2DDataValue()) % 4);
                float f = -direction2.toYRot();
                matrixStack.mulPose(Vector3f.YP.rotationDegrees(f));
                matrixStack.mulPose(Vector3f.XP.rotationDegrees(90.0F));
                matrixStack.translate(-0.3125, -0.3125, 0.0);
                matrixStack.scale(0.375F, 0.375F, 0.375F);
                Minecraft.getInstance()
                    .getItemRenderer()
                    .renderStatic(itemStack, ItemTransforms.TransformType.FIXED, combinedLight, combinedOverlay, matrixStack, buffer);
                matrixStack.popPose();
            }
        }
    }
}

