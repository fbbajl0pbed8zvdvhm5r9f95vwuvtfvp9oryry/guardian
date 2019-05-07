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
import net.minecraft.unmapped.C_43995598;
import net.minecraft.unmapped.C_75775536;
import net.minecraft.unmapped.C_91001916;
import net.minecraft.unmapped.C_94774494;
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
    public final DebugRenderer.SimpleDebugRenderer f_12526196;
    public final C_43995598 f_15612677;
    public final C_91001916 f_85059798;
    public final C_75775536 f_76302569;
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
    private boolean f_85013030;
    private boolean f_30391511;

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
        this.f_12526196 = new C_94774494(minecraft);
        this.f_15612677 = new C_43995598(minecraft);
        this.f_85059798 = new C_91001916(minecraft);
        this.f_76302569 = new C_75775536(minecraft);
    }

    public void m_92940973() {
        this.pathfindingRenderer.m_04721891();
        this.waterRenderer.m_04721891();
        this.chunkBorderRenderer.m_04721891();
        this.heightMapRenderer.m_04721891();
        this.collisionRenderer.m_04721891();
        this.blockUpdateRenderer.m_04721891();
        this.caveRenderer.m_04721891();
        this.structureRenderer.m_04721891();
        this.skyLightRenderer.m_04721891();
        this.worldGenAttemptRenderer.m_04721891();
        this.solidFaceRenderer.m_04721891();
        this.f_12526196.m_04721891();
        this.f_15612677.m_04721891();
        this.f_85059798.m_04721891();
        this.f_76302569.m_04721891();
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
            || this.f_85013030
            || this.f_30391511;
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

        if (this.f_30391511) {
            this.f_76302569.render(l);
        }
    }

    public static Optional<Entity> m_19498670(@Nullable Entity entity, int i) {
        if (entity == null) {
            return Optional.empty();
        } else {
            Vec3d vec3d = entity.getEyePosition(1.0F);
            Vec3d vec3d2 = entity.getRotationVec(1.0F).scale(i);
            Vec3d vec3d3 = vec3d.add(vec3d2);
            Box box = entity.getShape().m_78709828(vec3d2).expand(1.0);
            int j = i * i;
            Predicate<Entity> predicate = entityx -> !entityx.isSpectator() && entityx.hasCollision();
            EntityHitResult entityHitResult = ProjectileUtils.m_12875869(entity, vec3d, vec3d3, box, predicate, j);
            if (entityHitResult == null) {
                return Optional.empty();
            } else {
                return vec3d.squaredDistanceTo(entityHitResult.getFacePos()) > j ? Optional.empty() : Optional.of(entityHitResult.getEntity());
            }
        }
    }

    public static void m_88592620(BlockPos blockPos, BlockPos blockPos2, float f, float g, float h, float i) {
        Camera camera = Minecraft.getInstance().gameRenderer.m_96156592();
        if (camera.m_51558078()) {
            Vec3d vec3d = camera.m_10610650().m_19614917();
            Box box = new Box(blockPos, blockPos2).move(vec3d);
            m_99961285(box, f, g, h, i);
        }
    }

    public static void m_66875512(BlockPos blockPos, float f, float g, float h, float i, float j) {
        Camera camera = Minecraft.getInstance().gameRenderer.m_96156592();
        if (camera.m_51558078()) {
            Vec3d vec3d = camera.m_10610650().m_19614917();
            Box box = new Box(blockPos).move(vec3d).expand(f);
            m_99961285(box, g, h, i, j);
        }
    }

    public static void m_99961285(Box box, float f, float g, float h, float i) {
        m_38108408(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, f, g, h, i);
    }

    public static void m_38108408(double d, double e, double f, double g, double h, double i, float j, float k, float l, float m) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(5, DefaultVertexFormat.POSITION_COLOR);
        WorldRenderer.addVerticesForShape(bufferBuilder, d, e, f, g, h, i, j, k, l, m);
        tessellator.end();
    }

    public static void renderText(String string, int i, int j, int k, int l) {
        m_47639228(string, i + 0.5, j + 0.5, k + 0.5, l);
    }

    public static void m_47639228(String string, double d, double e, double f, int i) {
        m_05333228(string, d, e, f, i, 0.02F);
    }

    public static void m_05333228(String string, double d, double e, double f, int i, float g) {
        renderText(string, d, e, f, i, g, true, 0.0F, false);
    }

    public static void renderText(String string, double d, double e, double f, int i, float g, boolean bl, float h, boolean bl2) {
        Minecraft minecraft = Minecraft.getInstance();
        Camera camera = minecraft.gameRenderer.m_96156592();
        if (camera.m_51558078() && minecraft.getEntityRenderDispatcher().options != null) {
            TextRenderer textRenderer = minecraft.textRenderer;
            double j = camera.m_10610650().x;
            double k = camera.m_10610650().y;
            double l = camera.m_10610650().z;
            GlStateManager.pushMatrix();
            GlStateManager.translate((float)(d - j), (float)(e - k) + 0.07F, (float)(f - l));
            GlStateManager.normal(0.0F, 1.0F, 0.0F);
            GlStateManager.scale(g, -g, g);
            EntityRenderDispatcher entityRenderDispatcher = minecraft.getEntityRenderDispatcher();
            GlStateManager.rotate(-entityRenderDispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(-entityRenderDispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
            GlStateManager.enableBoundTexture();
            if (bl2) {
                GlStateManager.disableDepth();
            } else {
                GlStateManager.enableDepth();
            }

            GlStateManager.depthMask(true);
            GlStateManager.scale(-1.0F, 1.0F, 1.0F);
            float m = bl ? -textRenderer.getWidth(string) / 2.0F : 0.0F;
            m -= h / g;
            textRenderer.draw(string, m, 0.0F, i);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableDepth();
            GlStateManager.popMatrix();
        }
    }

    @Environment(EnvType.CLIENT)
    public interface SimpleDebugRenderer {
        void render(long l);

        default void m_04721891() {
        }
    }
}

