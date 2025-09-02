package net.minecraft.client.render.block.entity;

import it.unimi.dsi.fastutil.HashCommon;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11969;
import net.minecraft.block.ShelfBlock;
import net.minecraft.block.entity.ShelfBlockEntity;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class ShelfBlockEntityRenderer implements BlockEntityRenderer<ShelfBlockEntity, class_11969> {
    private static final float field_61792 = 0.25F;
    private static final float field_62046 = -0.25F;
    private final ItemModelManager field_62659;

    public ShelfBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.field_62659 = context.itemModelManager();
    }

    public class_11969 method_74335() {
        return new class_11969();
    }

    public void method_74331(
        ShelfBlockEntity shelfBlockEntity,
        class_11969 lvt2,
        float f,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.method_74331(shelfBlockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        lvt2.field_62735 = shelfBlockEntity.method_73326();
        DefaultedList<ItemStack> defaultedList = shelfBlockEntity.getHeldStacks();
        int i = HashCommon.long2int(shelfBlockEntity.getPos().asLong());

        for (int j = 0; j < defaultedList.size(); j++) {
            ItemStack itemStack = defaultedList.get(j);
            if (!itemStack.isEmpty()) {
                ItemRenderState itemRenderState = new ItemRenderState();
                this.field_62659
                    .clearAndUpdate(itemRenderState, itemStack, ItemDisplayContext.ON_SHELF, shelfBlockEntity.getEntityWorld(), shelfBlockEntity, i + j);
                lvt2.field_62734[j] = itemRenderState;
            }
        }
    }

    public void render(class_11969 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        Direction direction = lvt1.field_62674.get(ShelfBlock.FACING);
        float f = direction.getAxis().isHorizontal() ? -direction.getPositiveHorizontalDegrees() : 180.0F;

        for (int i = 0; i < lvt1.field_62734.length; i++) {
            ItemRenderState itemRenderState = lvt1.field_62734[i];
            if (itemRenderState != null) {
                this.renderItem(lvt1, itemRenderState, matrixStack, orderedRenderCommandQueue, i, f);
            }
        }
    }

    private void renderItem(
        class_11969 lvt1, ItemRenderState itemRenderState, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int overlay, float f
    ) {
        float g = (overlay - 1) * 0.3125F;
        Vec3d vec3d = new Vec3d(g, lvt1.field_62735 ? -0.25 : 0.0, -0.25);
        matrixStack.push();
        matrixStack.translate(0.5F, 0.5F, 0.5F);
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f));
        matrixStack.translate(vec3d);
        matrixStack.scale(0.25F, 0.25F, 0.25F);
        Box box = itemRenderState.getModelBoundingBox();
        double d = -box.minY;
        if (!lvt1.field_62735) {
            d += -(box.maxY - box.minY) / 2.0;
        }

        matrixStack.translate(0.0, d, 0.0);
        itemRenderState.render(matrixStack, orderedRenderCommandQueue, lvt1.field_62676, OverlayTexture.DEFAULT_UV, 0);
        matrixStack.pop();
    }
}

