package net.minecraft;

import java.util.Optional;
import net.minecraft.entity.ai.control.LookControl;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.ShulkerEntity;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3f;
import net.minecraft.util.math.Vec3i;

class class_1606$class_6376 extends LookControl {
    public class_1606$class_6376(ShulkerEntity var1, MobEntity mobEntity) {
        super(mobEntity);
        this.field_33766 = var1;
    }

    @Override
    protected void method_36980() {
    }

    @Override
    protected Optional<Float> getTargetYaw() {
        Direction direction = this.field_33766.getAttachedFace().getOpposite();
        Vec3f vec3f = ShulkerEntity.field_33765.copy();
        vec3f.rotate(direction.getRotationQuaternion());
        Vec3i vec3i = direction.getVector();
        Vec3f vec3f2 = new Vec3f(vec3i.getX(), vec3i.getY(), vec3i.getZ());
        vec3f2.cross(vec3f);
        double d = this.lookX - this.entity.getX();
        double e = this.lookY - this.entity.getEyeY();
        double f = this.lookZ - this.entity.getZ();
        Vec3f vec3f3 = new Vec3f((float)d, (float)e, (float)f);
        float g = vec3f2.dot(vec3f3);
        float h = vec3f.dot(vec3f3);
        return !(Math.abs(g) > 1.0E-5F) && !(Math.abs(h) > 1.0E-5F)
            ? Optional.empty()
            : Optional.of((float)(MathHelper.atan2(-g, h) * 180.0F / (float)Math.PI));
    }

    @Override
    protected Optional<Float> getTargetPitch() {
        return Optional.of(0.0F);
    }
}

