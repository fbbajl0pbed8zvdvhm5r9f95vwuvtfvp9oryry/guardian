package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
enum class_801$class_803 {
    field_4281(Direction.UP, 0, -1),
    field_4277(Direction.DOWN, 0, 1),
    field_4278(Direction.EAST, -1, 0),
    field_4283(Direction.WEST, 1, 0);

    private final Direction field_4276;
    private final int field_4280;
    private final int field_4279;

    class_801$class_803(Direction direction, int i, int j) {
        this.field_4276 = direction;
        this.field_4280 = i;
        this.field_4279 = j;
    }

    public Direction method_3488() {
        return this.field_4276;
    }

    public int method_3490() {
        return this.field_4280;
    }

    public int method_3489() {
        return this.field_4279;
    }

    private boolean method_3491() {
        return this == field_4277 || this == field_4281;
    }
}

