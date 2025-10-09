package net.minecraft.gizmos;

import net.minecraft.util.ARGB;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public record CuboidGizmo(AABB aabb, GizmoStyle style, boolean coloredCornerStroke) implements Gizmo {
    @Override
    public void emit(GizmoPrimitives gizmoPrimitives) {
        double d = this.aabb.minX;
        double e = this.aabb.minY;
        double f = this.aabb.minZ;
        double g = this.aabb.maxX;
        double h = this.aabb.maxY;
        double i = this.aabb.maxZ;
        if (this.style.hasFill()) {
            int j = this.style.fill();
            gizmoPrimitives.addQuad(new Vec3(g, e, f), new Vec3(g, h, f), new Vec3(g, h, i), new Vec3(g, e, i), j);
            gizmoPrimitives.addQuad(new Vec3(d, e, f), new Vec3(d, e, i), new Vec3(d, h, i), new Vec3(d, h, f), j);
            gizmoPrimitives.addQuad(new Vec3(d, e, f), new Vec3(d, h, f), new Vec3(g, h, f), new Vec3(g, e, f), j);
            gizmoPrimitives.addQuad(new Vec3(d, e, i), new Vec3(g, e, i), new Vec3(g, h, i), new Vec3(d, h, i), j);
            gizmoPrimitives.addQuad(new Vec3(d, h, f), new Vec3(d, h, i), new Vec3(g, h, i), new Vec3(g, h, f), j);
            gizmoPrimitives.addQuad(new Vec3(d, e, f), new Vec3(g, e, f), new Vec3(g, e, i), new Vec3(d, e, i), j);
        }

        if (this.style.hasStroke()) {
            int k = this.style.stroke();
            gizmoPrimitives.addLine(new Vec3(d, e, f), new Vec3(g, e, f), this.coloredCornerStroke ? ARGB.multiply(k, -34953) : k, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(d, e, f), new Vec3(d, h, f), this.coloredCornerStroke ? ARGB.multiply(k, -8913033) : k, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(d, e, f), new Vec3(d, e, i), this.coloredCornerStroke ? ARGB.multiply(k, -8947713) : k, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(g, e, f), new Vec3(g, h, f), k, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(g, h, f), new Vec3(d, h, f), k, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(d, h, f), new Vec3(d, h, i), k, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(d, h, i), new Vec3(d, e, i), k, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(d, e, i), new Vec3(g, e, i), k, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(g, e, i), new Vec3(g, e, f), k, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(d, h, i), new Vec3(g, h, i), k, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(g, e, i), new Vec3(g, h, i), k, this.style.strokeWidth());
            gizmoPrimitives.addLine(new Vec3(g, h, f), new Vec3(g, h, i), k, this.style.strokeWidth());
        }
    }
}

