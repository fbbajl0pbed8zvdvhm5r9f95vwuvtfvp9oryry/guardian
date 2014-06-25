package net.minecraft.util.math;

import com.google.common.base.Predicate;
import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.StringSerializable;

public enum Direction__Axis implements Predicate, StringSerializable {
    X("x", Direction__Plane.HORIZONTAL),
    Y("y", Direction__Plane.VERTICAL),
    Z("z", Direction__Plane.HORIZONTAL);

    private static final Map BY_NAME = Maps.newHashMap();
    private final String name;
    private final Direction__Plane plane;

    Direction__Axis(String var3, Direction__Plane var4) {
        this.name = var3;
        this.plane = var4;
    }

    @Environment(EnvType.CLIENT)
    public static Direction__Axis byName(String var0) {
        return var0 == null ? null : (Direction__Axis)BY_NAME.get(var0.toLowerCase());
    }

    public String getName() {
        return this.name;
    }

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

    public boolean apply(Direction var1) {
        return var1 != null && var1.getAxis() == this;
    }

    public Direction__Plane getPlane() {
        return this.plane;
    }

    @Override
    public String serializeToString() {
        return this.name;
    }

    static {
        for (Direction__Axis var3 : values()) {
            BY_NAME.put(var3.getName().toLowerCase(), var3);
        }
    }
}

