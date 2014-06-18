package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public enum BlockModelRenderer__SizeData {
    DOWN(Direction.DOWN, false),
    UP(Direction.UP, false),
    NORTH(Direction.NORTH, false),
    SOUTH(Direction.SOUTH, false),
    WEST(Direction.WEST, false),
    EAST(Direction.EAST, false),
    FLIP_DOWN(Direction.DOWN, true),
    FLIP_UP(Direction.UP, true),
    FLIP_NORTH(Direction.NORTH, true),
    FLIP_SOUTH(Direction.SOUTH, true),
    FLIP_WEST(Direction.WEST, true),
    FLIP_EAST(Direction.EAST, true);

    protected final int shape;

    BlockModelRenderer__SizeData(Direction var3, boolean var4) {
        this.shape = var3.getId() + (var4 ? Direction.values().length : 0);
    }
}

