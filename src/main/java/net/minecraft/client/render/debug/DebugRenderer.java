package net.minecraft.client.render.debug;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.player.PlayerEntity;

@Environment(EnvType.CLIENT)
public class DebugRenderer {
    public final DebugRenderer.SimpleDebugRenderer pathfindingRenderer;
    public final DebugRenderer.SimpleDebugRenderer waterRenderer;
    public final DebugRenderer.SimpleDebugRenderer chunkBorderRenderer;
    public final DebugRenderer.SimpleDebugRenderer heightMapRenderer;
    public final DebugRenderer.SimpleDebugRenderer collisionRenderer;
    public final DebugRenderer.SimpleDebugRenderer blockUpdateRenderer;
    public final DebugRenderer.SimpleDebugRenderer solidFaceRenderer;
    private boolean renderChunkBorders;
    private boolean renderPathfinding;
    private boolean renderWater;
    private boolean renderHeightMap;
    private boolean renderCollisions;
    private boolean renderBlockUpdates;
    private boolean renderSolidFaces;

    public DebugRenderer(Minecraft minecraft) {
        this.pathfindingRenderer = new PathfindingRenderer(minecraft);
        this.waterRenderer = new WaterRenderer(minecraft);
        this.chunkBorderRenderer = new ChunkBorderRenderer(minecraft);
        this.heightMapRenderer = new HeightMapRenderer(minecraft);
        this.collisionRenderer = new CollisionRenderer(minecraft);
        this.blockUpdateRenderer = new BlockUpdateRenderer(minecraft);
        this.solidFaceRenderer = new SolidFaceRenderer(minecraft);
    }

    public boolean shouldRender() {
        return this.renderChunkBorders
            || this.renderPathfinding
            || this.renderWater
            || this.renderHeightMap
            || this.renderCollisions
            || this.renderBlockUpdates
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

        if (this.renderSolidFaces) {
            this.solidFaceRenderer.render(f, l);
        }
    }

    public static void renderText(String string, int i, int j, int k, float f, int l) {
        renderText(string, i + 0.5, j + 0.5, k + 0.5, f, l);
    }

    public static void renderText(String string, double d, double e, double f, float g, int i) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.getEntityRenderDispatcher() != null && minecraft.getEntityRenderDispatcher().options != null) {
            TextRenderer textRenderer = minecraft.textRenderer;
            PlayerEntity playerEntity = minecraft.player;
            double h = playerEntity.prevX + (playerEntity.x - playerEntity.prevX) * g;
            double j = playerEntity.prevY + (playerEntity.y - playerEntity.prevY) * g;
            double k = playerEntity.prevZ + (playerEntity.z - playerEntity.prevZ) * g;
            GlStateManager.pushMatrix();
            GlStateManager.translatef((float)(d - h), (float)(e - j) + 0.07F, (float)(f - k));
            GlStateManager.normal3f(0.0F, 1.0F, 0.0F);
            GlStateManager.scalef(0.02F, -0.02F, 0.02F);
            EntityRenderDispatcher entityRenderDispatcher = minecraft.getEntityRenderDispatcher();
            GlStateManager.rotatef(-entityRenderDispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef((entityRenderDispatcher.options.perspective == 2 ? 1 : -1) * entityRenderDispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
            GlStateManager.disableLighting();
            GlStateManager.enableTexture();
            GlStateManager.enableDepthTest();
            GlStateManager.depthMask(true);
            GlStateManager.scalef(-1.0F, 1.0F, 1.0F);
            textRenderer.draw(string, -textRenderer.getWidth(string) / 2, 0, i);
            GlStateManager.enableLighting();
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.popMatrix();
        }
    }

    @Environment(EnvType.CLIENT)
    public interface SimpleDebugRenderer {
        void render(float f, long l);
    }
}

