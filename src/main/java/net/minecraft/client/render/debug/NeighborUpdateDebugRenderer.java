package net.minecraft.client.render.debug;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, double cameraX, double cameraY, double cameraZ, DebugDataStore store) {
        int i = DebugSubscriptionTypes.NEIGHBOR_UPDATES.getExpiry();
        double d = 1.0 / (i * 2);
        Map<BlockPos, NeighborUpdateDebugRenderer.class_12045> map = new HashMap<>();
        store.forEachEvent(DebugSubscriptionTypes.NEIGHBOR_UPDATES, (blockPos, ix, j) -> {
            long l = j - ix;
            NeighborUpdateDebugRenderer.class_12045 record = map.getOrDefault(blockPos, NeighborUpdateDebugRenderer.class_12045.field_62973);
            map.put(blockPos, record.method_74795((int)l));
        });
        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getLines());

        for (Entry<BlockPos, NeighborUpdateDebugRenderer.class_12045> entry : map.entrySet()) {
            BlockPos blockPos = entry.getKey();
            NeighborUpdateDebugRenderer.class_12045 record = entry.getValue();
            Box box = new Box(BlockPos.ORIGIN)
                .expand(0.002)
                .contract(d * record.age)
                .offset(blockPos.getX(), blockPos.getY(), blockPos.getZ())
                .offset(-cameraX, -cameraY, -cameraZ);
            VertexRendering.drawBox(matrices.peek(), vertexConsumer, box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, 1.0F, 1.0F, 1.0F, 1.0F);
        }

        for (Entry<BlockPos, NeighborUpdateDebugRenderer.class_12045> entry2 : map.entrySet()) {
            BlockPos blockPos2 = entry2.getKey();
            NeighborUpdateDebugRenderer.class_12045 record2 = entry2.getValue();
            DebugRenderer.drawString(
                matrices, vertexConsumers, String.valueOf(record2.count), blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), Colors.WHITE
            );
        }
    }

    @Environment(EnvType.CLIENT)
    record class_12045(int count, int age) {
        static final NeighborUpdateDebugRenderer.class_12045 field_62973 = new NeighborUpdateDebugRenderer.class_12045(0, Integer.MAX_VALUE);

        public NeighborUpdateDebugRenderer.class_12045 method_74795(int i) {
            if (i == this.age) {
                return new NeighborUpdateDebugRenderer.class_12045(this.count + 1, i);
            } else {
                return i < this.age ? new NeighborUpdateDebugRenderer.class_12045(1, i) : this;
            }
        }
    }
}

