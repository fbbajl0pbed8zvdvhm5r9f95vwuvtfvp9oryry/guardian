package net.minecraft.world.debug.gizmo;

import net.minecraft.client.render.DrawStyle;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.Vec3d;

public record BoxGizmo(Box aabb, DrawStyle style, boolean coloredCornerStroke) implements Gizmo {
    @Override
    public void draw(GizmoDrawer consumer, float f) {
        double d = this.aabb.minX;
        double e = this.aabb.minY;
        double g = this.aabb.minZ;
        double h = this.aabb.maxX;
        double i = this.aabb.maxY;
        double j = this.aabb.maxZ;
        if (this.style.hasFill()) {
            int k = this.style.method_75854(f);
            consumer.addQuad(new Vec3d(h, e, g), new Vec3d(h, i, g), new Vec3d(h, i, j), new Vec3d(h, e, j), k);
            consumer.addQuad(new Vec3d(d, e, g), new Vec3d(d, e, j), new Vec3d(d, i, j), new Vec3d(d, i, g), k);
            consumer.addQuad(new Vec3d(d, e, g), new Vec3d(d, i, g), new Vec3d(h, i, g), new Vec3d(h, e, g), k);
            consumer.addQuad(new Vec3d(d, e, j), new Vec3d(h, e, j), new Vec3d(h, i, j), new Vec3d(d, i, j), k);
            consumer.addQuad(new Vec3d(d, i, g), new Vec3d(d, i, j), new Vec3d(h, i, j), new Vec3d(h, i, g), k);
            consumer.addQuad(new Vec3d(d, e, g), new Vec3d(h, e, g), new Vec3d(h, e, j), new Vec3d(d, e, j), k);
        }

        if (this.style.hasStroke()) {
            int l = this.style.method_75853(f);
            consumer.addLine(new Vec3d(d, e, g), new Vec3d(h, e, g), this.coloredCornerStroke ? ColorHelper.mix(l, -34953) : l, this.style.strokeWidth());
            consumer.addLine(new Vec3d(d, e, g), new Vec3d(d, i, g), this.coloredCornerStroke ? ColorHelper.mix(l, -8913033) : l, this.style.strokeWidth());
            consumer.addLine(new Vec3d(d, e, g), new Vec3d(d, e, j), this.coloredCornerStroke ? ColorHelper.mix(l, -8947713) : l, this.style.strokeWidth());
            consumer.addLine(new Vec3d(h, e, g), new Vec3d(h, i, g), l, this.style.strokeWidth());
            consumer.addLine(new Vec3d(h, i, g), new Vec3d(d, i, g), l, this.style.strokeWidth());
            consumer.addLine(new Vec3d(d, i, g), new Vec3d(d, i, j), l, this.style.strokeWidth());
            consumer.addLine(new Vec3d(d, i, j), new Vec3d(d, e, j), l, this.style.strokeWidth());
            consumer.addLine(new Vec3d(d, e, j), new Vec3d(h, e, j), l, this.style.strokeWidth());
            consumer.addLine(new Vec3d(h, e, j), new Vec3d(h, e, g), l, this.style.strokeWidth());
            consumer.addLine(new Vec3d(d, i, j), new Vec3d(h, i, j), l, this.style.strokeWidth());
            consumer.addLine(new Vec3d(h, e, j), new Vec3d(h, i, j), l, this.style.strokeWidth());
            consumer.addLine(new Vec3d(h, i, g), new Vec3d(h, i, j), l, this.style.strokeWidth());
        }
    }
}

