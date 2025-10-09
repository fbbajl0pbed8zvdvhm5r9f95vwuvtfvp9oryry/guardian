package net.minecraft.gizmos;

import net.minecraft.world.phys.Vec3;

public record PointGizmo(Vec3 pos, int color, float size) implements Gizmo {
    @Override
    public void emit(GizmoPrimitives gizmoPrimitives) {
        gizmoPrimitives.addPoint(this.pos, this.color, this.size);
    }
}

