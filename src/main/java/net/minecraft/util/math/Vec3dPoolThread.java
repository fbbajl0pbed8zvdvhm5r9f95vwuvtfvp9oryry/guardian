package net.minecraft.util.math;

final class Vec3dPoolThread extends ThreadLocal {
    protected Vec3dPool initialValue() {
        return new Vec3dPool(300, 2000);
    }
}

