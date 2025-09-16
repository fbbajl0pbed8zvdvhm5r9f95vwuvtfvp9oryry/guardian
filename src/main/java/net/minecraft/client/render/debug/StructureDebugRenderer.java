package net.minecraft.client.render.debug;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Frustum;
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
    public void render(
        MatrixStack matrices, VertexConsumerProvider vertexConsumers, double cameraX, double cameraY, double cameraZ, DebugDataStore store, Frustum frustum
    ) {
        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getLines());
        store.forEachChunkData(DebugSubscriptionTypes.STRUCTURES, (chunkPos, structures) -> {
            for (StructureDebugData structureDebugData : structures) {
                renderPiece(matrices, cameraX, cameraY, cameraZ, vertexConsumer, structureDebugData.boundingBox(), 1.0F, 1.0F, 1.0F, 1.0F);

                for (StructureDebugData.Piece piece : structureDebugData.pieces()) {
                    if (piece.isStart()) {
                        renderPiece(matrices, cameraX, cameraY, cameraZ, vertexConsumer, piece.boundingBox(), 0.0F, 1.0F, 0.0F, 1.0F);
                    } else {
                        renderPiece(matrices, cameraX, cameraY, cameraZ, vertexConsumer, piece.boundingBox(), 0.0F, 0.0F, 1.0F, 1.0F);
                    }
                }
            }
        });
    }

    private static void renderPiece(
        MatrixStack matrices,
        double cameraX,
        double cameraY,
        double cameraZ,
        VertexConsumer vertexConsumer,
        BlockBox box,
        float red,
        float green,
        float blue,
        float alpha
    ) {
        VertexRendering.drawBox(
            matrices.peek(),
            vertexConsumer,
            box.getMinX() - cameraX,
            box.getMinY() - cameraY,
            box.getMinZ() - cameraZ,
            box.getMaxX() + 1 - cameraX,
            box.getMaxY() + 1 - cameraY,
            box.getMaxZ() + 1 - cameraZ,
            red,
            green,
            blue,
            alpha,
            red,
            green,
            blue
        );
    }
}

