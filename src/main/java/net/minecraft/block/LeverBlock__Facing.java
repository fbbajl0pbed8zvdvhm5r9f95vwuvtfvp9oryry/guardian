package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

public enum LeverBlock__Facing {
    UP_X(0, "up_x", Direction.UP),
    EAST(1, "east", Direction.EAST),
    WEST(2, "west", Direction.WEST),
    SOUTH(3, "south", Direction.SOUTH),
    NORTH(4, "north", Direction.NORTH),
    DOWN_Z(5, "down_z", Direction.DOWN),
    DOWN_X(6, "down_x", Direction.DOWN),
    UP_Z(7, "up_z", Direction.UP);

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

    @Override
    public String toString() {
        return this.key;
    }

    @Environment(EnvType.CLIENT)
    public static LeverBlock__Facing byId(int var0) {
        if (var0 < 0 || var0 >= BY_ID.length) {
            var0 = 0;
        }

        return BY_ID[var0];
    }

    static {
        for (LeverBlock__Facing var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

