package net.minecraft.client.render.block.entity;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11958;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.entity.CampfireBlockEntity;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class CampfireBlockEntityRenderer implements BlockEntityRenderer<CampfireBlockEntity, class_11958> {
    private static final float SCALE = 0.375F;
    private final ItemModelManager field_62252;

    public CampfireBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
        this.field_62252 = ctx.itemModelManager();
    }

    public class_11958 method_74335() {
        return new class_11958();
    }

    public void method_74331(
        CampfireBlockEntity campfireBlockEntity,
        class_11958 lvt2,
        float f,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.method_74331(campfireBlockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        lvt2.field_62692 = campfireBlockEntity.getCachedState().get(CampfireBlock.FACING);
        int i = (int)campfireBlockEntity.getPos().asLong();
        lvt2.field_62691 = new ArrayList<>();

        for (int j = 0; j < campfireBlockEntity.getItemsBeingCooked().size(); j++) {
            ItemRenderState itemRenderState = new ItemRenderState();
            this.field_62252
                .clearAndUpdate(
                    itemRenderState, campfireBlockEntity.getItemsBeingCooked().get(j), ItemDisplayContext.FIXED, campfireBlockEntity.getWorld(), null, i + j
                );
            lvt2.field_62691.add(itemRenderState);
        }
    }

    public void render(class_11958 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        Direction direction = lvt1.field_62692;
        List<ItemRenderState> list = lvt1.field_62691;

        for (int i = 0; i < list.size(); i++) {
            ItemRenderState itemRenderState = list.get(i);
            if (!itemRenderState.isEmpty()) {
                matrixStack.push();
                matrixStack.translate(0.5F, 0.44921875F, 0.5F);
                Direction direction2 = Direction.fromHorizontalQuarterTurns((i + direction.getHorizontalQuarterTurns()) % 4);
                float f = -direction2.getPositiveHorizontalDegrees();
                matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f));
                matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
                matrixStack.translate(-0.3125F, -0.3125F, 0.0F);
                matrixStack.scale(0.375F, 0.375F, 0.375F);
                itemRenderState.render(matrixStack, orderedRenderCommandQueue, lvt1.field_62676, OverlayTexture.DEFAULT_UV, 0);
                matrixStack.pop();
            }
        }
    }
}

