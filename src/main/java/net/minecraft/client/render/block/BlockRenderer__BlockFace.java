package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public enum BlockRenderer__BlockFace {
    DOWN(
        new BlockRenderer__BlockFace__Vertex(Direction.WEST, Direction.DOWN, Direction.SOUTH, 2, null),
        new BlockRenderer__BlockFace__Vertex(Direction.WEST, Direction.DOWN, Direction.NORTH, 0, null),
        new BlockRenderer__BlockFace__Vertex(Direction.EAST, Direction.DOWN, Direction.NORTH, 1, null),
        new BlockRenderer__BlockFace__Vertex(Direction.EAST, Direction.DOWN, Direction.SOUTH, 3, null)
    ),
    UP(
        new BlockRenderer__BlockFace__Vertex(Direction.EAST, Direction.UP, Direction.SOUTH, 3, null),
        new BlockRenderer__BlockFace__Vertex(Direction.EAST, Direction.UP, Direction.NORTH, 1, null),
        new BlockRenderer__BlockFace__Vertex(Direction.WEST, Direction.UP, Direction.NORTH, 0, null),
        new BlockRenderer__BlockFace__Vertex(Direction.WEST, Direction.UP, Direction.SOUTH, 2, null)
    ),
    NORTH(
        new BlockRenderer__BlockFace__Vertex(Direction.WEST, Direction.UP, Direction.NORTH, 1, null),
        new BlockRenderer__BlockFace__Vertex(Direction.EAST, Direction.UP, Direction.NORTH, 0, null),
        new BlockRenderer__BlockFace__Vertex(Direction.EAST, Direction.DOWN, Direction.NORTH, 2, null),
        new BlockRenderer__BlockFace__Vertex(Direction.WEST, Direction.DOWN, Direction.NORTH, 3, null)
    ),
    SOUTH(
        new BlockRenderer__BlockFace__Vertex(Direction.WEST, Direction.UP, Direction.SOUTH, 0, null),
        new BlockRenderer__BlockFace__Vertex(Direction.WEST, Direction.DOWN, Direction.SOUTH, 2, null),
        new BlockRenderer__BlockFace__Vertex(Direction.EAST, Direction.DOWN, Direction.SOUTH, 3, null),
        new BlockRenderer__BlockFace__Vertex(Direction.EAST, Direction.UP, Direction.SOUTH, 1, null)
    ),
    WEST(
        new BlockRenderer__BlockFace__Vertex(Direction.WEST, Direction.UP, Direction.SOUTH, 1, null),
        new BlockRenderer__BlockFace__Vertex(Direction.WEST, Direction.UP, Direction.NORTH, 0, null),
        new BlockRenderer__BlockFace__Vertex(Direction.WEST, Direction.DOWN, Direction.NORTH, 2, null),
        new BlockRenderer__BlockFace__Vertex(Direction.WEST, Direction.DOWN, Direction.SOUTH, 3, null)
    ),
    EAST(
        new BlockRenderer__BlockFace__Vertex(Direction.EAST, Direction.DOWN, Direction.SOUTH, 2, null),
        new BlockRenderer__BlockFace__Vertex(Direction.EAST, Direction.DOWN, Direction.NORTH, 3, null),
        new BlockRenderer__BlockFace__Vertex(Direction.EAST, Direction.UP, Direction.NORTH, 1, null),
        new BlockRenderer__BlockFace__Vertex(Direction.EAST, Direction.UP, Direction.SOUTH, 0, null)
    );

    private static final BlockRenderer__BlockFace[] ALL = new BlockRenderer__BlockFace[6];
    protected final BlockRenderer__BlockFace__Vertex vertex1;
    protected final BlockRenderer__BlockFace__Vertex vertex2;
    protected final BlockRenderer__BlockFace__Vertex vertex3;
    protected final BlockRenderer__BlockFace__Vertex vertex4;

    public static BlockRenderer__BlockFace byDirection(Direction var0) {
        return ALL[var0.getId()];
    }

    BlockRenderer__BlockFace(
        BlockRenderer__BlockFace__Vertex var3,
        BlockRenderer__BlockFace__Vertex var4,
        BlockRenderer__BlockFace__Vertex var5,
        BlockRenderer__BlockFace__Vertex var6
    ) {
        this.vertex1 = var3;
        this.vertex2 = var4;
        this.vertex3 = var5;
        this.vertex4 = var6;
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

