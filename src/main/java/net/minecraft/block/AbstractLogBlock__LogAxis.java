package net.minecraft.block;

import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.Direction__Axis;

public enum AbstractLogBlock__LogAxis implements StringSerializable {
    X("x"),
    Y("y"),
    Z("z"),
    NONE("none");

    private final String key;

    AbstractLogBlock__LogAxis(String var3) {
        this.key = var3;
    }

    @Override
    public String toString() {
        return this.key;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public static AbstractLogBlock__LogAxis byAxis(Direction__Axis var0) {
        switch (var0) {
            case X:
                return X;
            case Y:
                return Y;
            case Z:
                return Z;
            default:
                return NONE;
        }
    }

    @Override
    public String serializeToString() {
        return this.key;
    }
}

