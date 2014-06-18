package net.minecraft.client.render.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
enum ItemModelGenerator__Facing {
    UP(Direction.UP, 0, -1),
    DOWN(Direction.DOWN, 0, 1),
    LEFT(Direction.EAST, -1, 0),
    RIGHT(Direction.WEST, 1, 0);

    private final Direction dir;
    private final int offsetX;
    private final int offsetY;

    ItemModelGenerator__Facing(Direction var3, int var4, int var5) {
        this.dir = var3;
        this.offsetX = var4;
        this.offsetY = var5;
    }

    public Direction asDirection() {
        return this.dir;
    }

    public int getOffsetX() {
        return this.offsetX;
    }

    public int getOffsetY() {
        return this.offsetY;
    }

    private boolean isVertical() {
        return this == DOWN || this == UP;
    }
}

