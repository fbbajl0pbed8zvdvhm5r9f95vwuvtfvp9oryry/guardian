package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BrushableBlockEntity;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class BrushableBlockEntityRenderer implements BlockEntityRenderer<BrushableBlockEntity> {
    private final ItemModelManager field_62251;

    public BrushableBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.field_62251 = context.itemModelManager();
    }

    public void render(
        BrushableBlockEntity brushableBlockEntity,
        float f,
        MatrixStack matrixStack,
        int i,
        int j,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand,
        OrderedRenderCommandQueue orderedRenderCommandQueue
    ) {
        if (brushableBlockEntity.getWorld() != null) {
            int k = brushableBlockEntity.getCachedState().get(Properties.DUSTED);
            if (k > 0) {
                Direction direction = brushableBlockEntity.getHitDirection();
                if (direction != null) {
                    ItemStack itemStack = brushableBlockEntity.getItem();
                    if (!itemStack.isEmpty()) {
                        matrixStack.push();
                        matrixStack.translate(0.0F, 0.5F, 0.0F);
                        float[] fs = this.getTranslation(direction, k);
                        matrixStack.translate(fs[0], fs[1], fs[2]);
                        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(75.0F));
                        boolean bl = direction == Direction.EAST || direction == Direction.WEST;
                        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((bl ? 90 : 0) + 11));
                        matrixStack.scale(0.5F, 0.5F, 0.5F);
                        int l = WorldRenderer.getLightmapCoordinates(
                            WorldRenderer.BrightnessGetter.DEFAULT,
                            brushableBlockEntity.getWorld(),
                            brushableBlockEntity.getCachedState(),
                            brushableBlockEntity.getPos().offset(direction)
                        );
                        ItemRenderState itemRenderState = new ItemRenderState();
                        this.field_62251.clearAndUpdate(itemRenderState, itemStack, ItemDisplayContext.FIXED, brushableBlockEntity.getWorld(), null, 0);
                        itemRenderState.render(matrixStack, orderedRenderCommandQueue, l, OverlayTexture.DEFAULT_UV, 0);
                        matrixStack.pop();
                    }
                }
            }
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

