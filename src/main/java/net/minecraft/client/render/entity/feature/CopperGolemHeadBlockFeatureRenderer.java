package net.minecraft.client.render.entity.feature;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractBannerBlock;
import net.minecraft.block.AbstractSkullBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.CopperGolemStatueBlock;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

@Environment(EnvType.CLIENT)
public class CopperGolemHeadBlockFeatureRenderer<S extends EntityRenderState, M extends EntityModel<S>> extends FeatureRenderer<S, M> {
    private final Function<S, Optional<BlockState>> state;
    private final BiConsumer<BlockState, MatrixStack> matrixTransformer;

    public CopperGolemHeadBlockFeatureRenderer(
        FeatureRendererContext<S, M> context, Function<S, Optional<BlockState>> state, BiConsumer<BlockState, MatrixStack> matrixTransformer
    ) {
        super(context);
        this.state = state;
        this.matrixTransformer = matrixTransformer;
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light, S state, float limbAngle, float limbDistance) {
        Optional<BlockState> optional = this.state.apply(state);
        if (!optional.isEmpty()) {
            BlockState blockState = optional.get();
            matrices.push();
            this.matrixTransformer.accept(blockState, matrices);
            if (blockState.getBlock() instanceof AbstractSkullBlock || blockState.getBlock() instanceof AbstractBannerBlock) {
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180.0F));
            } else if (blockState.getBlock() instanceof CopperGolemStatueBlock) {
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
            } else {
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
            }

            queue.submitBlock(matrices, blockState, light, OverlayTexture.DEFAULT_UV, state.outlineColor);
            matrices.pop();
        }
    }
}

