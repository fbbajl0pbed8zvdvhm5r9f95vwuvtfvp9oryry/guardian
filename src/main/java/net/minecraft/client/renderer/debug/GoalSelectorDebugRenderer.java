package net.minecraft.client.renderer.debug;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;

@Environment(EnvType.CLIENT)
public class GoalSelectorDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
    private static final int MAX_RENDER_DIST = 160;
    private final Minecraft minecraft;
    private final Map<Integer, List<GoalSelectorDebugRenderer.DebugGoal>> goalSelectors = Maps.newHashMap();

    @Override
    public void clear() {
        this.goalSelectors.clear();
    }

    public void addGoalSelector(int mobId, List<GoalSelectorDebugRenderer.DebugGoal> goals) {
        this.goalSelectors.put(mobId, goals);
    }

    public void removeGoalSelector(int mobId) {
        this.goalSelectors.remove(mobId);
    }

    public GoalSelectorDebugRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, double camX, double camY, double camZ) {
        Camera camera = this.minecraft.gameRenderer.getMainCamera();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableTexture();
        BlockPos blockPos = new BlockPos(camera.getPosition().x, 0.0, camera.getPosition().z);
        this.goalSelectors.forEach((mobId, goals) -> {
            for (int i = 0; i < goals.size(); i++) {
                GoalSelectorDebugRenderer.DebugGoal debugGoal = goals.get(i);
                if (blockPos.closerThan(debugGoal.pos, 160.0)) {
                    double d = debugGoal.pos.getX() + 0.5;
                    double e = debugGoal.pos.getY() + 2.0 + i * 0.25;
                    double f = debugGoal.pos.getZ() + 0.5;
                    int j = debugGoal.isRunning ? -16711936 : -3355444;
                    DebugRenderer.renderFloatingText(debugGoal.name, d, e, f, j);
                }
            }
        });
        RenderSystem.enableDepthTest();
        RenderSystem.enableTexture();
    }

    @Environment(EnvType.CLIENT)
    public static class DebugGoal {
        public final BlockPos pos;
        public final int priority;
        public final String name;
        public final boolean isRunning;

        public DebugGoal(BlockPos pos, int priority, String name, boolean isRunning) {
            this.pos = pos;
            this.priority = priority;
            this.name = name;
            this.isRunning = isRunning;
        }
    }
}

