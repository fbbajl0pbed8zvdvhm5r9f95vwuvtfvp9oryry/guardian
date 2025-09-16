package net.minecraft.client.render.debug;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.debug.DebugDataStore;
import net.minecraft.world.debug.DebugSubscriptionTypes;

@Environment(EnvType.CLIENT)
public class RaidCenterDebugRenderer implements DebugRenderer.Renderer {
    private static final int RANGE = 160;
    private static final float DRAWN_STRING_SIZE = 0.04F;
    private final MinecraftClient client;

    public RaidCenterDebugRenderer(MinecraftClient client) {
        this.client = client;
    }

    @Override
    public void render(
        MatrixStack matrices, VertexConsumerProvider vertexConsumers, double cameraX, double cameraY, double cameraZ, DebugDataStore store, Frustum frustum
    ) {
        BlockPos blockPos = this.getCamera().getBlockPos();
        store.forEachChunkData(DebugSubscriptionTypes.RAIDS, (chunkPos, raids) -> {
            for (BlockPos blockPos2 : raids) {
                if (blockPos.isWithinDistance(blockPos2, 160.0)) {
                    drawRaidCenter(matrices, vertexConsumers, blockPos2);
                }
            }
        });
    }

    private static void drawRaidCenter(MatrixStack matrices, VertexConsumerProvider vertexConsumers, BlockPos pos) {
        DebugRenderer.drawBlockBox(matrices, vertexConsumers, pos, 1.0F, 0.0F, 0.0F, 0.15F);
        drawString(matrices, vertexConsumers, "Raid center", pos, -65536);
    }

    private static void drawString(MatrixStack matrices, VertexConsumerProvider vertexConsumers, String string, BlockPos pos, int color) {
        double d = pos.getX() + 0.5;
        double e = pos.getY() + 1.3;
        double f = pos.getZ() + 0.5;
        DebugRenderer.drawString(matrices, vertexConsumers, string, d, e, f, color, 0.04F, true, 0.0F, true);
    }

    private Camera getCamera() {
        return this.client.gameRenderer.getCamera();
    }
}

