package net.minecraft.util.math;

final class Vec3d__1984964 extends ThreadLocal {
    protected Vec3dPool initialValue() {
        return new Vec3dPool(300, 2000);
    }
}

