package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class BrushableBlockRenderer implements BlockEntityRenderer<BrushableBlockEntity> {
    private final ItemModelResolver itemModelResolver;

    public BrushableBlockRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    public void submit(
        BrushableBlockEntity brushableBlockEntity,
        float f,
        PoseStack poseStack,
        int i,
        int j,
        Vec3 vec3,
        @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay,
        SubmitNodeCollector submitNodeCollector
    ) {
        if (brushableBlockEntity.getLevel() != null) {
            int k = brushableBlockEntity.getBlockState().getValue(BlockStateProperties.DUSTED);
            if (k > 0) {
                Direction direction = brushableBlockEntity.getHitDirection();
                if (direction != null) {
                    ItemStack itemStack = brushableBlockEntity.getItem();
                    if (!itemStack.isEmpty()) {
                        poseStack.pushPose();
                        poseStack.translate(0.0F, 0.5F, 0.0F);
                        float[] fs = this.translations(direction, k);
                        poseStack.translate(fs[0], fs[1], fs[2]);
                        poseStack.mulPose(Axis.YP.rotationDegrees(75.0F));
                        boolean bl = direction == Direction.EAST || direction == Direction.WEST;
                        poseStack.mulPose(Axis.YP.rotationDegrees((bl ? 90 : 0) + 11));
                        poseStack.scale(0.5F, 0.5F, 0.5F);
                        int l = LevelRenderer.getLightColor(
                            LevelRenderer.BrightnessGetter.DEFAULT,
                            brushableBlockEntity.getLevel(),
                            brushableBlockEntity.getBlockState(),
                            brushableBlockEntity.getBlockPos().relative(direction)
                        );
                        ItemStackRenderState itemStackRenderState = new ItemStackRenderState();
                        this.itemModelResolver
                            .updateForTopItem(itemStackRenderState, itemStack, ItemDisplayContext.FIXED, brushableBlockEntity.getLevel(), null, 0);
                        itemStackRenderState.submit(poseStack, submitNodeCollector, l, OverlayTexture.NO_OVERLAY, 0);
                        poseStack.popPose();
                    }
                }
            }
        }
    }

    private float[] translations(Direction direction, int i) {
        float[] fs = new float[]{0.5F, 0.0F, 0.5F};
        float f = i / 10.0F * 0.75F;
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

