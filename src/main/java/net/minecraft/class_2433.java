package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public enum class_2433 {
    DOWN(
        new Direction[]{Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH},
        0.5F,
        false,
        new class_2436[0],
        new class_2436[0],
        new class_2436[0],
        new class_2436[0]
    ),
    UP(
        new Direction[]{Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH},
        1.0F,
        false,
        new class_2436[0],
        new class_2436[0],
        new class_2436[0],
        new class_2436[0]
    ),
    NORTH(
        new Direction[]{Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST},
        0.8F,
        true,
        new class_2436[]{
            class_2436.UP, class_2436.FLIP_WEST, class_2436.UP, class_2436.WEST, class_2436.FLIP_UP, class_2436.WEST, class_2436.FLIP_UP, class_2436.FLIP_WEST
        },
        new class_2436[]{
            class_2436.UP, class_2436.FLIP_EAST, class_2436.UP, class_2436.EAST, class_2436.FLIP_UP, class_2436.EAST, class_2436.FLIP_UP, class_2436.FLIP_EAST
        },
        new class_2436[]{
            class_2436.DOWN,
            class_2436.FLIP_EAST,
            class_2436.DOWN,
            class_2436.EAST,
            class_2436.FLIP_DOWN,
            class_2436.EAST,
            class_2436.FLIP_DOWN,
            class_2436.FLIP_EAST
        },
        new class_2436[]{
            class_2436.DOWN,
            class_2436.FLIP_WEST,
            class_2436.DOWN,
            class_2436.WEST,
            class_2436.FLIP_DOWN,
            class_2436.WEST,
            class_2436.FLIP_DOWN,
            class_2436.FLIP_WEST
        }
    ),
    SOUTH(
        new Direction[]{Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP},
        0.8F,
        true,
        new class_2436[]{
            class_2436.UP, class_2436.FLIP_WEST, class_2436.FLIP_UP, class_2436.FLIP_WEST, class_2436.FLIP_UP, class_2436.WEST, class_2436.UP, class_2436.WEST
        },
        new class_2436[]{
            class_2436.DOWN,
            class_2436.FLIP_WEST,
            class_2436.FLIP_DOWN,
            class_2436.FLIP_WEST,
            class_2436.FLIP_DOWN,
            class_2436.WEST,
            class_2436.DOWN,
            class_2436.WEST
        },
        new class_2436[]{
            class_2436.DOWN,
            class_2436.FLIP_EAST,
            class_2436.FLIP_DOWN,
            class_2436.FLIP_EAST,
            class_2436.FLIP_DOWN,
            class_2436.EAST,
            class_2436.DOWN,
            class_2436.EAST
        },
        new class_2436[]{
            class_2436.UP, class_2436.FLIP_EAST, class_2436.FLIP_UP, class_2436.FLIP_EAST, class_2436.FLIP_UP, class_2436.EAST, class_2436.UP, class_2436.EAST
        }
    ),
    WEST(
        new Direction[]{Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH},
        0.6F,
        true,
        new class_2436[]{
            class_2436.UP,
            class_2436.SOUTH,
            class_2436.UP,
            class_2436.FLIP_SOUTH,
            class_2436.FLIP_UP,
            class_2436.FLIP_SOUTH,
            class_2436.FLIP_UP,
            class_2436.SOUTH
        },
        new class_2436[]{
            class_2436.UP,
            class_2436.NORTH,
            class_2436.UP,
            class_2436.FLIP_NORTH,
            class_2436.FLIP_UP,
            class_2436.FLIP_NORTH,
            class_2436.FLIP_UP,
            class_2436.NORTH
        },
        new class_2436[]{
            class_2436.DOWN,
            class_2436.NORTH,
            class_2436.DOWN,
            class_2436.FLIP_NORTH,
            class_2436.FLIP_DOWN,
            class_2436.FLIP_NORTH,
            class_2436.FLIP_DOWN,
            class_2436.NORTH
        },
        new class_2436[]{
            class_2436.DOWN,
            class_2436.SOUTH,
            class_2436.DOWN,
            class_2436.FLIP_SOUTH,
            class_2436.FLIP_DOWN,
            class_2436.FLIP_SOUTH,
            class_2436.FLIP_DOWN,
            class_2436.SOUTH
        }
    ),
    EAST(
        new Direction[]{Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH},
        0.6F,
        true,
        new class_2436[]{
            class_2436.FLIP_DOWN,
            class_2436.SOUTH,
            class_2436.FLIP_DOWN,
            class_2436.FLIP_SOUTH,
            class_2436.DOWN,
            class_2436.FLIP_SOUTH,
            class_2436.DOWN,
            class_2436.SOUTH
        },
        new class_2436[]{
            class_2436.FLIP_DOWN,
            class_2436.NORTH,
            class_2436.FLIP_DOWN,
            class_2436.FLIP_NORTH,
            class_2436.DOWN,
            class_2436.FLIP_NORTH,
            class_2436.DOWN,
            class_2436.NORTH
        },
        new class_2436[]{
            class_2436.FLIP_UP,
            class_2436.NORTH,
            class_2436.FLIP_UP,
            class_2436.FLIP_NORTH,
            class_2436.UP,
            class_2436.FLIP_NORTH,
            class_2436.UP,
            class_2436.NORTH
        },
        new class_2436[]{
            class_2436.FLIP_UP,
            class_2436.SOUTH,
            class_2436.FLIP_UP,
            class_2436.FLIP_SOUTH,
            class_2436.UP,
            class_2436.FLIP_SOUTH,
            class_2436.UP,
            class_2436.SOUTH
        }
    );

    protected final Direction[] field_10869;
    protected final float field_10870;
    protected final boolean field_10871;
    protected final class_2436[] field_10872;
    protected final class_2436[] field_10873;
    protected final class_2436[] field_10874;
    protected final class_2436[] field_10875;
    private static final class_2433[] field_10876 = new class_2433[6];

    class_2433(Direction[] var3, float var4, boolean var5, class_2436[] var6, class_2436[] var7, class_2436[] var8, class_2436[] var9) {
        this.field_10869 = var3;
        this.field_10870 = var4;
        this.field_10871 = var5;
        this.field_10872 = var6;
        this.field_10873 = var7;
        this.field_10874 = var8;
        this.field_10875 = var9;
    }

    public static class_2433 method_9968(Direction var0) {
        return field_10876[var0.getId()];
    }

    static {
        field_10876[Direction.DOWN.getId()] = DOWN;
        field_10876[Direction.UP.getId()] = UP;
        field_10876[Direction.NORTH.getId()] = NORTH;
        field_10876[Direction.SOUTH.getId()] = SOUTH;
        field_10876[Direction.WEST.getId()] = WEST;
        field_10876[Direction.EAST.getId()] = EAST;
    }
}

