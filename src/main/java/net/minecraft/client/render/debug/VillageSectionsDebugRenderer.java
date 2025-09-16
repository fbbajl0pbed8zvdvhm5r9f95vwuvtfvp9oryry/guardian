package net.minecraft.client.render.debug;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.world.debug.DebugDataStore;
import net.minecraft.world.debug.DebugSubscriptionTypes;

@Environment(EnvType.CLIENT)
public class VillageSectionsDebugRenderer implements DebugRenderer.Renderer {
    @Override
    public void render(
        MatrixStack matrices, VertexConsumerProvider vertexConsumers, double cameraX, double cameraY, double cameraZ, DebugDataStore store, Frustum frustum
    ) {
        store.forEachBlockData(DebugSubscriptionTypes.VILLAGE_SECTIONS, (pos, data) -> {
            ChunkSectionPos chunkSectionPos = ChunkSectionPos.from(pos);
            DebugRenderer.drawBlockBox(matrices, vertexConsumers, chunkSectionPos.getCenterPos(), 0.2F, 1.0F, 0.2F, 0.15F);
        });
    }
}

