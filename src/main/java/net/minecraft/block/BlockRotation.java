package net.minecraft.block;

import net.minecraft.util.math.Direction;

public enum BlockRotation {
    NONE("rotate_0"),
    CLOCKWISE_90("rotate_90"),
    CLOCKWISE_180("rotate_180"),
    COUNTERCLOCKWISE_90("rotate_270");

    private final String key;
    private static final String[] KEYS = new String[values().length];

    BlockRotation(String string) {
        this.key = string;
    }

    public BlockRotation apply(BlockRotation blockRotation) {
        switch (blockRotation) {
            case CLOCKWISE_180:
                switch (this) {
                    case NONE:
                        return CLOCKWISE_180;
                    case CLOCKWISE_90:
                        return COUNTERCLOCKWISE_90;
                    case CLOCKWISE_180:
                        return NONE;
                    case COUNTERCLOCKWISE_90:
                        return CLOCKWISE_90;
                }
            case COUNTERCLOCKWISE_90:
                switch (this) {
                    case NONE:
                        return COUNTERCLOCKWISE_90;
                    case CLOCKWISE_90:
                        return NONE;
                    case CLOCKWISE_180:
                        return CLOCKWISE_90;
                    case COUNTERCLOCKWISE_90:
                        return CLOCKWISE_180;
                }
            case CLOCKWISE_90:
                switch (this) {
                    case NONE:
                        return CLOCKWISE_90;
                    case CLOCKWISE_90:
                        return CLOCKWISE_180;
                    case CLOCKWISE_180:
                        return COUNTERCLOCKWISE_90;
                    case COUNTERCLOCKWISE_90:
                        return NONE;
                }
            default:
                return this;
        }
    }

    public Direction apply(Direction direction) {
        if (direction.getAxis() == Direction.Axis.Y) {
            return direction;
        }

        switch (this) {
            case CLOCKWISE_90:
                return direction.clockwiseY();
            case CLOCKWISE_180:
                return direction.getOpposite();
            case COUNTERCLOCKWISE_90:
                return direction.counterClockwiseY();
            default:
                return direction;
        }
    }

    public int apply(int i, int j) {
        switch (this) {
            case CLOCKWISE_90:
                return (i + j / 4) % j;
            case CLOCKWISE_180:
                return (i + j / 2) % j;
            case COUNTERCLOCKWISE_90:
                return (i + j * 3 / 4) % j;
            default:
                return i;
        }
    }

    static {
        int i = 0;

        for (BlockRotation blockRotation : values()) {
            KEYS[i++] = blockRotation.key;
        }
    }
}

