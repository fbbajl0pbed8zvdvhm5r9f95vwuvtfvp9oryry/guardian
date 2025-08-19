package net.minecraft.client.render.entity.command;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11788;
import net.minecraft.class_11791;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public class FallingBlockCommandRenderer {
    private final MatrixStack matrices = new MatrixStack();

    public void render(class_11788 queue, VertexConsumerProvider.Immediate vertexConsumers, BlockRenderManager blockRenderManager) {
        for (BatchingEntityRenderCommandQueue.class_11790 record : queue.method_73519()) {
            class_11791 blockRenderView = record.movingBlockRenderState();
            BlockState blockState = blockRenderView.field_62247;
            List<BlockModelPart> list = blockRenderManager.getModel(blockState)
                .getParts(Random.create(blockState.getRenderingSeed(blockRenderView.field_62245)));
            MatrixStack matrixStack = new MatrixStack();
            matrixStack.multiplyPositionMatrix(record.pose());
            blockRenderManager.getModelRenderer()
                .render(
                    blockRenderView,
                    list,
                    blockState,
                    blockRenderView.field_62246,
                    matrixStack,
                    vertexConsumers.getBuffer(RenderLayers.getMovingBlockLayer(blockState)),
                    false,
                    OverlayTexture.DEFAULT_UV
                );
        }

        for (BatchingEntityRenderCommandQueue.BlockCommand blockCommand : queue.method_73518()) {
            this.matrices.push();
            this.matrices.peek().copy(blockCommand.pose());
            blockRenderManager.renderBlockAsEntity(
                blockCommand.state(), this.matrices, vertexConsumers, blockCommand.lightCoords(), blockCommand.overlayCoords()
            );
            this.matrices.pop();
        }

        for (BatchingEntityRenderCommandQueue.BlockStateModelCommand blockStateModelCommand : queue.method_73520()) {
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

