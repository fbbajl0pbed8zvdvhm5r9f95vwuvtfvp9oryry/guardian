package net.minecraft.block;

import net.minecraft.util.math.Direction;

public enum BlockMirror {
    NONE("no_mirror"),
    LEFT_RIGHT("mirror_left_right"),
    FRONT_BACK("mirror_front_back");

    private final String key;
    private static final String[] KEYS = new String[values().length];

    BlockMirror(String string) {
        this.key = string;
    }

    public int apply(int i, int j) {
        int k = j / 2;
        int l = i > k ? i - j : i;
        switch (this) {
            case LEFT_RIGHT:
                return (j - l) % j;
            case FRONT_BACK:
                return (k - l + j) % j;
            default:
                return i;
        }
    }

    public BlockRotation rotation(Direction direction) {
        Direction.Axis axis = direction.getAxis();
        return (this != LEFT_RIGHT || axis != Direction.Axis.Z) && (this != FRONT_BACK || axis != Direction.Axis.X)
            ? BlockRotation.NONE
            : BlockRotation.CLOCKWISE_180;
    }

    public Direction apply(Direction direction) {
        switch (this) {
            case LEFT_RIGHT:
                if (direction == Direction.WEST) {
                    return Direction.EAST;
                } else {
                    if (direction == Direction.EAST) {
                        return Direction.WEST;
                    }

                    return direction;
                }
            case FRONT_BACK:
                if (direction == Direction.NORTH) {
                    return Direction.SOUTH;
                } else {
                    if (direction == Direction.SOUTH) {
                        return Direction.NORTH;
                    }

                    return direction;
                }
            default:
                return direction;
        }
    }

    static {
        int i = 0;

        for (BlockMirror blockMirror : values()) {
            KEYS[i++] = blockMirror.key;
        }
    }
}

