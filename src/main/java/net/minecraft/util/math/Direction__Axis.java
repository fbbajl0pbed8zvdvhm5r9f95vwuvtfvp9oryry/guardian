package net.minecraft.util.math;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum Direction__Axis {
    X("X", Direction__Plane.HORIZONTAL),
    Y("Y", Direction__Plane.VERTICAL),
    Z("Z", Direction__Plane.HORIZONTAL);

    private final String name;
    private final Direction__Plane plane;

    Direction__Axis(String var3, Direction__Plane var4) {
        this.name = var3;
        this.plane = var4;
    }

    @Environment(EnvType.CLIENT)
    public boolean isVertical() {
        return this.plane == Direction__Plane.VERTICAL;
    }

    public boolean isHorizontal() {
        return this.plane == Direction__Plane.HORIZONTAL;
    }

    @Override
    public String toString() {
        return this.name;
    }
}

