package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public enum BlockFace {
    DOWN(
        new BlockFace__Vertex(SharedConstants.WEST, SharedConstants.DOWN, SharedConstants.SOUTH, null),
        new BlockFace__Vertex(SharedConstants.WEST, SharedConstants.DOWN, SharedConstants.NORTH, null),
        new BlockFace__Vertex(SharedConstants.EAST, SharedConstants.DOWN, SharedConstants.NORTH, null),
        new BlockFace__Vertex(SharedConstants.EAST, SharedConstants.DOWN, SharedConstants.SOUTH, null)
    ),
    UP(
        new BlockFace__Vertex(SharedConstants.WEST, SharedConstants.UP, SharedConstants.NORTH, null),
        new BlockFace__Vertex(SharedConstants.WEST, SharedConstants.UP, SharedConstants.SOUTH, null),
        new BlockFace__Vertex(SharedConstants.EAST, SharedConstants.UP, SharedConstants.SOUTH, null),
        new BlockFace__Vertex(SharedConstants.EAST, SharedConstants.UP, SharedConstants.NORTH, null)
    ),
    NORTH(
        new BlockFace__Vertex(SharedConstants.EAST, SharedConstants.UP, SharedConstants.NORTH, null),
        new BlockFace__Vertex(SharedConstants.EAST, SharedConstants.DOWN, SharedConstants.NORTH, null),
        new BlockFace__Vertex(SharedConstants.WEST, SharedConstants.DOWN, SharedConstants.NORTH, null),
        new BlockFace__Vertex(SharedConstants.WEST, SharedConstants.UP, SharedConstants.NORTH, null)
    ),
    SOUTH(
        new BlockFace__Vertex(SharedConstants.WEST, SharedConstants.UP, SharedConstants.SOUTH, null),
        new BlockFace__Vertex(SharedConstants.WEST, SharedConstants.DOWN, SharedConstants.SOUTH, null),
        new BlockFace__Vertex(SharedConstants.EAST, SharedConstants.DOWN, SharedConstants.SOUTH, null),
        new BlockFace__Vertex(SharedConstants.EAST, SharedConstants.UP, SharedConstants.SOUTH, null)
    ),
    WEST(
        new BlockFace__Vertex(SharedConstants.WEST, SharedConstants.UP, SharedConstants.NORTH, null),
        new BlockFace__Vertex(SharedConstants.WEST, SharedConstants.DOWN, SharedConstants.NORTH, null),
        new BlockFace__Vertex(SharedConstants.WEST, SharedConstants.DOWN, SharedConstants.SOUTH, null),
        new BlockFace__Vertex(SharedConstants.WEST, SharedConstants.UP, SharedConstants.SOUTH, null)
    ),
    EAST(
        new BlockFace__Vertex(SharedConstants.EAST, SharedConstants.UP, SharedConstants.SOUTH, null),
        new BlockFace__Vertex(SharedConstants.EAST, SharedConstants.DOWN, SharedConstants.SOUTH, null),
        new BlockFace__Vertex(SharedConstants.EAST, SharedConstants.DOWN, SharedConstants.NORTH, null),
        new BlockFace__Vertex(SharedConstants.EAST, SharedConstants.UP, SharedConstants.NORTH, null)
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
        ALL[SharedConstants.DOWN] = DOWN;
        ALL[SharedConstants.UP] = UP;
        ALL[SharedConstants.NORTH] = NORTH;
        ALL[SharedConstants.SOUTH] = SOUTH;
        ALL[SharedConstants.WEST] = WEST;
        ALL[SharedConstants.EAST] = EAST;
    }
}

