package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.phys.AABB;

@Environment(EnvType.CLIENT)
public class NeighborsUpdateRenderer implements DebugRenderer.SimpleDebugRenderer {
    @Override
    public void render(
        PoseStack poseStack, MultiBufferSource bufferSource, double camX, double camY, double camZ, DebugValueAccess debugValueAccess, Frustum frustum
    ) {
        int i = DebugSubscriptions.NEIGHBOR_UPDATES.expireAfterTicks();
        double d = 1.0 / (i * 2);
        Map<BlockPos, NeighborsUpdateRenderer.LastUpdate> map = new HashMap<>();
        debugValueAccess.forEachEvent(DebugSubscriptions.NEIGHBOR_UPDATES, (blockPos, ix, j) -> {
            long l = j - ix;
            NeighborsUpdateRenderer.LastUpdate lastUpdate = map.getOrDefault(blockPos, NeighborsUpdateRenderer.LastUpdate.NONE);
            map.put(blockPos, lastUpdate.tryCount((int)l));
        });
        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.lines());

        for (Entry<BlockPos, NeighborsUpdateRenderer.LastUpdate> entry : map.entrySet()) {
            BlockPos blockPos = entry.getKey();
            NeighborsUpdateRenderer.LastUpdate lastUpdate = entry.getValue();
            AABB aABB = new AABB(BlockPos.ZERO)
                .inflate(0.002)
                .deflate(d * lastUpdate.age)
                .move(blockPos.getX(), blockPos.getY(), blockPos.getZ())
                .move(-camX, -camY, -camZ);
            ShapeRenderer.renderLineBox(
                poseStack.last(), vertexConsumer, aABB.minX, aABB.minY, aABB.minZ, aABB.maxX, aABB.maxY, aABB.maxZ, 1.0F, 1.0F, 1.0F, 1.0F
            );
        }

        for (Entry<BlockPos, NeighborsUpdateRenderer.LastUpdate> entry2 : map.entrySet()) {
            BlockPos blockPos2 = entry2.getKey();
            NeighborsUpdateRenderer.LastUpdate lastUpdate2 = entry2.getValue();
            DebugRenderer.renderFloatingText(
                poseStack, bufferSource, String.valueOf(lastUpdate2.count), blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), -1
            );
        }
    }

    @Environment(EnvType.CLIENT)
    record LastUpdate(int count, int age) {
        static final NeighborsUpdateRenderer.LastUpdate NONE = new NeighborsUpdateRenderer.LastUpdate(0, Integer.MAX_VALUE);

        public NeighborsUpdateRenderer.LastUpdate tryCount(int age) {
            if (age == this.age) {
                return new NeighborsUpdateRenderer.LastUpdate(this.count + 1, age);
            } else {
                return age < this.age ? new NeighborsUpdateRenderer.LastUpdate(1, age) : this;
            }
        }
    }
}

