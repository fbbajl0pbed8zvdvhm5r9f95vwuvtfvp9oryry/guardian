package net.minecraft.client.render.debug;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.unmapped.C_43995598;
import net.minecraft.unmapped.C_75775536;
import net.minecraft.unmapped.C_91716703;
import net.minecraft.unmapped.C_94774494;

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
    public final C_75775536 f_76302569;
    public final C_91716703 f_29637303;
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
        this.f_76302569 = new C_75775536(minecraft);
        this.f_29637303 = new C_91716703(minecraft);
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

        if (this.f_85013030) {
            this.f_15612677.render(l);
        }

        if (this.f_30391511) {
            this.f_76302569.render(l);
        }

        if (this.f_30391511) {
            this.f_29637303.render(l);
        }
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
        if (camera.m_51558078() && minecraft.getEntityRenderDispatcher() != null && minecraft.getEntityRenderDispatcher().options != null) {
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
            GlStateManager.disableLighting();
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
            GlStateManager.enableLighting();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.popMatrix();
            GlStateManager.enableDepth();
        }
    }

    @Environment(EnvType.CLIENT)
    public interface SimpleDebugRenderer {
        void render(long l);
    }
}

