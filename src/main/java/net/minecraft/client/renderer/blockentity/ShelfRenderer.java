package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.HashCommon;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ShelfBlock;
import net.minecraft.world.level.block.entity.ShelfBlockEntity;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class ShelfRenderer implements BlockEntityRenderer<ShelfBlockEntity> {
    private static final float ITEM_SIZE = 0.25F;
    private final ItemRenderer itemRenderer;

    public ShelfRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.itemRenderer();
    }

    public void render(ShelfBlockEntity shelfBlockEntity, float f, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int j, Vec3 vec3) {
        Direction direction = shelfBlockEntity.getBlockState().getValue(ShelfBlock.FACING);
        NonNullList<ItemStack> nonNullList = shelfBlockEntity.getItems();
        int k = HashCommon.long2int(shelfBlockEntity.getBlockPos().asLong());
        float g = direction.getAxis().isHorizontal() ? 180.0F - direction.toYRot() : 180.0F;

        for (int l = 0; l < nonNullList.size(); l++) {
            ItemStack itemStack = nonNullList.get(l);
            if (!itemStack.isEmpty()) {
                this.renderItem(shelfBlockEntity, poseStack, multiBufferSource, i, j, l, shelfBlockEntity.getBlockPos(), direction, g, itemStack, k);
            }
        }
    }

    private void renderItem(
        ShelfBlockEntity shelfBlockEntity,
        PoseStack poseStack,
        MultiBufferSource multiBufferSource,
        int i,
        int j,
        int k,
        BlockPos blockPos,
        Direction direction,
        float f,
        ItemStack itemStack,
        int l
    ) {
        float g = (1 - k) * 0.3125F;
        Vec3 vec3 = new Vec3(g, -0.25, 0.25);
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(f));
        poseStack.translate(vec3);
        poseStack.scale(0.25F, 0.25F, 0.25F);
        Vec3 vec32 = blockPos.getCenter().add(vec3.yRot(f * (float) (Math.PI / 180.0)));
        ItemOwner itemOwner = ItemOwner.custom(vec32, direction.getOpposite(), shelfBlockEntity.getLevel());
        this.itemRenderer
            .renderUpwardsFrom(itemOwner, itemStack, ItemDisplayContext.FIXED, poseStack, multiBufferSource, shelfBlockEntity.getLevel(), i, j, l + k);
        poseStack.popPose();
    }
}

