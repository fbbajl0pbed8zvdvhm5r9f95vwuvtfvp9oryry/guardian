package net.minecraft.client.renderer.debug;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.SectionPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class ChunkBorderRenderer implements DebugRenderer.SimpleDebugRenderer {
    private static final float THICK_WIDTH = 4.0F;
    private static final float THIN_WIDTH = 1.0F;
    private final Minecraft minecraft;
    private static final int CELL_BORDER = ARGB.color(255, 0, 155, 155);
    private static final int YELLOW = ARGB.color(255, 255, 255, 0);
    private static final int MAJOR_LINES = ARGB.colorFromFloat(1.0F, 0.25F, 0.25F, 1.0F);

    public ChunkBorderRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void emitGizmos(double d, double e, double f, DebugValueAccess debugValueAccess, Frustum frustum, float g) {
        Entity entity = this.minecraft.gameRenderer.getMainCamera().entity();
        float h = this.minecraft.level.getMinY();
        float i = this.minecraft.level.getMaxY() + 1;
        SectionPos sectionPos = SectionPos.of(entity.blockPosition());
        double j = sectionPos.minBlockX();
        double k = sectionPos.minBlockZ();

        for (int l = -16; l <= 32; l += 16) {
            for (int m = -16; m <= 32; m += 16) {
                Gizmos.line(new Vec3(j + l, h, k + m), new Vec3(j + l, i, k + m), ARGB.colorFromFloat(0.5F, 1.0F, 0.0F, 0.0F), 4.0F);
            }
        }

        for (int n = 2; n < 16; n += 2) {
            int o = n % 4 == 0 ? CELL_BORDER : YELLOW;
            Gizmos.line(new Vec3(j + n, h, k), new Vec3(j + n, i, k), o, 1.0F);
            Gizmos.line(new Vec3(j + n, h, k + 16.0), new Vec3(j + n, i, k + 16.0), o, 1.0F);
        }

        for (int p = 2; p < 16; p += 2) {
            int q = p % 4 == 0 ? CELL_BORDER : YELLOW;
            Gizmos.line(new Vec3(j, h, k + p), new Vec3(j, i, k + p), q, 1.0F);
            Gizmos.line(new Vec3(j + 16.0, h, k + p), new Vec3(j + 16.0, i, k + p), q, 1.0F);
        }

        for (int r = this.minecraft.level.getMinY(); r <= this.minecraft.level.getMaxY() + 1; r += 2) {
            float s = r;
            int t = r % 8 == 0 ? CELL_BORDER : YELLOW;
            Gizmos.line(new Vec3(j, s, k), new Vec3(j, s, k + 16.0), t, 1.0F);
            Gizmos.line(new Vec3(j, s, k + 16.0), new Vec3(j + 16.0, s, k + 16.0), t, 1.0F);
            Gizmos.line(new Vec3(j + 16.0, s, k + 16.0), new Vec3(j + 16.0, s, k), t, 1.0F);
            Gizmos.line(new Vec3(j + 16.0, s, k), new Vec3(j, s, k), t, 1.0F);
        }

        for (int u = 0; u <= 16; u += 16) {
            for (int v = 0; v <= 16; v += 16) {
                Gizmos.line(new Vec3(j + u, h, k + v), new Vec3(j + u, i, k + v), MAJOR_LINES, 4.0F);
            }
        }

        Gizmos.cuboid(
                new AABB(
                    sectionPos.minBlockX(),
                    sectionPos.minBlockY(),
                    sectionPos.minBlockZ(),
                    sectionPos.maxBlockX() + 1,
                    sectionPos.maxBlockY() + 1,
                    sectionPos.maxBlockZ() + 1
                ),
                GizmoStyle.stroke(MAJOR_LINES, 1.0F)
            )
            .setAlwaysOnTop();

        for (int w = this.minecraft.level.getMinY(); w <= this.minecraft.level.getMaxY() + 1; w += 16) {
            Gizmos.line(new Vec3(j, w, k), new Vec3(j, w, k + 16.0), MAJOR_LINES, 4.0F);
            Gizmos.line(new Vec3(j, w, k + 16.0), new Vec3(j + 16.0, w, k + 16.0), MAJOR_LINES, 4.0F);
            Gizmos.line(new Vec3(j + 16.0, w, k + 16.0), new Vec3(j + 16.0, w, k), MAJOR_LINES, 4.0F);
            Gizmos.line(new Vec3(j + 16.0, w, k), new Vec3(j, w, k), MAJOR_LINES, 4.0F);
        }
    }
}

