package net.minecraft.client.render.debug;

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
    public final PathfindingDebugRenderer pathfindingDebugRenderer = new PathfindingDebugRenderer();
    public final DebugRenderer.Renderer waterDebugRenderer;
    public final DebugRenderer.Renderer chunkBorderDebugRenderer;
    public final DebugRenderer.Renderer heightmapDebugRenderer;
    public final DebugRenderer.Renderer collisionDebugRenderer;
    public final DebugRenderer.Renderer supportingBlockDebugRenderer;
    public final NeighborUpdateDebugRenderer neighborUpdateDebugRenderer;
    public final RedstoneUpdateOrderDebugRenderer redstoneUpdateOrderDebugRenderer;
    public final StructureDebugRenderer structureDebugRenderer;
    public final DebugRenderer.Renderer skyLightDebugRenderer;
    public final DebugRenderer.Renderer blockOutlineDebugRenderer;
    public final DebugRenderer.Renderer chunkLoadingDebugRenderer;
    public final BrainDebugRenderer brainDebugRenderer;
    public final PoiDebugRenderer poiDebugRenderer;
    public final VillageSectionsDebugRenderer villageSectionsDebugRenderer;
    public final BeeDebugRenderer beeDebugRenderer;
    public final RaidCenterDebugRenderer raidCenterDebugRenderer;
    public final GoalSelectorDebugRenderer goalSelectorDebugRenderer;
    public final GameTestDebugRenderer gameTestDebugRenderer;
    public final EntityBlockIntersectionsDebugRenderer entityBlockIntersectionsDebugRenderer;
    public final GameEventDebugRenderer gameEventDebugRenderer;
    public final LightDebugRenderer lightDebugRenderer;
    public final BreezeDebugRenderer breezeDebugRenderer;
    public final ChunkDebugRenderer chunkDebugRenderer;
    public final OctreeDebugRenderer octreeDebugRenderer;

    public DebugRenderer(MinecraftClient client) {
        this.waterDebugRenderer = new WaterDebugRenderer(client);
        this.chunkBorderDebugRenderer = new ChunkBorderDebugRenderer(client);
        this.heightmapDebugRenderer = new HeightmapDebugRenderer(client);
        this.collisionDebugRenderer = new CollisionDebugRenderer(client);
        this.supportingBlockDebugRenderer = new SupportingBlockDebugRenderer(client);
        this.neighborUpdateDebugRenderer = new NeighborUpdateDebugRenderer();
        this.redstoneUpdateOrderDebugRenderer = new RedstoneUpdateOrderDebugRenderer();
        this.structureDebugRenderer = new StructureDebugRenderer();
        this.skyLightDebugRenderer = new SkyLightDebugRenderer(client);
        this.blockOutlineDebugRenderer = new BlockOutlineDebugRenderer(client);
        this.chunkLoadingDebugRenderer = new ChunkLoadingDebugRenderer(client);
        this.brainDebugRenderer = new BrainDebugRenderer(client);
        this.poiDebugRenderer = new PoiDebugRenderer(this.brainDebugRenderer);
        this.villageSectionsDebugRenderer = new VillageSectionsDebugRenderer();
        this.beeDebugRenderer = new BeeDebugRenderer(client);
        this.raidCenterDebugRenderer = new RaidCenterDebugRenderer(client);
        this.goalSelectorDebugRenderer = new GoalSelectorDebugRenderer(client);
        this.gameTestDebugRenderer = new GameTestDebugRenderer();
        this.entityBlockIntersectionsDebugRenderer = new EntityBlockIntersectionsDebugRenderer();
        this.gameEventDebugRenderer = new GameEventDebugRenderer();
        this.lightDebugRenderer = new LightDebugRenderer(client, LightType.SKY);
        this.breezeDebugRenderer = new BreezeDebugRenderer(client);
        this.chunkDebugRenderer = new ChunkDebugRenderer(client);
        this.octreeDebugRenderer = new OctreeDebugRenderer(client);
    }

    public void reset() {
        this.pathfindingDebugRenderer.clear();
        this.waterDebugRenderer.clear();
        this.chunkBorderDebugRenderer.clear();
        this.heightmapDebugRenderer.clear();
        this.collisionDebugRenderer.clear();
        this.supportingBlockDebugRenderer.clear();
        this.neighborUpdateDebugRenderer.clear();
        this.structureDebugRenderer.clear();
        this.skyLightDebugRenderer.clear();
        this.blockOutlineDebugRenderer.clear();
        this.chunkLoadingDebugRenderer.clear();
        this.brainDebugRenderer.clear();
        this.poiDebugRenderer.clear();
        this.villageSectionsDebugRenderer.clear();
        this.beeDebugRenderer.clear();
        this.raidCenterDebugRenderer.clear();
        this.goalSelectorDebugRenderer.clear();
        this.gameTestDebugRenderer.clear();
        this.gameEventDebugRenderer.clear();
        this.lightDebugRenderer.clear();
        this.chunkDebugRenderer.clear();
    }

    public void render(MatrixStack matrices, Frustum frustum, VertexConsumerProvider.Immediate vertexConsumers, double cameraX, double cameraY, double cameraZ) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        DebugDataStore debugDataStore = minecraftClient.getNetworkHandler().method_74750();
        if (SharedConstants.PATHFINDING) {
            this.pathfindingDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        if (minecraftClient.debugHudEntryList.isEntryVisible(DebugHudEntries.CHUNK_BORDERS) && !minecraftClient.hasReducedDebugInfo()) {
            this.chunkBorderDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        if (minecraftClient.debugHudEntryList.isEntryVisible(DebugHudEntries.CHUNK_SECTION_OCTREE)) {
            this.octreeDebugRenderer.render(matrices, frustum, vertexConsumers, cameraX, cameraY, cameraZ);
        }

        if (SharedConstants.WATER) {
            this.waterDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        if (SharedConstants.HEIGHTMAP) {
            this.heightmapDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        if (SharedConstants.COLLISION) {
            this.collisionDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        if (SharedConstants.SUPPORT_BLOCKS) {
            this.supportingBlockDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        if (SharedConstants.NEIGHBORSUPDATE) {
            this.neighborUpdateDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        if (SharedConstants.EXPERIMENTAL_REDSTONEWIRE_UPDATE_ORDER) {
            this.redstoneUpdateOrderDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        if (SharedConstants.STRUCTURES) {
            this.structureDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        if (SharedConstants.LIGHT) {
            this.skyLightDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        if (SharedConstants.SOLID_FACE) {
            this.blockOutlineDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        if (SharedConstants.VILLAGE_SECTIONS) {
            this.villageSectionsDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        if (SharedConstants.BRAIN) {
            this.brainDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        if (SharedConstants.POI) {
            this.poiDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        if (SharedConstants.BEES) {
            this.beeDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        if (SharedConstants.RAIDS) {
            this.raidCenterDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        if (SharedConstants.GOAL_SELECTOR) {
            this.goalSelectorDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        if (SharedConstants.CHUNKS) {
            this.chunkLoadingDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        if (SharedConstants.GAME_EVENT_LISTENERS) {
            this.gameEventDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        if (SharedConstants.SKY_LIGHT_SECTIONS) {
            this.lightDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        if (SharedConstants.BREEZE_MOB) {
            this.breezeDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        if (SharedConstants.ENTITY_BLOCK_INTERSECTION) {
            this.entityBlockIntersectionsDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
        }

        this.gameTestDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
    }

    public void renderLate(MatrixStack matrices, VertexConsumerProvider.Immediate vertexConsumers, double cameraX, double cameraY, double cameraZ) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        DebugDataStore debugDataStore = minecraftClient.getNetworkHandler().method_74750();
        this.chunkDebugRenderer.render(matrices, vertexConsumers, cameraX, cameraY, cameraZ, debugDataStore);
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
        MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, String string, BlockPos blockPos, int i, int j, float f
    ) {
        double d = 1.3;
        double e = 0.2;
        double g = blockPos.getX() + 0.5;
        double h = blockPos.getY() + 1.3 + i * 0.2;
        double k = blockPos.getZ() + 0.5;
        drawString(matrixStack, vertexConsumerProvider, string, g, h, k, j, f, true, 0.0F, true);
    }

    public static void method_74784(MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, Entity entity, int i, String string, int j, float f) {
        double d = 2.4;
        double e = 0.25;
        double g = entity.getBlockX() + 0.5;
        double h = entity.getY() + 2.4 + i * 0.25;
        double k = entity.getBlockZ() + 0.5;
        float l = 0.5F;
        drawString(matrixStack, vertexConsumerProvider, string, g, h, k, j, f, false, 0.5F, true);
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
        void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, double cameraX, double cameraY, double cameraZ, DebugDataStore store);

        default void clear() {
        }
    }
}

