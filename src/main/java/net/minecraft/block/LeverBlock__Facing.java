package net.minecraft.block;

import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.Direction;

public enum LeverBlock__Facing implements StringSerializable {
    DOWN_X(0, "down_x", Direction.DOWN),
    EAST(1, "east", Direction.EAST),
    WEST(2, "west", Direction.WEST),
    SOUTH(3, "south", Direction.SOUTH),
    NORTH(4, "north", Direction.NORTH),
    UP_Z(5, "up_z", Direction.UP),
    UP_X(6, "up_x", Direction.UP),
    DOWN_Z(7, "down_z", Direction.DOWN);

    private static final LeverBlock__Facing[] BY_ID = new LeverBlock__Facing[values().length];
    private final int id;
    private final String key;
    private final Direction attachmentDir;

    LeverBlock__Facing(int var3, String var4, Direction var5) {
        this.id = var3;
        this.key = var4;
        this.attachmentDir = var5;
    }

    public int getId() {
        return this.id;
    }

    public Direction getAttachmentDirection() {
        return this.attachmentDir;
    }

    @Override
    public String toString() {
        return this.key;
    }

    public static LeverBlock__Facing byId(int var0) {
        if (var0 < 0 || var0 >= BY_ID.length) {
            var0 = 0;
        }

        return BY_ID[var0];
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public static LeverBlock__Facing byAttachmentAndFacing(Direction var0, Direction var1) {
        switch (var0) {
            case DOWN:
                switch (var1.getAxis()) {
                    case X:
                        return DOWN_X;
                    case Z:
                        return DOWN_Z;
                    default:
                        throw new IllegalArgumentException("Invalid entityFacing " + var1 + " for facing " + var0);
                }
            case UP:
                switch (var1.getAxis()) {
                    case X:
                        return UP_X;
                    case Z:
                        return UP_Z;
                    default:
                        throw new IllegalArgumentException("Invalid entityFacing " + var1 + " for facing " + var0);
                }
            case NORTH:
                return NORTH;
            case SOUTH:
                return SOUTH;
            case WEST:
                return WEST;
            case EAST:
                return EAST;
            default:
                throw new IllegalArgumentException("Invalid facing: " + var0);
        }
    }

    @Override
    public String serializeToString() {
        return this.key;
    }

    static {
        for (LeverBlock__Facing var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

