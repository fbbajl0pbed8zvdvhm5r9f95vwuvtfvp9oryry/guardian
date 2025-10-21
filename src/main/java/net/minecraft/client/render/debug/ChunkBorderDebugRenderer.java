package net.minecraft.client.render.debug;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.client.render.Frustum;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.DebugDataStore;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

@Environment(EnvType.CLIENT)
public class ChunkBorderDebugRenderer implements DebugRenderer.Renderer {
    private static final float field_63585 = 4.0F;
    private static final float field_63586 = 1.0F;
    private final MinecraftClient client;
    private static final int DARK_CYAN = ColorHelper.getArgb(255, 0, 155, 155);
    private static final int YELLOW = ColorHelper.getArgb(255, 255, 255, 0);
    private static final int LIGHT_RED = ColorHelper.fromFloats(1.0F, 0.25F, 0.25F, 1.0F);

    public ChunkBorderDebugRenderer(MinecraftClient client) {
        this.client = client;
    }

    @Override
    public void render(double cameraX, double cameraY, double cameraZ, DebugDataStore store, Frustum frustum, float tickProgress) {
        Entity entity = this.client.gameRenderer.getCamera().getFocusedEntity();
        float f = this.client.world.getBottomY();
        float g = this.client.world.getTopYInclusive() + 1;
        ChunkSectionPos chunkSectionPos = ChunkSectionPos.from(entity.getBlockPos());
        double d = chunkSectionPos.getMinX();
        double e = chunkSectionPos.getMinZ();

        for (int i = -16; i <= 32; i += 16) {
            for (int j = -16; j <= 32; j += 16) {
                GizmoDrawing.line(new Vec3d(d + i, f, e + j), new Vec3d(d + i, g, e + j), ColorHelper.fromFloats(0.5F, 1.0F, 0.0F, 0.0F), 4.0F);
            }
        }

        for (int k = 2; k < 16; k += 2) {
            int l = k % 4 == 0 ? DARK_CYAN : YELLOW;
            GizmoDrawing.line(new Vec3d(d + k, f, e), new Vec3d(d + k, g, e), l, 1.0F);
            GizmoDrawing.line(new Vec3d(d + k, f, e + 16.0), new Vec3d(d + k, g, e + 16.0), l, 1.0F);
        }

        for (int m = 2; m < 16; m += 2) {
            int n = m % 4 == 0 ? DARK_CYAN : YELLOW;
            GizmoDrawing.line(new Vec3d(d, f, e + m), new Vec3d(d, g, e + m), n, 1.0F);
            GizmoDrawing.line(new Vec3d(d + 16.0, f, e + m), new Vec3d(d + 16.0, g, e + m), n, 1.0F);
        }

        for (int o = this.client.world.getBottomY(); o <= this.client.world.getTopYInclusive() + 1; o += 2) {
            float h = o;
            int p = o % 8 == 0 ? DARK_CYAN : YELLOW;
            GizmoDrawing.line(new Vec3d(d, h, e), new Vec3d(d, h, e + 16.0), p, 1.0F);
            GizmoDrawing.line(new Vec3d(d, h, e + 16.0), new Vec3d(d + 16.0, h, e + 16.0), p, 1.0F);
            GizmoDrawing.line(new Vec3d(d + 16.0, h, e + 16.0), new Vec3d(d + 16.0, h, e), p, 1.0F);
            GizmoDrawing.line(new Vec3d(d + 16.0, h, e), new Vec3d(d, h, e), p, 1.0F);
        }

        for (int q = 0; q <= 16; q += 16) {
            for (int r = 0; r <= 16; r += 16) {
                GizmoDrawing.line(new Vec3d(d + q, f, e + r), new Vec3d(d + q, g, e + r), LIGHT_RED, 4.0F);
            }
        }

        GizmoDrawing.box(
                new Box(
                    chunkSectionPos.getMinX(),
                    chunkSectionPos.getMinY(),
                    chunkSectionPos.getMinZ(),
                    chunkSectionPos.getMaxX() + 1,
                    chunkSectionPos.getMaxY() + 1,
                    chunkSectionPos.getMaxZ() + 1
                ),
                DrawStyle.stroked(LIGHT_RED, 1.0F)
            )
            .ignoreOcclusion();

        for (int s = this.client.world.getBottomY(); s <= this.client.world.getTopYInclusive() + 1; s += 16) {
            GizmoDrawing.line(new Vec3d(d, s, e), new Vec3d(d, s, e + 16.0), LIGHT_RED, 4.0F);
            GizmoDrawing.line(new Vec3d(d, s, e + 16.0), new Vec3d(d + 16.0, s, e + 16.0), LIGHT_RED, 4.0F);
            GizmoDrawing.line(new Vec3d(d + 16.0, s, e + 16.0), new Vec3d(d + 16.0, s, e), LIGHT_RED, 4.0F);
            GizmoDrawing.line(new Vec3d(d + 16.0, s, e), new Vec3d(d, s, e), LIGHT_RED, 4.0F);
        }
    }
}

