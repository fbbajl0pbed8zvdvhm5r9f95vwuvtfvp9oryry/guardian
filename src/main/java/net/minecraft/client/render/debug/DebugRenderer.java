package net.minecraft.client.render.debug;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.unmapped.C_94774494;
import net.minecraft.util.math.MathHelper;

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
            || this.renderSolidFaces;
    }

    public boolean toggleRenderChunkBorders() {
        this.renderChunkBorders = !this.renderChunkBorders;
        return this.renderChunkBorders;
    }

    public void render(float f, long l) {
        if (this.renderPathfinding) {
            this.pathfindingRenderer.render(f, l);
        }

        if (this.renderChunkBorders && !Minecraft.getInstance().hasReducedDebugInfo()) {
            this.chunkBorderRenderer.render(f, l);
        }

        if (this.renderWater) {
            this.waterRenderer.render(f, l);
        }

        if (this.renderHeightMap) {
            this.heightMapRenderer.render(f, l);
        }

        if (this.renderCollisions) {
            this.collisionRenderer.render(f, l);
        }

        if (this.renderBlockUpdates) {
            this.blockUpdateRenderer.render(f, l);
        }

        if (this.renderCaves) {
            this.caveRenderer.render(f, l);
        }

        if (this.renderStructures) {
            this.structureRenderer.render(f, l);
        }

        if (this.renderSkyLight) {
            this.skyLightRenderer.render(f, l);
        }

        if (this.renderWorldGenAttempts) {
            this.worldGenAttemptRenderer.render(f, l);
        }

        if (this.renderSolidFaces) {
            this.solidFaceRenderer.render(f, l);
        }
    }

    public static void renderText(String string, int i, int j, int k, float f, int l) {
        m_47639228(string, i + 0.5, j + 0.5, k + 0.5, f, l);
    }

    public static void m_47639228(String string, double d, double e, double f, float g, int i) {
        renderText(string, d, e, f, g, i, 0.02F);
    }

    public static void renderText(String string, double d, double e, double f, float g, int i, float h) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.getEntityRenderDispatcher() != null && minecraft.getEntityRenderDispatcher().options != null) {
            TextRenderer textRenderer = minecraft.textRenderer;
            PlayerEntity playerEntity = minecraft.player;
            double j = MathHelper.m_23874002(g, playerEntity.prevX, playerEntity.x);
            double k = MathHelper.m_23874002(g, playerEntity.prevY, playerEntity.y);
            double l = MathHelper.m_23874002(g, playerEntity.prevZ, playerEntity.z);
            GlStateManager.pushMatrix();
            GlStateManager.translate((float)(d - j), (float)(e - k) + 0.07F, (float)(f - l));
            GlStateManager.normal(0.0F, 1.0F, 0.0F);
            GlStateManager.scale(h, -h, h);
            EntityRenderDispatcher entityRenderDispatcher = minecraft.getEntityRenderDispatcher();
            GlStateManager.rotate(-entityRenderDispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate((entityRenderDispatcher.options.perspective == 2 ? 1 : -1) * entityRenderDispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
            GlStateManager.disableLighting();
            GlStateManager.enableBoundTexture();
            GlStateManager.enableDepth();
            GlStateManager.depthMask(true);
            GlStateManager.scale(-1.0F, 1.0F, 1.0F);
            textRenderer.draw(string, -textRenderer.getWidth(string) / 2, 0.0F, i);
            GlStateManager.enableLighting();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.popMatrix();
        }
    }

    @Environment(EnvType.CLIENT)
    public interface SimpleDebugRenderer {
        void render(float f, long l);
    }
}

