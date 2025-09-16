package net.minecraft.client.render.debug;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Colors;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.debug.DebugDataStore;
import net.minecraft.world.debug.DebugSubscriptionTypes;
import net.minecraft.world.debug.data.GoalSelectorDebugData;

@Environment(EnvType.CLIENT)
public class GoalSelectorDebugRenderer implements DebugRenderer.Renderer {
    private static final int RANGE = 160;
    private final MinecraftClient client;

    public GoalSelectorDebugRenderer(MinecraftClient client) {
        this.client = client;
    }

    @Override
    public void render(
        MatrixStack matrices, VertexConsumerProvider vertexConsumers, double cameraX, double cameraY, double cameraZ, DebugDataStore store, Frustum frustum
    ) {
        Camera camera = this.client.gameRenderer.getCamera();
        BlockPos blockPos = BlockPos.ofFloored(camera.getPos().x, 0.0, camera.getPos().z);
        store.forEachEntityData(DebugSubscriptionTypes.GOAL_SELECTORS, (entity, goalSelectorDebugData) -> {
            if (blockPos.isWithinDistance(entity.getBlockPos(), 160.0)) {
                for (int i = 0; i < goalSelectorDebugData.goals().size(); i++) {
                    GoalSelectorDebugData.Goal goal = goalSelectorDebugData.goals().get(i);
                    double d = entity.getBlockX() + 0.5;
                    double e = entity.getY() + 2.0 + i * 0.25;
                    double f = entity.getBlockZ() + 0.5;
                    int j = goal.isRunning() ? Colors.GREEN : -3355444;
                    DebugRenderer.drawString(matrices, vertexConsumers, goal.name(), d, e, f, j);
                }
            }
        });
    }
}

