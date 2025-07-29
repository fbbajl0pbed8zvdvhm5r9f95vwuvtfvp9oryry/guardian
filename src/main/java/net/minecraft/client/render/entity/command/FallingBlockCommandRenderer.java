package net.minecraft.client.render.entity.command;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.entity.state.FallingBlockEntityRenderState;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public class FallingBlockCommandRenderer {
    private final MatrixStack matrices = new MatrixStack();

    public void render(BatchingEntityRenderCommandQueue queue, VertexConsumerProvider.Immediate vertexConsumers, BlockRenderManager blockRenderManager) {
        for (BatchingEntityRenderCommandQueue.FallingBlockCommand fallingBlockCommand : queue.fallingBlockCommands()) {
            FallingBlockEntityRenderState fallingBlockEntityRenderState = fallingBlockCommand.renderState();
            BlockState blockState = fallingBlockEntityRenderState.blockState;
            List<BlockModelPart> list = blockRenderManager.getModel(blockState)
                .getParts(Random.create(blockState.getRenderingSeed(fallingBlockEntityRenderState.fallingBlockPos)));
            MatrixStack matrixStack = new MatrixStack();
            matrixStack.multiplyPositionMatrix(fallingBlockCommand.pose());
            blockRenderManager.getModelRenderer()
                .render(
                    fallingBlockEntityRenderState,
                    list,
                    blockState,
                    fallingBlockEntityRenderState.currentPos,
                    matrixStack,
                    vertexConsumers.getBuffer(RenderLayers.getMovingBlockLayer(blockState)),
                    false,
                    OverlayTexture.DEFAULT_UV
                );
        }

        for (BatchingEntityRenderCommandQueue.BlockCommand blockCommand : queue.blockCommands()) {
            this.matrices.push();
            this.matrices.peek().copy(blockCommand.pose());
            blockRenderManager.renderBlockAsEntity(
                blockCommand.state(), this.matrices, vertexConsumers, blockCommand.lightCoords(), blockCommand.overlayCoords()
            );
            this.matrices.pop();
        }

        for (BatchingEntityRenderCommandQueue.BlockStateModelCommand blockStateModelCommand : queue.blockStateModelCommands()) {
            BlockModelRenderer.render(
                blockStateModelCommand.pose(),
                vertexConsumers.getBuffer(blockStateModelCommand.renderType()),
                blockStateModelCommand.model(),
                blockStateModelCommand.r(),
                blockStateModelCommand.g(),
                blockStateModelCommand.b(),
                blockStateModelCommand.lightCoords(),
                blockStateModelCommand.overlayCoords()
            );
        }
    }
}

