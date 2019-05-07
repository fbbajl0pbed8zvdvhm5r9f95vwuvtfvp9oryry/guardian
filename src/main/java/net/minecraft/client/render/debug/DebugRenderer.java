package net.minecraft.client.render.debug;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import java.util.Optional;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtils;
import net.minecraft.unmapped.C_1908227;
import net.minecraft.unmapped.C_4764327;
import net.minecraft.unmapped.C_7187768;
import net.minecraft.unmapped.C_9625057;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EntityHitResult;

@Environment(EnvType.CLIENT)
public class DebugRenderer {
    public final PathfindingRenderer pathfindingRenderer;
    public final DebugRenderer.SimpleDebugRenderer waterRenderer;
    public final DebugRenderer.SimpleDebugRenderer chunkBorderRenderer;
    public final DebugRenderer.SimpleDebugRenderer heightMapRenderer;
    public final DebugRenderer.SimpleDebugRenderer collisionRenderer;
    public final DebugRenderer.SimpleDebugRenderer blockUpdateRenderer;
    public final CaveRenderer caveRenderer;
    public final StructureRenderer structureRenderer;
    public final DebugRenderer.SimpleDebugRenderer skyLightRenderer;
    public final DebugRenderer.SimpleDebugRenderer worldGenAttemptRenderer;
    public final DebugRenderer.SimpleDebugRenderer solidFaceRenderer;
    public final DebugRenderer.SimpleDebugRenderer f_7526968;
    public final C_4764327 f_8271246;
    public final C_7187768 f_2419380;
    public final C_9625057 f_2754907;
    private boolean renderChunkBorders;
    private boolean renderPathfinding;
    private boolean renderWater;
    private boolean renderHeightMap;
    private boolean renderCollisions;
    private boolean renderBlockUpdates;
    private boolean renderCaves;
    private boolean renderStructures;
    private boolean renderSkyLight;
    private boolean renderWorldGenAttempts;
    private boolean renderSolidFaces;
    private boolean f_8166369;
    private boolean f_3657059;

    public DebugRenderer(Minecraft minecraft) {
        this.pathfindingRenderer = new PathfindingRenderer(minecraft);
        this.waterRenderer = new WaterRenderer(minecraft);
        this.chunkBorderRenderer = new ChunkBorderRenderer(minecraft);
        this.heightMapRenderer = new HeightMapRenderer(minecraft);
        this.collisionRenderer = new CollisionRenderer(minecraft);
        this.blockUpdateRenderer = new BlockUpdateRenderer(minecraft);
        this.caveRenderer = new CaveRenderer(minecraft);
        this.structureRenderer = new StructureRenderer(minecraft);
        this.skyLightRenderer = new SkyLightRenderer(minecraft);
        this.worldGenAttemptRenderer = new WorldGenAttemptRenderer(minecraft);
        this.solidFaceRenderer = new SolidFaceRenderer(minecraft);
        this.f_7526968 = new C_1908227(minecraft);
        this.f_8271246 = new C_4764327(minecraft);
        this.f_2419380 = new C_7187768(minecraft);
        this.f_2754907 = new C_9625057(minecraft);
    }

    public void m_1944251() {
        this.pathfindingRenderer.m_9673565();
        this.waterRenderer.m_9673565();
        this.chunkBorderRenderer.m_9673565();
        this.heightMapRenderer.m_9673565();
        this.collisionRenderer.m_9673565();
        this.blockUpdateRenderer.m_9673565();
        this.caveRenderer.m_9673565();
        this.structureRenderer.m_9673565();
        this.skyLightRenderer.m_9673565();
        this.worldGenAttemptRenderer.m_9673565();
        this.solidFaceRenderer.m_9673565();
        this.f_7526968.m_9673565();
        this.f_8271246.m_9673565();
        this.f_2419380.m_9673565();
        this.f_2754907.m_9673565();
    }

    public boolean shouldRender() {
        return this.renderChunkBorders
            || this.renderPathfinding
            || this.renderWater
            || this.renderHeightMap
            || this.renderCollisions
            || this.renderBlockUpdates
            || this.renderSkyLight
            || this.renderWorldGenAttempts
            || this.renderSolidFaces
            || this.f_8166369
            || this.f_3657059;
    }

    public boolean toggleRenderChunkBorders() {
        this.renderChunkBorders = !this.renderChunkBorders;
        return this.renderChunkBorders;
    }

    public void render(long l) {
        if (this.renderPathfinding) {
            this.pathfindingRenderer.render(l);
        }

        if (this.renderChunkBorders && !Minecraft.getInstance().hasReducedDebugInfo()) {
            this.chunkBorderRenderer.render(l);
        }

        if (this.renderWater) {
            this.waterRenderer.render(l);
        }

        if (this.renderHeightMap) {
            this.heightMapRenderer.render(l);
        }

        if (this.renderCollisions) {
            this.collisionRenderer.render(l);
        }

        if (this.renderBlockUpdates) {
            this.blockUpdateRenderer.render(l);
        }

        if (this.renderCaves) {
            this.caveRenderer.render(l);
        }

        if (this.renderStructures) {
            this.structureRenderer.render(l);
        }

        if (this.renderSkyLight) {
            this.skyLightRenderer.render(l);
        }

        if (this.renderWorldGenAttempts) {
            this.worldGenAttemptRenderer.render(l);
        }

        if (this.renderSolidFaces) {
            this.solidFaceRenderer.render(l);
        }

        if (this.f_3657059) {
            this.f_2754907.render(l);
        }
    }

    public static Optional<Entity> m_6262243(@Nullable Entity entity, int i) {
        if (entity == null) {
            return Optional.empty();
        } else {
            Vec3d vec3d = entity.getEyePosition(1.0F);
            Vec3d vec3d2 = entity.getRotationVec(1.0F).scale(i);
            Vec3d vec3d3 = vec3d.add(vec3d2);
            Box box = entity.getShape().m_1908384(vec3d2).expand(1.0);
            int j = i * i;
            Predicate<Entity> predicate = entityx -> !entityx.isSpectator() && entityx.hasCollision();
            EntityHitResult entityHitResult = ProjectileUtils.m_9196796(entity, vec3d, vec3d3, box, predicate, j);
            if (entityHitResult == null) {
                return Optional.empty();
            } else {
                return vec3d.squaredDistanceTo(entityHitResult.getFacePos()) > j ? Optional.empty() : Optional.of(entityHitResult.getEntity());
            }
        }
    }

    public static void m_5181403(BlockPos blockPos, BlockPos blockPos2, float f, float g, float h, float i) {
        Camera camera = Minecraft.getInstance().gameRenderer.m_8594964();
        if (camera.m_6099129()) {
            Vec3d vec3d = camera.m_0477329().m_7591842();
            Box box = new Box(blockPos, blockPos2).move(vec3d);
            m_6081733(box, f, g, h, i);
        }
    }

    public static void m_7366644(BlockPos blockPos, float f, float g, float h, float i, float j) {
        Camera camera = Minecraft.getInstance().gameRenderer.m_8594964();
        if (camera.m_6099129()) {
            Vec3d vec3d = camera.m_0477329().m_7591842();
            Box box = new Box(blockPos).move(vec3d).expand(f);
            m_6081733(box, g, h, i, j);
        }
    }

    public static void m_6081733(Box box, float f, float g, float h, float i) {
        m_2243913(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, f, g, h, i);
    }

    public static void m_2243913(double d, double e, double f, double g, double h, double i, float j, float k, float l, float m) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(5, DefaultVertexFormat.POSITION_COLOR);
        WorldRenderer.addVerticesForShape(bufferBuilder, d, e, f, g, h, i, j, k, l, m);
        tessellator.end();
    }

    public static void renderText(String string, int i, int j, int k, int l) {
        m_5314584(string, i + 0.5, j + 0.5, k + 0.5, l);
    }

    public static void m_5314584(String string, double d, double e, double f, int i) {
        m_0505500(string, d, e, f, i, 0.02F);
    }

    public static void m_0505500(String string, double d, double e, double f, int i, float g) {
        renderText(string, d, e, f, i, g, true, 0.0F, false);
    }

    public static void renderText(String string, double d, double e, double f, int i, float g, boolean bl, float h, boolean bl2) {
        Minecraft minecraft = Minecraft.getInstance();
        Camera camera = minecraft.gameRenderer.m_8594964();
        if (camera.m_6099129() && minecraft.getEntityRenderDispatcher().options != null) {
            TextRenderer textRenderer = minecraft.textRenderer;
            double j = camera.m_0477329().x;
            double k = camera.m_0477329().y;
            double l = camera.m_0477329().z;
            GlStateManager.pushMatrix();
            GlStateManager.translatef((float)(d - j), (float)(e - k) + 0.07F, (float)(f - l));
            GlStateManager.normal3f(0.0F, 1.0F, 0.0F);
            GlStateManager.scalef(g, -g, g);
            EntityRenderDispatcher entityRenderDispatcher = minecraft.getEntityRenderDispatcher();
            GlStateManager.rotatef(-entityRenderDispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(-entityRenderDispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
            GlStateManager.enableTexture();
            if (bl2) {
                GlStateManager.disableDepthTest();
            } else {
                GlStateManager.enableDepthTest();
            }

            GlStateManager.depthMask(true);
            GlStateManager.scalef(-1.0F, 1.0F, 1.0F);
            float m = bl ? -textRenderer.getWidth(string) / 2.0F : 0.0F;
            m -= h / g;
            textRenderer.draw(string, m, 0.0F, i);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableDepthTest();
            GlStateManager.popMatrix();
        }
    }

    @Environment(EnvType.CLIENT)
    public interface SimpleDebugRenderer {
        void render(long l);

        default void m_9673565() {
        }
    }
}

