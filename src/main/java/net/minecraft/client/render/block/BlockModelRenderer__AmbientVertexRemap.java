package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
enum BlockModelRenderer__AmbientVertexRemap {
    DOWN(0, 1, 2, 3),
    UP(2, 3, 0, 1),
    NORTH(3, 0, 1, 2),
    SOUTH(0, 1, 2, 3),
    WEST(3, 0, 1, 2),
    EAST(1, 2, 3, 0);

    private final int vertex1;
    private final int vertex2;
    private final int vertex3;
    private final int vertex4;
    private static final BlockModelRenderer__AmbientVertexRemap[] ALL = new BlockModelRenderer__AmbientVertexRemap[6];

    BlockModelRenderer__AmbientVertexRemap(int var3, int var4, int var5, int var6) {
        this.vertex1 = var3;
        this.vertex2 = var4;
        this.vertex3 = var5;
        this.vertex4 = var6;
    }

    public static BlockModelRenderer__AmbientVertexRemap byDirection(Direction var0) {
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

