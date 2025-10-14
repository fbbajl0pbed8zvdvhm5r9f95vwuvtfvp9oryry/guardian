package net.minecraft.world.debug.gizmo;

import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public record ArrowGizmo(Vec3d start, Vec3d end, int color, float width) implements Gizmo {
    public static final float field_63652 = 2.5F;

    @Override
    public void draw(GizmoDrawer consumer, float f) {
        int i = ColorHelper.scaleAlpha(this.color, f);
        consumer.addLine(this.start, this.end, i, this.width);
        Quaternionf quaternionf = new Quaternionf().rotationTo(new Vector3f(1.0F, 0.0F, 0.0F), this.end.subtract(this.start).toVector3f().normalize());
        float g = (float)MathHelper.clamp(this.end.distanceTo(this.start) * 0.1F, 0.1F, 1.0);
        Vector3f[] vector3fs = new Vector3f[]{
            quaternionf.transform(-g, g, 0.0F, new Vector3f()),
            quaternionf.transform(-g, 0.0F, g, new Vector3f()),
            quaternionf.transform(-g, -g, 0.0F, new Vector3f()),
            quaternionf.transform(-g, 0.0F, -g, new Vector3f())
        };

        for (Vector3f vector3f : vector3fs) {
            consumer.addLine(this.end.add(vector3f.x, vector3f.y, vector3f.z), this.end, i, this.width);
        }
    }
}

