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
    private static final int field_63587 = ColorHelper.fromFloats(1.0F, 0.25F, 0.25F, 1.0F);

    public ChunkBorderDebugRenderer(MinecraftClient client) {
        this.client = client;
    }

    @Override
    public void render(double d, double cameraX, double cameraY, DebugDataStore store, Frustum frustum, float tickDelta) {
        Entity entity = this.client.gameRenderer.getCamera().getFocusedEntity();
        float f = this.client.world.getBottomY();
        float g = this.client.world.getTopYInclusive() + 1;
        ChunkSectionPos chunkSectionPos = ChunkSectionPos.from(entity.getBlockPos());
        double e = chunkSectionPos.getMinX();
        double h = chunkSectionPos.getMinZ();

        for (int i = -16; i <= 32; i += 16) {
            for (int j = -16; j <= 32; j += 16) {
                GizmoDrawing.line(new Vec3d(e + i, f, h + j), new Vec3d(e + i, g, h + j), ColorHelper.fromFloats(0.5F, 1.0F, 0.0F, 0.0F), 4.0F);
            }
        }

        for (int k = 2; k < 16; k += 2) {
            int l = k % 4 == 0 ? DARK_CYAN : YELLOW;
            GizmoDrawing.line(new Vec3d(e + k, f, h), new Vec3d(e + k, g, h), l, 1.0F);
            GizmoDrawing.line(new Vec3d(e + k, f, h + 16.0), new Vec3d(e + k, g, h + 16.0), l, 1.0F);
        }

        for (int m = 2; m < 16; m += 2) {
            int n = m % 4 == 0 ? DARK_CYAN : YELLOW;
            GizmoDrawing.line(new Vec3d(e, f, h + m), new Vec3d(e, g, h + m), n, 1.0F);
            GizmoDrawing.line(new Vec3d(e + 16.0, f, h + m), new Vec3d(e + 16.0, g, h + m), n, 1.0F);
        }

        for (int o = this.client.world.getBottomY(); o <= this.client.world.getTopYInclusive() + 1; o += 2) {
            float p = o;
            int q = o % 8 == 0 ? DARK_CYAN : YELLOW;
            GizmoDrawing.line(new Vec3d(e, p, h), new Vec3d(e, p, h + 16.0), q, 1.0F);
            GizmoDrawing.line(new Vec3d(e, p, h + 16.0), new Vec3d(e + 16.0, p, h + 16.0), q, 1.0F);
            GizmoDrawing.line(new Vec3d(e + 16.0, p, h + 16.0), new Vec3d(e + 16.0, p, h), q, 1.0F);
            GizmoDrawing.line(new Vec3d(e + 16.0, p, h), new Vec3d(e, p, h), q, 1.0F);
        }

        for (int r = 0; r <= 16; r += 16) {
            for (int s = 0; s <= 16; s += 16) {
                GizmoDrawing.line(new Vec3d(e + r, f, h + s), new Vec3d(e + r, g, h + s), field_63587, 4.0F);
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
                DrawStyle.stroked(field_63587, 1.0F)
            )
            .ignoreOcclusion();

        for (int t = this.client.world.getBottomY(); t <= this.client.world.getTopYInclusive() + 1; t += 16) {
            GizmoDrawing.line(new Vec3d(e, t, h), new Vec3d(e, t, h + 16.0), field_63587, 4.0F);
            GizmoDrawing.line(new Vec3d(e, t, h + 16.0), new Vec3d(e + 16.0, t, h + 16.0), field_63587, 4.0F);
            GizmoDrawing.line(new Vec3d(e + 16.0, t, h + 16.0), new Vec3d(e + 16.0, t, h), field_63587, 4.0F);
            GizmoDrawing.line(new Vec3d(e + 16.0, t, h), new Vec3d(e, t, h), field_63587, 4.0F);
        }
    }
}

