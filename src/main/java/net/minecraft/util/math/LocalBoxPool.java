package net.minecraft.util.math;

final class LocalBoxPool extends ThreadLocal {
    protected BoxPool initialValue() {
        return new BoxPool(300, 2000);
    }
}

