package net.minecraft.client.render.debug;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Colors;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.debug.DebugDataStore;
import net.minecraft.world.debug.DebugSubscriptionTypes;

@Environment(EnvType.CLIENT)
public class NeighborUpdateDebugRenderer implements DebugRenderer.Renderer {
    @Override
    public void render(
        MatrixStack matrices, VertexConsumerProvider vertexConsumers, double cameraX, double cameraY, double cameraZ, DebugDataStore store, Frustum frustum
    ) {
        int i = DebugSubscriptionTypes.NEIGHBOR_UPDATES.getExpiry();
        double d = 1.0 / (i * 2);
        Map<BlockPos, NeighborUpdateDebugRenderer.Update> map = new HashMap<>();
        store.forEachEvent(DebugSubscriptionTypes.NEIGHBOR_UPDATES, (value, remainingTime, expiry) -> {
            long l = expiry - remainingTime;
            NeighborUpdateDebugRenderer.Update update = map.getOrDefault(value, NeighborUpdateDebugRenderer.Update.EMPTY);
            map.put(value, update.withAge((int)l));
        });
        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getLines());

        for (Entry<BlockPos, NeighborUpdateDebugRenderer.Update> entry : map.entrySet()) {
            BlockPos blockPos = entry.getKey();
            NeighborUpdateDebugRenderer.Update update = entry.getValue();
            Box box = new Box(BlockPos.ORIGIN)
                .expand(0.002)
                .contract(d * update.age)
                .offset(blockPos.getX(), blockPos.getY(), blockPos.getZ())
                .offset(-cameraX, -cameraY, -cameraZ);
            VertexRendering.drawBox(matrices.peek(), vertexConsumer, box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, 1.0F, 1.0F, 1.0F, 1.0F);
        }

        for (Entry<BlockPos, NeighborUpdateDebugRenderer.Update> entry2 : map.entrySet()) {
            BlockPos blockPos2 = entry2.getKey();
            NeighborUpdateDebugRenderer.Update update2 = entry2.getValue();
            DebugRenderer.drawString(
                matrices, vertexConsumers, String.valueOf(update2.count), blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), Colors.WHITE
            );
        }
    }

    @Environment(EnvType.CLIENT)
    record Update(int count, int age) {
        static final NeighborUpdateDebugRenderer.Update EMPTY = new NeighborUpdateDebugRenderer.Update(0, Integer.MAX_VALUE);

        public NeighborUpdateDebugRenderer.Update withAge(int age) {
            if (age == this.age) {
                return new NeighborUpdateDebugRenderer.Update(this.count + 1, age);
            } else {
                return age < this.age ? new NeighborUpdateDebugRenderer.Update(1, age) : this;
            }
        }
    }
}

