package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public enum BlockModelRenderer__AdjacencyData {
    DOWN(
        new Direction[]{Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH},
        0.5F,
        false,
        new BlockModelRenderer__SizeData[0],
        new BlockModelRenderer__SizeData[0],
        new BlockModelRenderer__SizeData[0],
        new BlockModelRenderer__SizeData[0]
    ),
    UP(
        new Direction[]{Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH},
        1.0F,
        false,
        new BlockModelRenderer__SizeData[0],
        new BlockModelRenderer__SizeData[0],
        new BlockModelRenderer__SizeData[0],
        new BlockModelRenderer__SizeData[0]
    ),
    NORTH(
        new Direction[]{Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST},
        0.8F,
        true,
        new BlockModelRenderer__SizeData[]{
            BlockModelRenderer__SizeData.UP,
            BlockModelRenderer__SizeData.FLIP_WEST,
            BlockModelRenderer__SizeData.UP,
            BlockModelRenderer__SizeData.WEST,
            BlockModelRenderer__SizeData.FLIP_UP,
            BlockModelRenderer__SizeData.WEST,
            BlockModelRenderer__SizeData.FLIP_UP,
            BlockModelRenderer__SizeData.FLIP_WEST
        },
        new BlockModelRenderer__SizeData[]{
            BlockModelRenderer__SizeData.UP,
            BlockModelRenderer__SizeData.FLIP_EAST,
            BlockModelRenderer__SizeData.UP,
            BlockModelRenderer__SizeData.EAST,
            BlockModelRenderer__SizeData.FLIP_UP,
            BlockModelRenderer__SizeData.EAST,
            BlockModelRenderer__SizeData.FLIP_UP,
            BlockModelRenderer__SizeData.FLIP_EAST
        },
        new BlockModelRenderer__SizeData[]{
            BlockModelRenderer__SizeData.DOWN,
            BlockModelRenderer__SizeData.FLIP_EAST,
            BlockModelRenderer__SizeData.DOWN,
            BlockModelRenderer__SizeData.EAST,
            BlockModelRenderer__SizeData.FLIP_DOWN,
            BlockModelRenderer__SizeData.EAST,
            BlockModelRenderer__SizeData.FLIP_DOWN,
            BlockModelRenderer__SizeData.FLIP_EAST
        },
        new BlockModelRenderer__SizeData[]{
            BlockModelRenderer__SizeData.DOWN,
            BlockModelRenderer__SizeData.FLIP_WEST,
            BlockModelRenderer__SizeData.DOWN,
            BlockModelRenderer__SizeData.WEST,
            BlockModelRenderer__SizeData.FLIP_DOWN,
            BlockModelRenderer__SizeData.WEST,
            BlockModelRenderer__SizeData.FLIP_DOWN,
            BlockModelRenderer__SizeData.FLIP_WEST
        }
    ),
    SOUTH(
        new Direction[]{Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP},
        0.8F,
        true,
        new BlockModelRenderer__SizeData[]{
            BlockModelRenderer__SizeData.UP,
            BlockModelRenderer__SizeData.FLIP_WEST,
            BlockModelRenderer__SizeData.FLIP_UP,
            BlockModelRenderer__SizeData.FLIP_WEST,
            BlockModelRenderer__SizeData.FLIP_UP,
            BlockModelRenderer__SizeData.WEST,
            BlockModelRenderer__SizeData.UP,
            BlockModelRenderer__SizeData.WEST
        },
        new BlockModelRenderer__SizeData[]{
            BlockModelRenderer__SizeData.DOWN,
            BlockModelRenderer__SizeData.FLIP_WEST,
            BlockModelRenderer__SizeData.FLIP_DOWN,
            BlockModelRenderer__SizeData.FLIP_WEST,
            BlockModelRenderer__SizeData.FLIP_DOWN,
            BlockModelRenderer__SizeData.WEST,
            BlockModelRenderer__SizeData.DOWN,
            BlockModelRenderer__SizeData.WEST
        },
        new BlockModelRenderer__SizeData[]{
            BlockModelRenderer__SizeData.DOWN,
            BlockModelRenderer__SizeData.FLIP_EAST,
            BlockModelRenderer__SizeData.FLIP_DOWN,
            BlockModelRenderer__SizeData.FLIP_EAST,
            BlockModelRenderer__SizeData.FLIP_DOWN,
            BlockModelRenderer__SizeData.EAST,
            BlockModelRenderer__SizeData.DOWN,
            BlockModelRenderer__SizeData.EAST
        },
        new BlockModelRenderer__SizeData[]{
            BlockModelRenderer__SizeData.UP,
            BlockModelRenderer__SizeData.FLIP_EAST,
            BlockModelRenderer__SizeData.FLIP_UP,
            BlockModelRenderer__SizeData.FLIP_EAST,
            BlockModelRenderer__SizeData.FLIP_UP,
            BlockModelRenderer__SizeData.EAST,
            BlockModelRenderer__SizeData.UP,
            BlockModelRenderer__SizeData.EAST
        }
    ),
    WEST(
        new Direction[]{Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH},
        0.6F,
        true,
        new BlockModelRenderer__SizeData[]{
            BlockModelRenderer__SizeData.UP,
            BlockModelRenderer__SizeData.SOUTH,
            BlockModelRenderer__SizeData.UP,
            BlockModelRenderer__SizeData.FLIP_SOUTH,
            BlockModelRenderer__SizeData.FLIP_UP,
            BlockModelRenderer__SizeData.FLIP_SOUTH,
            BlockModelRenderer__SizeData.FLIP_UP,
            BlockModelRenderer__SizeData.SOUTH
        },
        new BlockModelRenderer__SizeData[]{
            BlockModelRenderer__SizeData.UP,
            BlockModelRenderer__SizeData.NORTH,
            BlockModelRenderer__SizeData.UP,
            BlockModelRenderer__SizeData.FLIP_NORTH,
            BlockModelRenderer__SizeData.FLIP_UP,
            BlockModelRenderer__SizeData.FLIP_NORTH,
            BlockModelRenderer__SizeData.FLIP_UP,
            BlockModelRenderer__SizeData.NORTH
        },
        new BlockModelRenderer__SizeData[]{
            BlockModelRenderer__SizeData.DOWN,
            BlockModelRenderer__SizeData.NORTH,
            BlockModelRenderer__SizeData.DOWN,
            BlockModelRenderer__SizeData.FLIP_NORTH,
            BlockModelRenderer__SizeData.FLIP_DOWN,
            BlockModelRenderer__SizeData.FLIP_NORTH,
            BlockModelRenderer__SizeData.FLIP_DOWN,
            BlockModelRenderer__SizeData.NORTH
        },
        new BlockModelRenderer__SizeData[]{
            BlockModelRenderer__SizeData.DOWN,
            BlockModelRenderer__SizeData.SOUTH,
            BlockModelRenderer__SizeData.DOWN,
            BlockModelRenderer__SizeData.FLIP_SOUTH,
            BlockModelRenderer__SizeData.FLIP_DOWN,
            BlockModelRenderer__SizeData.FLIP_SOUTH,
            BlockModelRenderer__SizeData.FLIP_DOWN,
            BlockModelRenderer__SizeData.SOUTH
        }
    ),
    EAST(
        new Direction[]{Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH},
        0.6F,
        true,
        new BlockModelRenderer__SizeData[]{
            BlockModelRenderer__SizeData.FLIP_DOWN,
            BlockModelRenderer__SizeData.SOUTH,
            BlockModelRenderer__SizeData.FLIP_DOWN,
            BlockModelRenderer__SizeData.FLIP_SOUTH,
            BlockModelRenderer__SizeData.DOWN,
            BlockModelRenderer__SizeData.FLIP_SOUTH,
            BlockModelRenderer__SizeData.DOWN,
            BlockModelRenderer__SizeData.SOUTH
        },
        new BlockModelRenderer__SizeData[]{
            BlockModelRenderer__SizeData.FLIP_DOWN,
            BlockModelRenderer__SizeData.NORTH,
            BlockModelRenderer__SizeData.FLIP_DOWN,
            BlockModelRenderer__SizeData.FLIP_NORTH,
            BlockModelRenderer__SizeData.DOWN,
            BlockModelRenderer__SizeData.FLIP_NORTH,
            BlockModelRenderer__SizeData.DOWN,
            BlockModelRenderer__SizeData.NORTH
        },
        new BlockModelRenderer__SizeData[]{
            BlockModelRenderer__SizeData.FLIP_UP,
            BlockModelRenderer__SizeData.NORTH,
            BlockModelRenderer__SizeData.FLIP_UP,
            BlockModelRenderer__SizeData.FLIP_NORTH,
            BlockModelRenderer__SizeData.UP,
            BlockModelRenderer__SizeData.FLIP_NORTH,
            BlockModelRenderer__SizeData.UP,
            BlockModelRenderer__SizeData.NORTH
        },
        new BlockModelRenderer__SizeData[]{
            BlockModelRenderer__SizeData.FLIP_UP,
            BlockModelRenderer__SizeData.SOUTH,
            BlockModelRenderer__SizeData.FLIP_UP,
            BlockModelRenderer__SizeData.FLIP_SOUTH,
            BlockModelRenderer__SizeData.UP,
            BlockModelRenderer__SizeData.FLIP_SOUTH,
            BlockModelRenderer__SizeData.UP,
            BlockModelRenderer__SizeData.SOUTH
        }
    );

    protected final Direction[] corners;
    protected final float weight;
    protected final boolean nonCubicWeight;
    protected final BlockModelRenderer__SizeData[] vertex1Weights;
    protected final BlockModelRenderer__SizeData[] vertex2Weights;
    protected final BlockModelRenderer__SizeData[] vertex3Weights;
    protected final BlockModelRenderer__SizeData[] vertex4Weights;
    private static final BlockModelRenderer__AdjacencyData[] ALL = new BlockModelRenderer__AdjacencyData[6];

    BlockModelRenderer__AdjacencyData(
        Direction[] var3,
        float var4,
        boolean var5,
        BlockModelRenderer__SizeData[] var6,
        BlockModelRenderer__SizeData[] var7,
        BlockModelRenderer__SizeData[] var8,
        BlockModelRenderer__SizeData[] var9
    ) {
        this.corners = var3;
        this.weight = var4;
        this.nonCubicWeight = var5;
        this.vertex1Weights = var6;
        this.vertex2Weights = var7;
        this.vertex3Weights = var8;
        this.vertex4Weights = var9;
    }

    public static BlockModelRenderer__AdjacencyData byDirection(Direction var0) {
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

