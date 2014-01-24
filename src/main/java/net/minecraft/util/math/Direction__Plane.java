package net.minecraft.util.math;

import java.util.Random;

public enum Direction__Plane {
    HORIZONTAL,
    VERTICAL;

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public Direction[] get() {
        switch (this) {
            case HORIZONTAL:
                return new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
            case VERTICAL:
                return new Direction[]{Direction.UP, Direction.DOWN};
            default:
                throw new Error("Someone's been tampering with the universe!");
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public Direction__Axis[] getAxes() {
        switch (this) {
            case HORIZONTAL:
                return new Direction__Axis[]{Direction__Axis.X, Direction__Axis.Z};
            case VERTICAL:
                return new Direction__Axis[]{Direction__Axis.Y};
            default:
                throw new Error("Someone's been tampering with the universe!");
        }
    }

    public Direction pick(Random var1) {
        Direction[] var2 = this.get();
        return var2[var1.nextInt(var2.length)];
    }
}

