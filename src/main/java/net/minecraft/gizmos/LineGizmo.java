package net.minecraft.gizmos;

import net.minecraft.world.phys.Vec3;

public record LineGizmo(Vec3 start, Vec3 end, int color, float width) implements Gizmo {
    public static final float DEFAULT_WIDTH = 3.0F;

    @Override
    public void emit(GizmoPrimitives gizmoPrimitives) {
        gizmoPrimitives.addLine(this.start, this.end, this.color, this.width);
    }
}

