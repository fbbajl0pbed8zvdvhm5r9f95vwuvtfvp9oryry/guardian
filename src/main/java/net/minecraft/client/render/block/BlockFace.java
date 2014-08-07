package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public enum BlockFace {
    DOWN(
        new BlockFace__Vertex(BlockFace__Constants.MIN_X, BlockFace__Constants.MIN_Y, BlockFace__Constants.MAX_Z, null),
        new BlockFace__Vertex(BlockFace__Constants.MIN_X, BlockFace__Constants.MIN_Y, BlockFace__Constants.MIN_Z, null),
        new BlockFace__Vertex(BlockFace__Constants.MAX_X, BlockFace__Constants.MIN_Y, BlockFace__Constants.MIN_Z, null),
        new BlockFace__Vertex(BlockFace__Constants.MAX_X, BlockFace__Constants.MIN_Y, BlockFace__Constants.MAX_Z, null)
    ),
    UP(
        new BlockFace__Vertex(BlockFace__Constants.MIN_X, BlockFace__Constants.MAX_Y, BlockFace__Constants.MIN_Z, null),
        new BlockFace__Vertex(BlockFace__Constants.MIN_X, BlockFace__Constants.MAX_Y, BlockFace__Constants.MAX_Z, null),
        new BlockFace__Vertex(BlockFace__Constants.MAX_X, BlockFace__Constants.MAX_Y, BlockFace__Constants.MAX_Z, null),
        new BlockFace__Vertex(BlockFace__Constants.MAX_X, BlockFace__Constants.MAX_Y, BlockFace__Constants.MIN_Z, null)
    ),
    NORTH(
        new BlockFace__Vertex(BlockFace__Constants.MAX_X, BlockFace__Constants.MAX_Y, BlockFace__Constants.MIN_Z, null),
        new BlockFace__Vertex(BlockFace__Constants.MAX_X, BlockFace__Constants.MIN_Y, BlockFace__Constants.MIN_Z, null),
        new BlockFace__Vertex(BlockFace__Constants.MIN_X, BlockFace__Constants.MIN_Y, BlockFace__Constants.MIN_Z, null),
        new BlockFace__Vertex(BlockFace__Constants.MIN_X, BlockFace__Constants.MAX_Y, BlockFace__Constants.MIN_Z, null)
    ),
    SOUTH(
        new BlockFace__Vertex(BlockFace__Constants.MIN_X, BlockFace__Constants.MAX_Y, BlockFace__Constants.MAX_Z, null),
        new BlockFace__Vertex(BlockFace__Constants.MIN_X, BlockFace__Constants.MIN_Y, BlockFace__Constants.MAX_Z, null),
        new BlockFace__Vertex(BlockFace__Constants.MAX_X, BlockFace__Constants.MIN_Y, BlockFace__Constants.MAX_Z, null),
        new BlockFace__Vertex(BlockFace__Constants.MAX_X, BlockFace__Constants.MAX_Y, BlockFace__Constants.MAX_Z, null)
    ),
    WEST(
        new BlockFace__Vertex(BlockFace__Constants.MIN_X, BlockFace__Constants.MAX_Y, BlockFace__Constants.MIN_Z, null),
        new BlockFace__Vertex(BlockFace__Constants.MIN_X, BlockFace__Constants.MIN_Y, BlockFace__Constants.MIN_Z, null),
        new BlockFace__Vertex(BlockFace__Constants.MIN_X, BlockFace__Constants.MIN_Y, BlockFace__Constants.MAX_Z, null),
        new BlockFace__Vertex(BlockFace__Constants.MIN_X, BlockFace__Constants.MAX_Y, BlockFace__Constants.MAX_Z, null)
    ),
    EAST(
        new BlockFace__Vertex(BlockFace__Constants.MAX_X, BlockFace__Constants.MAX_Y, BlockFace__Constants.MAX_Z, null),
        new BlockFace__Vertex(BlockFace__Constants.MAX_X, BlockFace__Constants.MIN_Y, BlockFace__Constants.MAX_Z, null),
        new BlockFace__Vertex(BlockFace__Constants.MAX_X, BlockFace__Constants.MIN_Y, BlockFace__Constants.MIN_Z, null),
        new BlockFace__Vertex(BlockFace__Constants.MAX_X, BlockFace__Constants.MAX_Y, BlockFace__Constants.MIN_Z, null)
    );

    private static final BlockFace[] ALL = new BlockFace[6];
    private final BlockFace__Vertex[] vertices;

    public static BlockFace byDirection(Direction var0) {
        return ALL[var0.getId()];
    }

    BlockFace(BlockFace__Vertex... var3) {
        this.vertices = var3;
    }

    public BlockFace__Vertex getVertex(int var1) {
        return this.vertices[var1];
    }

    static {
        ALL[BlockFace__Constants.MIN_Y] = DOWN;
        ALL[BlockFace__Constants.MAX_Y] = UP;
        ALL[BlockFace__Constants.MIN_Z] = NORTH;
        ALL[BlockFace__Constants.MAX_Z] = SOUTH;
        ALL[BlockFace__Constants.MIN_X] = WEST;
        ALL[BlockFace__Constants.MAX_X] = EAST;
    }
}

