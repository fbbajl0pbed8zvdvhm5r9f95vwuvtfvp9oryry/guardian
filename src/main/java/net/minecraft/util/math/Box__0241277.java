package net.minecraft.util.math;

final class Box__0241277 extends ThreadLocal<BoxPool> {
    protected BoxPool initialValue() {
        return new BoxPool(300, 2000);
    }
}

