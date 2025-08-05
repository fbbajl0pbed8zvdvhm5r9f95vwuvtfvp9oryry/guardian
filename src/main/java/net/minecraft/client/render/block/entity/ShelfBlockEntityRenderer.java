package net.minecraft.client.render.block.entity;

import it.unimi.dsi.fastutil.HashCommon;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.ShelfBlock;
import net.minecraft.block.entity.ShelfBlockEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.HeldItemContext;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class ShelfBlockEntityRenderer implements BlockEntityRenderer<ShelfBlockEntity> {
    private static final float field_61792 = 0.25F;
    private final ItemRenderer itemRenderer;

    public ShelfBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.itemRenderer = context.itemRenderer();
    }

    public void render(
        ShelfBlockEntity shelfBlockEntity, float f, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, int j, Vec3d vec3d
    ) {
        Direction direction = shelfBlockEntity.getCachedState().get(ShelfBlock.FACING);
        DefaultedList<ItemStack> defaultedList = shelfBlockEntity.getHeldStacks();
        int k = HashCommon.long2int(shelfBlockEntity.getPos().asLong());
        float g = direction.getAxis().isHorizontal() ? 180.0F - direction.getPositiveHorizontalDegrees() : 180.0F;

        for (int l = 0; l < defaultedList.size(); l++) {
            ItemStack itemStack = defaultedList.get(l);
            if (!itemStack.isEmpty()) {
                this.renderItem(shelfBlockEntity, matrixStack, vertexConsumerProvider, i, j, l, shelfBlockEntity.getPos(), direction, g, itemStack, k);
            }
        }
    }

    private void renderItem(
        ShelfBlockEntity entity,
        MatrixStack matrices,
        VertexConsumerProvider vertexConsumers,
        int light,
        int overlay,
        int itemIndex,
        BlockPos pos,
        Direction facing,
        float horizontalRotationDegrees,
        ItemStack stack,
        int seed
    ) {
        float f = (1 - itemIndex) * 0.3125F;
        Vec3d vec3d = new Vec3d(f, -0.25, 0.25);
        matrices.push();
        matrices.translate(0.5F, 0.5F, 0.5F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(horizontalRotationDegrees));
        matrices.translate(vec3d);
        matrices.scale(0.25F, 0.25F, 0.25F);
        Vec3d vec3d2 = pos.toCenterPos().add(vec3d.rotateY(horizontalRotationDegrees * (float) (Math.PI / 180.0)));
        HeldItemContext heldItemContext = HeldItemContext.of(vec3d2, facing.getOpposite(), entity.getWorld());
        this.itemRenderer
            .renderItemOffsetUpward(
                heldItemContext, stack, ItemDisplayContext.FIXED, matrices, vertexConsumers, entity.getWorld(), light, overlay, seed + itemIndex
            );
        matrices.pop();
    }
}

