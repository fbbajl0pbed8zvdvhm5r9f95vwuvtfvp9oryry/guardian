package net.minecraft.client.render.debug;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.hud.debug.DebugHudEntries;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.LightType;
import net.minecraft.world.debug.DebugDataStore;

@Environment(EnvType.CLIENT)
public class DebugRenderer {
    private final List<DebugRenderer.Renderer> debugRenderers = new ArrayList<>();
    private final List<DebugRenderer.Renderer> lateDebugRenderers = new ArrayList<>();
    private long currentVersion;

    public DebugRenderer() {
        this.initRenderers();
    }

    public void initRenderers() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        this.debugRenderers.clear();
        this.lateDebugRenderers.clear();
        if (minecraftClient.debugHudEntryList.isEntryVisible(DebugHudEntries.CHUNK_BORDERS) && !minecraftClient.hasReducedDebugInfo()) {
            this.debugRenderers.add(new ChunkBorderDebugRenderer(minecraftClient));
        }

        if (minecraftClient.debugHudEntryList.isEntryVisible(DebugHudEntries.CHUNK_SECTION_OCTREE)) {
            this.debugRenderers.add(new OctreeDebugRenderer(minecraftClient));
        }

        if (SharedConstants.PATHFINDING) {
            this.debugRenderers.add(new PathfindingDebugRenderer());
        }

        if (SharedConstants.WATER) {
            this.debugRenderers.add(new WaterDebugRenderer(minecraftClient));
        }

        if (SharedConstants.HEIGHTMAP) {
            this.debugRenderers.add(new HeightmapDebugRenderer(minecraftClient));
        }

        if (SharedConstants.COLLISION) {
            this.debugRenderers.add(new CollisionDebugRenderer(minecraftClient));
        }

        if (SharedConstants.SUPPORT_BLOCKS) {
            this.debugRenderers.add(new SupportingBlockDebugRenderer(minecraftClient));
        }

        if (SharedConstants.NEIGHBORSUPDATE) {
            this.debugRenderers.add(new NeighborUpdateDebugRenderer());
        }

        if (SharedConstants.EXPERIMENTAL_REDSTONEWIRE_UPDATE_ORDER) {
            this.debugRenderers.add(new RedstoneUpdateOrderDebugRenderer());
        }

        if (SharedConstants.STRUCTURES) {
            this.debugRenderers.add(new StructureDebugRenderer());
        }

        if (SharedConstants.LIGHT) {
            this.debugRenderers.add(new SkyLightDebugRenderer(minecraftClient));
        }

        if (SharedConstants.SOLID_FACE) {
            this.debugRenderers.add(new BlockOutlineDebugRenderer(minecraftClient));
        }

        if (SharedConstants.VILLAGE_SECTIONS) {
            this.debugRenderers.add(new VillageSectionsDebugRenderer());
        }

        if (SharedConstants.BRAIN) {
            this.debugRenderers.add(new BrainDebugRenderer(minecraftClient));
        }

        if (SharedConstants.POI) {
            this.debugRenderers.add(new PoiDebugRenderer(new BrainDebugRenderer(minecraftClient)));
        }

        if (SharedConstants.BEES) {
            this.debugRenderers.add(new BeeDebugRenderer(minecraftClient));
        }

        if (SharedConstants.RAIDS) {
            this.debugRenderers.add(new RaidCenterDebugRenderer(minecraftClient));
        }

        if (SharedConstants.GOAL_SELECTOR) {
            this.debugRenderers.add(new GoalSelectorDebugRenderer(minecraftClient));
        }

        if (SharedConstants.CHUNKS) {
            this.debugRenderers.add(new ChunkLoadingDebugRenderer(minecraftClient));
        }

        if (SharedConstants.GAME_EVENT_LISTENERS) {
            this.debugRenderers.add(new GameEventDebugRenderer());
        }

        if (SharedConstants.SKY_LIGHT_SECTIONS) {
            this.debugRenderers.add(new LightDebugRenderer(minecraftClient, LightType.SKY));
        }

        if (SharedConstants.BREEZE_MOB) {
            this.debugRenderers.add(new BreezeDebugRenderer(minecraftClient));
        }

        if (SharedConstants.ENTITY_BLOCK_INTERSECTION) {
            this.debugRenderers.add(new EntityBlockIntersectionsDebugRenderer());
        }

        this.lateDebugRenderers.add(new ChunkDebugRenderer(minecraftClient));
    }

    public void render(
        MatrixStack matrices,
        Frustum frustum,
        VertexConsumerProvider.Immediate vertexConsumers,
        double cameraX,
        double cameraY,
        double cameraZ,
        boolean lateDebug
    ) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        DebugDataStore debugDataStore = minecraftClient.getNetworkHandler().getDebugDataStore();
        if (minecraftClient.debugHudEntryList.getVersion() != this.currentVersion) {
            this.currentVersion = minecraftClient.debugHudEntryList.getVersion();
            this.initRenderers();
        }

        for (DebugRenderer.Renderer renderer : lateDebug ? this.lateDebugRenderers : this.debugRenderers) {
            renderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore, frustum);
        }
    }

    public static Optional<Entity> getTargetedEntity(@Nullable Entity entity, int maxDistance) {
        if (entity == null) {
            return Optional.empty();
        } else {
            Vec3d vec3d = entity.getEyePos();
            Vec3d vec3d2 = entity.getRotationVec(1.0F).multiply(maxDistance);
            Vec3d vec3d3 = vec3d.add(vec3d2);
            Box box = entity.getBoundingBox().stretch(vec3d2).expand(1.0);
            int i = maxDistance * maxDistance;
            EntityHitResult entityHitResult = ProjectileUtil.raycast(entity, vec3d, vec3d3, box, EntityPredicates.CAN_HIT, i);
            if (entityHitResult == null) {
                return Optional.empty();
            } else {
                return vec3d.squaredDistanceTo(entityHitResult.getPos()) > i ? Optional.empty() : Optional.of(entityHitResult.getEntity());
            }
        }
    }

    public static void drawBlockBox(MatrixStack matrices, VertexConsumerProvider vertexConsumers, BlockPos pos, float red, float green, float blue, float alpha) {
        drawBox(matrices, vertexConsumers, pos, pos.add(1, 1, 1), red, green, blue, alpha);
    }

    public static void drawBox(
        MatrixStack matrices, VertexConsumerProvider vertexConsumers, BlockPos pos1, BlockPos pos2, float red, float green, float blue, float alpha
    ) {
        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        if (camera.isReady()) {
            Vec3d vec3d = camera.getPos().negate();
            Box box = Box.enclosing(pos1, pos2).offset(vec3d);
            drawBox(matrices, vertexConsumers, box, red, green, blue, alpha);
        }
    }

    public static void drawBox(
        MatrixStack matrices, VertexConsumerProvider vertexConsumers, BlockPos pos, float expand, float red, float green, float blue, float alpha
    ) {
        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        if (camera.isReady()) {
            Vec3d vec3d = camera.getPos().negate();
            Box box = new Box(pos).offset(vec3d).expand(expand);
            drawBox(matrices, vertexConsumers, box, red, green, blue, alpha);
        }
    }

    public static void drawBox(MatrixStack matrices, VertexConsumerProvider vertexConsumers, Box box, float red, float green, float blue, float alpha) {
        drawBox(matrices, vertexConsumers, box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, red, green, blue, alpha);
    }

    public static void drawBox(
        MatrixStack matrices,
        VertexConsumerProvider vertexConsumers,
        double minX,
        double minY,
        double minZ,
        double maxX,
        double maxY,
        double maxZ,
        float red,
        float green,
        float blue,
        float alpha
    ) {
        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getDebugFilledBox());
        VertexRendering.drawFilledBox(matrices, vertexConsumer, minX, minY, minZ, maxX, maxY, maxZ, red, green, blue, alpha);
    }

    public static void drawFloatingText(
        MatrixStack matrices, VertexConsumerProvider vertexConsumers, String string, BlockPos pos, int lineNumber, int color, float size
    ) {
        double d = 1.3;
        double e = 0.2;
        double f = pos.getX() + 0.5;
        double g = pos.getY() + 1.3 + lineNumber * 0.2;
        double h = pos.getZ() + 0.5;
        drawString(matrices, vertexConsumers, string, f, g, h, color, size, true, 0.0F, true);
    }

    public static void drawLargeFloatingText(
        MatrixStack matrices, VertexConsumerProvider vertexConsumers, Entity pos, int lineNumber, String string, int color, float size
    ) {
        double d = 2.4;
        double e = 0.25;
        double f = pos.getBlockX() + 0.5;
        double g = pos.getY() + 2.4 + lineNumber * 0.25;
        double h = pos.getBlockZ() + 0.5;
        float i = 0.5F;
        drawString(matrices, vertexConsumers, string, f, g, h, color, size, false, 0.5F, true);
    }

    public static void drawString(MatrixStack matrices, VertexConsumerProvider vertexConsumers, String string, int x, int y, int z, int color) {
        drawString(matrices, vertexConsumers, string, x + 0.5, y + 0.5, z + 0.5, color);
    }

    public static void drawString(MatrixStack matrices, VertexConsumerProvider vertexConsumers, String string, double x, double y, double z, int color) {
        drawString(matrices, vertexConsumers, string, x, y, z, color, 0.02F);
    }

    public static void drawString(
        MatrixStack matrices, VertexConsumerProvider vertexConsumers, String string, double x, double y, double z, int color, float size
    ) {
        drawString(matrices, vertexConsumers, string, x, y, z, color, size, true, 0.0F, false);
    }

    public static void drawString(
        MatrixStack matrices,
        VertexConsumerProvider vertexConsumers,
        String string,
        double x,
        double y,
        double z,
        int color,
        float size,
        boolean center,
        float offset,
        boolean visibleThroughObjects
    ) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Camera camera = minecraftClient.gameRenderer.getCamera();
        if (camera.isReady() && minecraftClient.getEntityRenderDispatcher().gameOptions != null) {
            TextRenderer textRenderer = minecraftClient.textRenderer;
            double d = camera.getPos().x;
            double e = camera.getPos().y;
            double f = camera.getPos().z;
            matrices.push();
            matrices.translate((float)(x - d), (float)(y - e) + 0.07F, (float)(z - f));
            matrices.multiply(camera.getRotation());
            matrices.scale(size, -size, size);
            float g = center ? -textRenderer.getWidth(string) / 2.0F : 0.0F;
            g -= offset / size;
            textRenderer.draw(
                string,
                g,
                0.0F,
                color,
                false,
                matrices.peek().getPositionMatrix(),
                vertexConsumers,
                visibleThroughObjects ? TextRenderer.TextLayerType.SEE_THROUGH : TextRenderer.TextLayerType.NORMAL,
                0,
                LightmapTextureManager.MAX_LIGHT_COORDINATE
            );
            matrices.pop();
        }
    }

    private static Vec3d hueToRgb(float hue) {
        float f = 5.99999F;
        int i = (int)(MathHelper.clamp(hue, 0.0F, 1.0F) * 5.99999F);
        float g = hue * 5.99999F - i;

        return switch (i) {
            case 0 -> new Vec3d(1.0, g, 0.0);
            case 1 -> new Vec3d(1.0F - g, 1.0, 0.0);
            case 2 -> new Vec3d(0.0, 1.0, g);
            case 3 -> new Vec3d(0.0, 1.0 - g, 1.0);
            case 4 -> new Vec3d(g, 0.0, 1.0);
            case 5 -> new Vec3d(1.0, 0.0, 1.0 - g);
            default -> throw new IllegalStateException("Unexpected value: " + i);
        };
    }

    private static Vec3d shiftHue(float r, float g, float b, float dHue) {
        Vec3d vec3d = hueToRgb(dHue).multiply(r);
        Vec3d vec3d2 = hueToRgb((dHue + 0.33333334F) % 1.0F).multiply(g);
        Vec3d vec3d3 = hueToRgb((dHue + 0.6666667F) % 1.0F).multiply(b);
        Vec3d vec3d4 = vec3d.add(vec3d2).add(vec3d3);
        double d = Math.max(Math.max(1.0, vec3d4.x), Math.max(vec3d4.y, vec3d4.z));
        return new Vec3d(vec3d4.x / d, vec3d4.y / d, vec3d4.z / d);
    }

    public static void drawVoxelShapeOutlines(
        MatrixStack matrices,
        VertexConsumer vertexConsumer,
        VoxelShape shape,
        double offsetX,
        double offsetY,
        double offsetZ,
        float red,
        float green,
        float blue,
        float alpha,
        boolean bl
    ) {
        List<Box> list = shape.getBoundingBoxes();
        if (!list.isEmpty()) {
            int i = bl ? list.size() : list.size() * 8;
            VertexRendering.drawOutline(
                matrices, vertexConsumer, VoxelShapes.cuboid(list.get(0)), offsetX, offsetY, offsetZ, ColorHelper.fromFloats(alpha, red, green, blue)
            );

            for (int j = 1; j < list.size(); j++) {
                Box box = list.get(j);
                float f = (float)j / i;
                Vec3d vec3d = shiftHue(red, green, blue, f);
                VertexRendering.drawOutline(
                    matrices,
                    vertexConsumer,
                    VoxelShapes.cuboid(box),
                    offsetX,
                    offsetY,
                    offsetZ,
                    ColorHelper.fromFloats(alpha, (float)vec3d.x, (float)vec3d.y, (float)vec3d.z)
                );
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public interface Renderer {
        void render(
            MatrixStack matrices, VertexConsumerProvider vertexConsumers, double cameraX, double cameraY, double cameraZ, DebugDataStore store, Frustum frustum
        );
    }
}

