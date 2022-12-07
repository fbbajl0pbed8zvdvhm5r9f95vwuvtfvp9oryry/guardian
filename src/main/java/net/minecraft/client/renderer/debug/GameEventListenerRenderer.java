package net.minecraft.client.renderer.debug;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.List;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class GameEventListenerRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private static final int LISTENER_RENDER_DIST = 32;
    private static final float BOX_HEIGHT = 1.0F;
    private final List<GameEventListenerRenderer.TrackedGameEvent> trackedGameEvents = Lists.newArrayList();
    private final List<GameEventListenerRenderer.TrackedListener> trackedListeners = Lists.newArrayList();

    public GameEventListenerRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, double camX, double camY, double camZ) {
        Level level = this.minecraft.level;
        if (level == null) {
            this.trackedGameEvents.clear();
            this.trackedListeners.clear();
        } else {
            Vec3 vec3 = new Vec3(camX, 0.0, camZ);
            this.trackedGameEvents.removeIf(GameEventListenerRenderer.TrackedGameEvent::isExpired);
            this.trackedListeners.removeIf(trackedListener -> trackedListener.isExpired(level, vec3));
            RenderSystem.disableTexture();
            RenderSystem.enableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.lines());

            for (GameEventListenerRenderer.TrackedListener trackedListener : this.trackedListeners) {
                trackedListener.getPosition(level)
                    .ifPresent(
                        pos -> {
                            double gx = pos.x() - trackedListener.getListenerRadius();
                            double hx = pos.y() - trackedListener.getListenerRadius();
                            double ix = pos.z() - trackedListener.getListenerRadius();
                            double jx = pos.x() + trackedListener.getListenerRadius();
                            double k = pos.y() + trackedListener.getListenerRadius();
                            double l = pos.z() + trackedListener.getListenerRadius();
                            Vector3f vector3f = new Vector3f(1.0F, 1.0F, 0.0F);
                            LevelRenderer.renderVoxelShape(
                                poseStack,
                                vertexConsumer,
                                Shapes.create(new AABB(gx, hx, ix, jx, k, l)),
                                -camX,
                                -camY,
                                -camZ,
                                vector3f.x(),
                                vector3f.y(),
                                vector3f.z(),
                                0.35F
                            );
                        }
                    );
            }

            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuilder();
            bufferBuilder.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);

            for (GameEventListenerRenderer.TrackedListener trackedListener2 : this.trackedListeners) {
                trackedListener2.getPosition(level)
                    .ifPresent(
                        pos -> {
                            Vector3f vector3f = new Vector3f(1.0F, 1.0F, 0.0F);
                            LevelRenderer.addChainedFilledBoxVertices(
                                bufferBuilder,
                                pos.x() - 0.25 - camX,
                                pos.y() - camY,
                                pos.z() - 0.25 - camZ,
                                pos.x() + 0.25 - camX,
                                pos.y() - camY + 1.0,
                                pos.z() + 0.25 - camZ,
                                vector3f.x(),
                                vector3f.y(),
                                vector3f.z(),
                                0.35F
                            );
                        }
                    );
            }

            tesselator.end();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.lineWidth(2.0F);
            RenderSystem.depthMask(false);

            for (GameEventListenerRenderer.TrackedListener trackedListener3 : this.trackedListeners) {
                trackedListener3.getPosition(level).ifPresent(pos -> {
                    DebugRenderer.renderFloatingText("Listener Origin", pos.x(), pos.y() + 1.8F, pos.z(), -1, 0.025F);
                    DebugRenderer.renderFloatingText(new BlockPos(pos).toString(), pos.x(), pos.y() + 1.5, pos.z(), -6959665, 0.025F);
                });
            }

            for (GameEventListenerRenderer.TrackedGameEvent trackedGameEvent : this.trackedGameEvents) {
                Vec3 vec32 = trackedGameEvent.position;
                double d = 0.2F;
                double e = vec32.x - 0.2F;
                double f = vec32.y - 0.2F;
                double g = vec32.z - 0.2F;
                double h = vec32.x + 0.2F;
                double i = vec32.y + 0.2F + 0.5;
                double j = vec32.z + 0.2F;
                renderTransparentFilledBox(new AABB(e, f, g, h, i, j), 1.0F, 1.0F, 1.0F, 0.2F);
                DebugRenderer.renderFloatingText(trackedGameEvent.gameEvent.getName(), vec32.x, vec32.y + 0.85F, vec32.z, -7564911, 0.0075F);
            }

            RenderSystem.depthMask(true);
            RenderSystem.enableTexture();
            RenderSystem.disableBlend();
        }
    }

    private static void renderTransparentFilledBox(AABB box, float red, float green, float blue, float alpha) {
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        if (camera.isInitialized()) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            Vec3 vec3 = camera.getPosition().reverse();
            DebugRenderer.renderFilledBox(box.move(vec3), red, green, blue, alpha);
        }
    }

    public void trackGameEvent(GameEvent event, Vec3 pos) {
        this.trackedGameEvents.add(new GameEventListenerRenderer.TrackedGameEvent(Util.getMillis(), event, pos));
    }

    public void trackListener(PositionSource listenerSource, int listenerRange) {
        this.trackedListeners.add(new GameEventListenerRenderer.TrackedListener(listenerSource, listenerRange));
    }

    @Environment(EnvType.CLIENT)
    record TrackedGameEvent(long timeStamp, GameEvent gameEvent, Vec3 position) {
        public boolean isExpired() {
            return Util.getMillis() - this.timeStamp > 3000L;
        }
    }

    @Environment(EnvType.CLIENT)
    static class TrackedListener implements GameEventListener {
        public final PositionSource listenerSource;
        public final int listenerRange;

        public TrackedListener(PositionSource listenerSource, int listenerRange) {
            this.listenerSource = listenerSource;
            this.listenerRange = listenerRange;
        }

        public boolean isExpired(Level level, Vec3 pos) {
            return this.listenerSource.getPosition(level).filter(vec32 -> vec32.distanceToSqr(pos) <= 1024.0).isPresent();
        }

        public Optional<Vec3> getPosition(Level level) {
            return this.listenerSource.getPosition(level);
        }

        /**
         * Gets the position of the listener itself.
         */
        @Override
        public PositionSource getListenerSource() {
            return this.listenerSource;
        }

        /**
         * Gets the listening radius of the listener. Events within this radius will notify the listener when broadcasted.
         */
        @Override
        public int getListenerRadius() {
            return this.listenerRange;
        }

        @Override
        public boolean handleGameEvent(ServerLevel level, GameEvent gameEvent, GameEvent.Context context, Vec3 pos) {
            return false;
        }
    }
}

