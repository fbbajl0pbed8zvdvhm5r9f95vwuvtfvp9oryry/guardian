package net.minecraft.world.debug.gizmo;

import net.minecraft.util.math.Vec3d;

public record PointGizmo(Vec3d pos, int color, float size) implements Gizmo {
    @Override
    public void draw(GizmoDrawer consumer) {
        consumer.addPoint(this.pos, this.color, this.size);
    }
}

