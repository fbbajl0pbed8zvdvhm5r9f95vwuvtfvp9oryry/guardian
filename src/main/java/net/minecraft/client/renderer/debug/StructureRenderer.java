package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.util.debug.DebugStructureInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

@Environment(EnvType.CLIENT)
public class StructureRenderer implements DebugRenderer.SimpleDebugRenderer {
    @Override
    public void render(
        PoseStack poseStack, MultiBufferSource bufferSource, double camX, double camY, double camZ, DebugValueAccess debugValueAccess, Frustum frustum
    ) {
        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.lines());
        debugValueAccess.forEachChunk(DebugSubscriptions.STRUCTURES, (chunkPos, list) -> {
            for (DebugStructureInfo debugStructureInfo : list) {
                renderBox(poseStack, camX, camY, camZ, vertexConsumer, debugStructureInfo.boundingBox(), 1.0F, 1.0F, 1.0F, 1.0F);

                for (DebugStructureInfo.Piece piece : debugStructureInfo.pieces()) {
                    if (piece.isStart()) {
                        renderBox(poseStack, camX, camY, camZ, vertexConsumer, piece.boundingBox(), 0.0F, 1.0F, 0.0F, 1.0F);
                    } else {
                        renderBox(poseStack, camX, camY, camZ, vertexConsumer, piece.boundingBox(), 0.0F, 0.0F, 1.0F, 1.0F);
                    }
                }
            }
        });
    }

    private static void renderBox(
        PoseStack poseStack, double camX, double camY, double camZ, VertexConsumer consumer, BoundingBox box, float red, float green, float blue, float alpha
    ) {
        ShapeRenderer.renderLineBox(
            poseStack.last(),
            consumer,
            box.minX() - camX,
            box.minY() - camY,
            box.minZ() - camZ,
            box.maxX() + 1 - camX,
            box.maxY() + 1 - camY,
            box.maxZ() + 1 - camZ,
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

