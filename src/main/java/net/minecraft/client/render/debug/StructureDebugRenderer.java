package net.minecraft.client.render.debug;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.debug.DebugDataStore;
import net.minecraft.world.debug.DebugSubscriptionTypes;
import net.minecraft.world.debug.data.StructureDebugData;

@Environment(EnvType.CLIENT)
public class StructureDebugRenderer implements DebugRenderer.Renderer {
    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, double cameraX, double cameraY, double cameraZ, DebugDataStore store) {
        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getLines());
        store.forEachChunkData(DebugSubscriptionTypes.STRUCTURES, (chunkPos, list) -> {
            for (StructureDebugData structureDebugData : list) {
                method_74810(matrices, cameraX, cameraY, cameraZ, vertexConsumer, structureDebugData.boundingBox(), 1.0F, 1.0F, 1.0F, 1.0F);

                for (StructureDebugData.Piece piece : structureDebugData.pieces()) {
                    if (piece.isStart()) {
                        method_74810(matrices, cameraX, cameraY, cameraZ, vertexConsumer, piece.boundingBox(), 0.0F, 1.0F, 0.0F, 1.0F);
                    } else {
                        method_74810(matrices, cameraX, cameraY, cameraZ, vertexConsumer, piece.boundingBox(), 0.0F, 0.0F, 1.0F, 1.0F);
                    }
                }
            }
        });
    }

    private static void method_74810(
        MatrixStack matrixStack, double d, double e, double f, VertexConsumer vertexConsumer, BlockBox blockBox, float g, float h, float i, float j
    ) {
        VertexRendering.drawBox(
            matrixStack.peek(),
            vertexConsumer,
            blockBox.getMinX() - d,
            blockBox.getMinY() - e,
            blockBox.getMinZ() - f,
            blockBox.getMaxX() + 1 - d,
            blockBox.getMaxY() + 1 - e,
            blockBox.getMaxZ() + 1 - f,
            g,
            h,
            i,
            j,
            g,
            h,
            i
        );
    }
}

