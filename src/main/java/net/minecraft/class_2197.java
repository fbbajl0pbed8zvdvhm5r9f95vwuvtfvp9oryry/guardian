package net.minecraft;

import net.minecraft.util.StringIdentifiable;

public enum class_2197 implements StringIdentifiable {
    X("x"),
    Y("y"),
    Z("z"),
    NONE("none");

    private final String field_9530;

    class_2197(String var3) {
        this.field_9530 = var3;
    }

    @Override
    public String toString() {
        return this.field_9530;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public static class_2197 method_8824(class_2558 var0) {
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
    public String asString() {
        return this.field_9530;
    }
}

