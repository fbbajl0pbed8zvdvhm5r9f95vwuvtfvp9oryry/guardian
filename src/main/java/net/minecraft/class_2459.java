package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
enum class_2459 {
    UP(Direction.UP, 0, -1),
    DOWN(Direction.DOWN, 0, 1),
    LEFT(Direction.EAST, -1, 0),
    RIGHT(Direction.WEST, 1, 0);

    private final Direction field_10964;
    private final int field_10965;
    private final int field_10966;

    class_2459(Direction var3, int var4, int var5) {
        this.field_10964 = var3;
        this.field_10965 = var4;
        this.field_10966 = var5;
    }

    public Direction method_10075() {
        return this.field_10964;
    }

    public int method_10077() {
        return this.field_10965;
    }

    public int method_10078() {
        return this.field_10966;
    }

    private boolean method_10079() {
        return this == DOWN || this == UP;
    }
}

