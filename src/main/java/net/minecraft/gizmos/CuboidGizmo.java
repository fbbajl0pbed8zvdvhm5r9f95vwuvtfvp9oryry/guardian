package net.minecraft.gizmos;

import net.minecraft.util.ARGB;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public record CuboidGizmo(AABB aabb, GizmoStyle style, boolean coloredCornerStroke) implements Gizmo {
    @Override
    public void emit(GizmoPrimitives gizmoPrimitives, float f) {
        double d = this.aabb.minX;
        double e = this.aabb.minY;
        double g = this.aabb.minZ;
        double h = this.aabb.maxX;
        double i = this.aabb.maxY;
        double j = this.aabb.maxZ;
        if (this.style.hasFill()) {
            int k = this.style.multipliedFill(f);
            gizmoPrimitives.addQuad(new Vec3(h, e, g), new Vec3(h, i, g), new Vec3(h, i, j), new Vec3(h, e, j), k);
            gizmoPrimitives.addQuad(new Vec3(d, e, g), new Vec3(d, e, j), new Vec3(d, i, j), new Vec3(d, i, g), k);
            gizmoPrimitives.addQuad(new Vec3(d, e, g), new Vec3(d, i, g), new Vec3(h, i, g), new Vec3(h, e, g), k);
            gizmoPrimitives.addQuad(new Vec3(d, e, j), new Vec3(h, e, j), new Vec3(h, i, j), new Vec3(d, i, j), k);
            gizmoPrimitives.addQuad(new Vec3(d, i, g), new Vec3(d, i, j), new Vec3(h, i, j), new Vec3(h, i, g), k);
            gizmoPrimitives.addQuad(new Vec3(d, e, g), new Vec3(h, e, g), new Vec3(h, e, j), new Vec3(d, e, j), k);
        }

        if (this.style.hasStroke()) {
            int l = this.style.multipliedStroke(f);
            gizmoPrimitives.addLine(new Vec3(d, e, g), new Vec3(h, e, g), this.coloredCornerStroke ? ARGB.multiply(l, -34953) : l, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(d, e, g), new Vec3(d, i, g), this.coloredCornerStroke ? ARGB.multiply(l, -8913033) : l, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(d, e, g), new Vec3(d, e, j), this.coloredCornerStroke ? ARGB.multiply(l, -8947713) : l, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(h, e, g), new Vec3(h, i, g), l, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(h, i, g), new Vec3(d, i, g), l, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(d, i, g), new Vec3(d, i, j), l, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(d, i, j), new Vec3(d, e, j), l, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(d, e, j), new Vec3(h, e, j), l, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(h, e, j), new Vec3(h, e, g), l, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(d, i, j), new Vec3(h, i, j), l, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(h, e, j), new Vec3(h, i, j), l, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(h, i, g), new Vec3(h, i, j), l, this.style.strokeWidth());
        }
    }
}

