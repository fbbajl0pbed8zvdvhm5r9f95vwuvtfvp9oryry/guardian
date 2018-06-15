package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Utils;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public enum BlockFace {
    DOWN(
        new BlockFace.Vertex(BlockFace.Constants.MIN_X, BlockFace.Constants.MIN_Y, BlockFace.Constants.MAX_Z),
        new BlockFace.Vertex(BlockFace.Constants.MIN_X, BlockFace.Constants.MIN_Y, BlockFace.Constants.MIN_Z),
        new BlockFace.Vertex(BlockFace.Constants.MAX_X, BlockFace.Constants.MIN_Y, BlockFace.Constants.MIN_Z),
        new BlockFace.Vertex(BlockFace.Constants.MAX_X, BlockFace.Constants.MIN_Y, BlockFace.Constants.MAX_Z)
    ),
    UP(
        new BlockFace.Vertex(BlockFace.Constants.MIN_X, BlockFace.Constants.MAX_Y, BlockFace.Constants.MIN_Z),
        new BlockFace.Vertex(BlockFace.Constants.MIN_X, BlockFace.Constants.MAX_Y, BlockFace.Constants.MAX_Z),
        new BlockFace.Vertex(BlockFace.Constants.MAX_X, BlockFace.Constants.MAX_Y, BlockFace.Constants.MAX_Z),
        new BlockFace.Vertex(BlockFace.Constants.MAX_X, BlockFace.Constants.MAX_Y, BlockFace.Constants.MIN_Z)
    ),
    NORTH(
        new BlockFace.Vertex(BlockFace.Constants.MAX_X, BlockFace.Constants.MAX_Y, BlockFace.Constants.MIN_Z),
        new BlockFace.Vertex(BlockFace.Constants.MAX_X, BlockFace.Constants.MIN_Y, BlockFace.Constants.MIN_Z),
        new BlockFace.Vertex(BlockFace.Constants.MIN_X, BlockFace.Constants.MIN_Y, BlockFace.Constants.MIN_Z),
        new BlockFace.Vertex(BlockFace.Constants.MIN_X, BlockFace.Constants.MAX_Y, BlockFace.Constants.MIN_Z)
    ),
    SOUTH(
        new BlockFace.Vertex(BlockFace.Constants.MIN_X, BlockFace.Constants.MAX_Y, BlockFace.Constants.MAX_Z),
        new BlockFace.Vertex(BlockFace.Constants.MIN_X, BlockFace.Constants.MIN_Y, BlockFace.Constants.MAX_Z),
        new BlockFace.Vertex(BlockFace.Constants.MAX_X, BlockFace.Constants.MIN_Y, BlockFace.Constants.MAX_Z),
        new BlockFace.Vertex(BlockFace.Constants.MAX_X, BlockFace.Constants.MAX_Y, BlockFace.Constants.MAX_Z)
    ),
    WEST(
        new BlockFace.Vertex(BlockFace.Constants.MIN_X, BlockFace.Constants.MAX_Y, BlockFace.Constants.MIN_Z),
        new BlockFace.Vertex(BlockFace.Constants.MIN_X, BlockFace.Constants.MIN_Y, BlockFace.Constants.MIN_Z),
        new BlockFace.Vertex(BlockFace.Constants.MIN_X, BlockFace.Constants.MIN_Y, BlockFace.Constants.MAX_Z),
        new BlockFace.Vertex(BlockFace.Constants.MIN_X, BlockFace.Constants.MAX_Y, BlockFace.Constants.MAX_Z)
    ),
    EAST(
        new BlockFace.Vertex(BlockFace.Constants.MAX_X, BlockFace.Constants.MAX_Y, BlockFace.Constants.MAX_Z),
        new BlockFace.Vertex(BlockFace.Constants.MAX_X, BlockFace.Constants.MIN_Y, BlockFace.Constants.MAX_Z),
        new BlockFace.Vertex(BlockFace.Constants.MAX_X, BlockFace.Constants.MIN_Y, BlockFace.Constants.MIN_Z),
        new BlockFace.Vertex(BlockFace.Constants.MAX_X, BlockFace.Constants.MAX_Y, BlockFace.Constants.MIN_Z)
    );

    private static final BlockFace[] ALL = Utils.make(new BlockFace[6], blockFaces -> {
        blockFaces[BlockFace.Constants.MIN_Y] = DOWN;
        blockFaces[BlockFace.Constants.MAX_Y] = UP;
        blockFaces[BlockFace.Constants.MIN_Z] = NORTH;
        blockFaces[BlockFace.Constants.MAX_Z] = SOUTH;
        blockFaces[BlockFace.Constants.MIN_X] = WEST;
        blockFaces[BlockFace.Constants.MAX_X] = EAST;
    });
    private final BlockFace.Vertex[] vertices;

    public static BlockFace byDirection(Direction direction) {
        return ALL[direction.getId()];
    }

    BlockFace(BlockFace.Vertex... vertexs) {
        this.vertices = vertexs;
    }

    public BlockFace.Vertex getVertex(int i) {
        return this.vertices[i];
    }

    @Environment(EnvType.CLIENT)
    public static final class Constants {
        public static final int MAX_Z = Direction.SOUTH.getId();
        public static final int MAX_Y = Direction.UP.getId();
        public static final int MAX_X = Direction.EAST.getId();
        public static final int MIN_Z = Direction.NORTH.getId();
        public static final int MIN_Y = Direction.DOWN.getId();
        public static final int MIN_X = Direction.WEST.getId();
    }

    @Environment(EnvType.CLIENT)
    public static class Vertex {
        public final int x;
        public final int y;
        public final int z;

        private Vertex(int i, int j, int k) {
            this.x = i;
            this.y = j;
            this.z = k;
        }
    }
}

