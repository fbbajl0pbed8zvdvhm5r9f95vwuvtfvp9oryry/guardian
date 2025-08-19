package net.minecraft.client.render.block.entity;

import it.unimi.dsi.fastutil.HashCommon;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.ShelfBlock;
import net.minecraft.block.entity.ShelfBlockEntity;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.HeldItemContext;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class ShelfBlockEntityRenderer implements BlockEntityRenderer<ShelfBlockEntity> {
    private static final float field_61792 = 0.25F;
    private static final float field_62046 = -0.125F;
    private final ItemRenderer itemRenderer;

    public ShelfBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.itemRenderer = context.itemRenderer();
    }

    public void render(
        ShelfBlockEntity shelfBlockEntity,
        float f,
        MatrixStack matrixStack,
        int i,
        int j,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand,
        OrderedRenderCommandQueue orderedRenderCommandQueue
    ) {
        Direction direction = shelfBlockEntity.getCachedState().get(ShelfBlock.FACING);
        DefaultedList<ItemStack> defaultedList = shelfBlockEntity.getHeldStacks();
        int k = HashCommon.long2int(shelfBlockEntity.getPos().asLong());
        float g = direction.getAxis().isHorizontal() ? -direction.getPositiveHorizontalDegrees() : 180.0F;

        for (int l = 0; l < defaultedList.size(); l++) {
            ItemStack itemStack = defaultedList.get(l);
            if (!itemStack.isEmpty()) {
                this.renderItem(shelfBlockEntity, matrixStack, orderedRenderCommandQueue, i, j, l, g, itemStack, k);
            }
        }
    }

    private void renderItem(
        ShelfBlockEntity entity,
        MatrixStack matrices,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        int light,
        int overlay,
        int itemIndex,
        float f,
        ItemStack itemStack,
        int i
    ) {
        float g = (itemIndex - 1) * 0.3125F;
        boolean bl = entity.method_73326();
        Vec3d vec3d = new Vec3d(g, bl ? -0.125 : 0.0, -0.25);
        matrices.push();
        matrices.translate(0.5F, 0.5F, 0.5F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f));
        matrices.translate(vec3d);
        matrices.scale(0.25F, 0.25F, 0.25F);
        if (!bl) {
            Box box = this.itemRenderer.getBox(itemStack, ItemDisplayContext.ON_SHELF, entity.getWorld(), entity, i + itemIndex);
            matrices.translate(0.0, -(box.maxY - box.minY) / 2.0, 0.0);
        }

        this.itemRenderer
            .renderAbove(
                HeldItemContext.method_73190(entity, vec3d.rotateY(f * (float) (Math.PI / 180.0))),
                itemStack,
                ItemDisplayContext.ON_SHELF,
                matrices,
                orderedRenderCommandQueue,
                entity.getWorld(),
                light,
                overlay,
                i + itemIndex
            );
        matrices.pop();
    }
}

