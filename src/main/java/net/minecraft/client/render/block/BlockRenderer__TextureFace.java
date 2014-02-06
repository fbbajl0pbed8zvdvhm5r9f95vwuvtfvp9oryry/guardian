package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public enum BlockRenderer__TextureFace {
    DOWN(
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.WEST, BlockRenderer__SizeData.EAST, BlockRenderer__SizeData.NORTH, BlockRenderer__SizeData.SOUTH, null
        ),
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.FLIP_SOUTH, BlockRenderer__SizeData.FLIP_NORTH, BlockRenderer__SizeData.WEST, BlockRenderer__SizeData.EAST, null
        ),
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.NORTH, BlockRenderer__SizeData.SOUTH, BlockRenderer__SizeData.FLIP_EAST, BlockRenderer__SizeData.FLIP_WEST, null
        ),
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.FLIP_WEST, BlockRenderer__SizeData.FLIP_EAST, BlockRenderer__SizeData.FLIP_NORTH, BlockRenderer__SizeData.FLIP_SOUTH, null
        ),
        BlockRenderer__Rotation.FLIP_CW,
        BlockRenderer__Rotation.FLIP_CCW
    ),
    UP(
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.WEST, BlockRenderer__SizeData.EAST, BlockRenderer__SizeData.NORTH, BlockRenderer__SizeData.SOUTH, null
        ),
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.NORTH, BlockRenderer__SizeData.SOUTH, BlockRenderer__SizeData.FLIP_EAST, BlockRenderer__SizeData.FLIP_WEST, null
        ),
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.FLIP_SOUTH, BlockRenderer__SizeData.FLIP_NORTH, BlockRenderer__SizeData.WEST, BlockRenderer__SizeData.EAST, null
        ),
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.FLIP_WEST, BlockRenderer__SizeData.FLIP_EAST, BlockRenderer__SizeData.FLIP_NORTH, BlockRenderer__SizeData.FLIP_SOUTH, null
        ),
        BlockRenderer__Rotation.FLIP_CCW,
        BlockRenderer__Rotation.FLIP_CW
    ),
    NORTH(
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.WEST, BlockRenderer__SizeData.EAST, BlockRenderer__SizeData.FLIP_UP, BlockRenderer__SizeData.FLIP_DOWN, null
        ),
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.FLIP_UP, BlockRenderer__SizeData.FLIP_DOWN, BlockRenderer__SizeData.EAST, BlockRenderer__SizeData.WEST, null
        ),
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.DOWN, BlockRenderer__SizeData.UP, BlockRenderer__SizeData.FLIP_WEST, BlockRenderer__SizeData.FLIP_EAST, null
        ),
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.FLIP_WEST, BlockRenderer__SizeData.FLIP_EAST, BlockRenderer__SizeData.UP, BlockRenderer__SizeData.DOWN, null
        ),
        BlockRenderer__Rotation.FLIP_CW,
        BlockRenderer__Rotation.FLIP_CCW
    ),
    SOUTH(
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.WEST, BlockRenderer__SizeData.EAST, BlockRenderer__SizeData.FLIP_UP, BlockRenderer__SizeData.FLIP_DOWN, null
        ),
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.DOWN, BlockRenderer__SizeData.UP, BlockRenderer__SizeData.FLIP_EAST, BlockRenderer__SizeData.FLIP_WEST, null
        ),
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.FLIP_UP, BlockRenderer__SizeData.FLIP_DOWN, BlockRenderer__SizeData.WEST, BlockRenderer__SizeData.EAST, null
        ),
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.FLIP_WEST, BlockRenderer__SizeData.FLIP_EAST, BlockRenderer__SizeData.UP, BlockRenderer__SizeData.DOWN, null
        ),
        BlockRenderer__Rotation.FLIP_CCW,
        BlockRenderer__Rotation.FLIP_CW
    ),
    WEST(
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.NORTH, BlockRenderer__SizeData.SOUTH, BlockRenderer__SizeData.FLIP_UP, BlockRenderer__SizeData.FLIP_DOWN, null
        ),
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.DOWN, BlockRenderer__SizeData.UP, BlockRenderer__SizeData.FLIP_SOUTH, BlockRenderer__SizeData.FLIP_NORTH, null
        ),
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.FLIP_UP, BlockRenderer__SizeData.FLIP_DOWN, BlockRenderer__SizeData.NORTH, BlockRenderer__SizeData.SOUTH, null
        ),
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.FLIP_NORTH, BlockRenderer__SizeData.FLIP_SOUTH, BlockRenderer__SizeData.UP, BlockRenderer__SizeData.DOWN, null
        ),
        BlockRenderer__Rotation.FLIP_CCW,
        BlockRenderer__Rotation.FLIP_CW
    ),
    EAST(
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.NORTH, BlockRenderer__SizeData.SOUTH, BlockRenderer__SizeData.FLIP_UP, BlockRenderer__SizeData.FLIP_DOWN, null
        ),
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.FLIP_UP, BlockRenderer__SizeData.FLIP_DOWN, BlockRenderer__SizeData.SOUTH, BlockRenderer__SizeData.NORTH, null
        ),
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.DOWN, BlockRenderer__SizeData.UP, BlockRenderer__SizeData.FLIP_NORTH, BlockRenderer__SizeData.FLIP_SOUTH, null
        ),
        new BlockRenderer__TextureFace__Vertex(
            BlockRenderer__SizeData.FLIP_NORTH, BlockRenderer__SizeData.FLIP_SOUTH, BlockRenderer__SizeData.UP, BlockRenderer__SizeData.DOWN, null
        ),
        BlockRenderer__Rotation.FLIP_CW,
        BlockRenderer__Rotation.FLIP_CCW
    );

    private static final BlockRenderer__TextureFace[] ALL = new BlockRenderer__TextureFace[6];
    protected final BlockRenderer__TextureFace__Vertex vertex1;
    private final BlockRenderer__TextureFace__Vertex vertex2;
    private final BlockRenderer__TextureFace__Vertex vertex3;
    private final BlockRenderer__TextureFace__Vertex vertex4;
    private final BlockRenderer__Rotation clockwise;
    private final BlockRenderer__Rotation counterClockwise;

    BlockRenderer__TextureFace(
        BlockRenderer__TextureFace__Vertex var3,
        BlockRenderer__TextureFace__Vertex var4,
        BlockRenderer__TextureFace__Vertex var5,
        BlockRenderer__TextureFace__Vertex var6,
        BlockRenderer__Rotation var7,
        BlockRenderer__Rotation var8
    ) {
        this.vertex1 = var3;
        this.vertex2 = var4;
        this.vertex3 = var5;
        this.vertex4 = var6;
        this.clockwise = var7;
        this.counterClockwise = var8;
    }

    public static BlockRenderer__TextureFace byDirection(Direction var0) {
        return ALL[var0.getId()];
    }

    static {
        ALL[Direction.DOWN.getId()] = DOWN;
        ALL[Direction.UP.getId()] = UP;
        ALL[Direction.NORTH.getId()] = NORTH;
        ALL[Direction.SOUTH.getId()] = SOUTH;
        ALL[Direction.WEST.getId()] = WEST;
        ALL[Direction.EAST.getId()] = EAST;
    }
}

