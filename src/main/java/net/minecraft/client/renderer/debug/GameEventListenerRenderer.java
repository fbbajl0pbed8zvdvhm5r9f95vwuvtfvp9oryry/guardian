package net.minecraft.client.renderer.debug;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Vector3f;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;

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
            BlockPos blockPos = new BlockPos(camX, 0.0, camZ);
            this.trackedGameEvents.removeIf(GameEventListenerRenderer.TrackedGameEvent::isExpired);
            this.trackedListeners.removeIf(trackedListener -> trackedListener.isExpired(level, blockPos));
            RenderSystem.disableTexture();
            RenderSystem.enableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.lines());

            for (GameEventListenerRenderer.TrackedListener trackedListener : this.trackedListeners) {
                trackedListener.getPosition(level)
                    .ifPresent(
                        pos -> {
                            int ix = pos.getX() - trackedListener.getListenerRadius();
                            int jx = pos.getY() - trackedListener.getListenerRadius();
                            int k = pos.getZ() - trackedListener.getListenerRadius();
                            int l = pos.getX() + trackedListener.getListenerRadius();
                            int m = pos.getY() + trackedListener.getListenerRadius();
                            int n = pos.getZ() + trackedListener.getListenerRadius();
                            Vector3f vector3f = new Vector3f(1.0F, 1.0F, 0.0F);
                            LevelRenderer.renderVoxelShape(
                                poseStack,
                                vertexConsumer,
                                Shapes.create(new AABB(ix, jx, k, l, m, n)),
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
                                pos.getX() - 0.25F - camX,
                                pos.getY() - camY,
                                pos.getZ() - 0.25F - camZ,
                                pos.getX() + 0.25F - camX,
                                pos.getY() - camY + 1.0,
                                pos.getZ() + 0.25F - camZ,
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
                    DebugRenderer.renderFloatingText("Listener Origin", pos.getX(), pos.getY() + 1.8F, pos.getZ(), -1, 0.025F);
                    DebugRenderer.renderFloatingText(new BlockPos(pos).toString(), pos.getX(), pos.getY() + 1.5F, pos.getZ(), -6959665, 0.025F);
                });
            }

            for (GameEventListenerRenderer.TrackedGameEvent trackedGameEvent : this.trackedGameEvents) {
                Vec3 vec3 = trackedGameEvent.position;
                double d = 0.2F;
                double e = vec3.x - 0.2F;
                double f = vec3.y - 0.2F;
                double g = vec3.z - 0.2F;
                double h = vec3.x + 0.2F;
                double i = vec3.y + 0.2F + 0.5;
                double j = vec3.z + 0.2F;
                renderTransparentFilledBox(new AABB(e, f, g, h, i, j), 1.0F, 1.0F, 1.0F, 0.2F);
                DebugRenderer.renderFloatingText(trackedGameEvent.gameEvent.getName(), vec3.x, vec3.y + 0.85F, vec3.z, -7564911, 0.0075F);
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

    public void trackGameEvent(GameEvent event, BlockPos pos) {
        this.trackedGameEvents.add(new GameEventListenerRenderer.TrackedGameEvent(Util.getMillis(), event, Vec3.atBottomCenterOf(pos)));
    }

    public void trackListener(PositionSource listenerSource, int listenerRange) {
        this.trackedListeners.add(new GameEventListenerRenderer.TrackedListener(listenerSource, listenerRange));
    }

    @Environment(EnvType.CLIENT)
    static class TrackedGameEvent {
        public final long timeStamp;
        public final GameEvent gameEvent;
        public final Vec3 position;

        public TrackedGameEvent(long timeStamp, GameEvent gameEvent, Vec3 position) {
            this.timeStamp = timeStamp;
            this.gameEvent = gameEvent;
            this.position = position;
        }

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

        public boolean isExpired(Level level, BlockPos pos) {
            Optional<BlockPos> optional = this.listenerSource.getPosition(level);
            return !optional.isPresent() || optional.get().distSqr(pos) <= 1024.0;
        }

        public Optional<BlockPos> getPosition(Level level) {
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

        /**
         * Called when a game event within range of the listener has been broadcasted.
         * 
         * @param level The level where the event was broadcasted.
         * @param event The event being detected.
         * @param entity The entity that caused the event to happen.
         * @param pos The originating position of the event.
         */
        @Override
        public boolean handleGameEvent(Level level, GameEvent event, @Nullable Entity entity, BlockPos pos) {
            return false;
        }
    }
}

