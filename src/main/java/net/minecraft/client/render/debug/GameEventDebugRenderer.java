package net.minecraft.client.render.debug;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Colors;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.debug.DebugDataStore;
import net.minecraft.world.debug.DebugSubscriptionTypes;

@Environment(EnvType.CLIENT)
public class GameEventDebugRenderer implements DebugRenderer.Renderer {
    private static final float field_32900 = 1.0F;

    private void forEachEventData(DebugDataStore dataStore, GameEventDebugRenderer.EventConsumer consumer) {
        dataStore.forEachBlockData(DebugSubscriptionTypes.GAME_EVENT_LISTENERS, (pos, data) -> consumer.accept(pos.toCenterPos(), data.listenerRadius()));
        dataStore.forEachEntityData(
            DebugSubscriptionTypes.GAME_EVENT_LISTENERS, (entity, data) -> consumer.accept(entity.getEntityPos(), data.listenerRadius())
        );
    }

    @Override
    public void render(
        MatrixStack matrices, VertexConsumerProvider vertexConsumers, double cameraX, double cameraY, double cameraZ, DebugDataStore store, Frustum frustum
    ) {
        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getLines());
        this.forEachEventData(
            store,
            (pos, radius) -> {
                double g = radius * 2.0;
                DebugRenderer.drawVoxelShapeOutlines(
                    matrices, vertexConsumer, VoxelShapes.cuboid(Box.of(pos, g, g, g)), -cameraX, -cameraY, -cameraZ, 1.0F, 1.0F, 0.0F, 0.35F, true
                );
            }
        );
        VertexConsumer vertexConsumer2 = vertexConsumers.getBuffer(RenderLayer.getDebugFilledBox());
        this.forEachEventData(
            store,
            (pos, radius) -> VertexRendering.drawFilledBox(
                matrices,
                vertexConsumer2,
                pos.getX() - 0.25 - cameraX,
                pos.getY() - cameraY,
                pos.getZ() - 0.25 - cameraZ,
                pos.getX() + 0.25 - cameraX,
                pos.getY() - cameraY + 1.0,
                pos.getZ() + 0.25 - cameraZ,
                1.0F,
                1.0F,
                0.0F,
                0.35F
            )
        );
        this.forEachEventData(store, (pos, radius) -> {
            DebugRenderer.drawString(matrices, vertexConsumers, "Listener Origin", pos.getX(), pos.getY() + 1.8F, pos.getZ(), Colors.WHITE, 0.025F);
            DebugRenderer.drawString(matrices, vertexConsumers, BlockPos.ofFloored(pos).toString(), pos.getX(), pos.getY() + 1.5, pos.getZ(), -6959665, 0.025F);
        });
        store.forEachEvent(DebugSubscriptionTypes.GAME_EVENTS, (value, remainingTime, expiry) -> {
            Vec3d vec3d = value.pos();
            double d = 0.4;
            Box box = Box.of(vec3d.add(0.0, 0.5, 0.0), 0.4, 0.9, 0.4);
            drawBoxIfCameraReady(matrices, vertexConsumers, box, 1.0F, 1.0F, 1.0F, 0.2F);
            DebugRenderer.drawString(matrices, vertexConsumers, value.event().getIdAsString(), vec3d.x, vec3d.y + 0.85F, vec3d.z, -7564911, 0.0075F);
        });
    }

    private static void drawBoxIfCameraReady(
        MatrixStack matrices, VertexConsumerProvider vertexConsumers, Box box, float red, float green, float blue, float alpha
    ) {
        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        if (camera.isReady()) {
            Vec3d vec3d = camera.getPos().negate();
            DebugRenderer.drawBox(matrices, vertexConsumers, box.offset(vec3d), red, green, blue, alpha);
        }
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    interface EventConsumer {
        void accept(Vec3d pos, int radius);
    }
}

