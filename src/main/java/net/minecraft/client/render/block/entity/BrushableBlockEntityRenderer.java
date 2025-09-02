package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11957;
import net.minecraft.block.entity.BrushableBlockEntity;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class BrushableBlockEntityRenderer implements BlockEntityRenderer<BrushableBlockEntity, class_11957> {
    private final ItemModelManager field_62251;

    public BrushableBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.field_62251 = context.itemModelManager();
    }

    public class_11957 method_74335() {
        return new class_11957();
    }

    public void method_74331(
        BrushableBlockEntity brushableBlockEntity,
        class_11957 lvt2,
        float f,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.method_74331(brushableBlockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        lvt2.field_62690 = brushableBlockEntity.getHitDirection();
        lvt2.field_62689 = brushableBlockEntity.getCachedState().get(Properties.DUSTED);
        if (brushableBlockEntity.getWorld() != null && brushableBlockEntity.getHitDirection() != null) {
            lvt2.field_62676 = WorldRenderer.getLightmapCoordinates(
                WorldRenderer.BrightnessGetter.DEFAULT,
                brushableBlockEntity.getWorld(),
                brushableBlockEntity.getCachedState(),
                brushableBlockEntity.getPos().offset(brushableBlockEntity.getHitDirection())
            );
        }

        ItemRenderState itemRenderState = new ItemRenderState();
        this.field_62251.clearAndUpdate(itemRenderState, brushableBlockEntity.getItem(), ItemDisplayContext.FIXED, brushableBlockEntity.getWorld(), null, 0);
    }

    public void render(class_11957 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        if (lvt1.field_62689 > 0 && lvt1.field_62690 != null && !lvt1.field_62688.isEmpty()) {
            matrixStack.push();
            matrixStack.translate(0.0F, 0.5F, 0.0F);
            float[] fs = this.getTranslation(lvt1.field_62690, lvt1.field_62689);
            matrixStack.translate(fs[0], fs[1], fs[2]);
            matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(75.0F));
            boolean bl = lvt1.field_62690 == Direction.EAST || lvt1.field_62690 == Direction.WEST;
            matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((bl ? 90 : 0) + 11));
            matrixStack.scale(0.5F, 0.5F, 0.5F);
            lvt1.field_62688.render(matrixStack, orderedRenderCommandQueue, lvt1.field_62676, OverlayTexture.DEFAULT_UV, 0);
            matrixStack.pop();
        }
    }

    private float[] getTranslation(Direction direction, int dustedLevel) {
        float[] fs = new float[]{0.5F, 0.0F, 0.5F};
        float f = dustedLevel / 10.0F * 0.75F;
        switch (direction) {
            case EAST:
                fs[0] = 0.73F + f;
                break;
            case WEST:
                fs[0] = 0.25F - f;
                break;
            case UP:
                fs[1] = 0.25F + f;
                break;
            case DOWN:
                fs[1] = -0.23F - f;
                break;
            case NORTH:
                fs[2] = 0.25F - f;
                break;
            case SOUTH:
                fs[2] = 0.73F + f;
        }

        return fs;
    }
}

