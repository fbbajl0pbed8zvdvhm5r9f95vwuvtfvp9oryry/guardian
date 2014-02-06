package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public enum BlockRenderer__AdjacencyData {
    DOWN(
        new Direction[]{Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH},
        0.5F,
        false,
        new BlockRenderer__SizeData[0],
        new BlockRenderer__SizeData[0],
        new BlockRenderer__SizeData[0],
        new BlockRenderer__SizeData[0]
    ),
    UP(
        new Direction[]{Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH},
        1.0F,
        false,
        new BlockRenderer__SizeData[0],
        new BlockRenderer__SizeData[0],
        new BlockRenderer__SizeData[0],
        new BlockRenderer__SizeData[0]
    ),
    NORTH(
        new Direction[]{Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST},
        0.8F,
        true,
        new BlockRenderer__SizeData[]{
            BlockRenderer__SizeData.UP,
            BlockRenderer__SizeData.FLIP_WEST,
            BlockRenderer__SizeData.UP,
            BlockRenderer__SizeData.WEST,
            BlockRenderer__SizeData.FLIP_UP,
            BlockRenderer__SizeData.WEST,
            BlockRenderer__SizeData.FLIP_UP,
            BlockRenderer__SizeData.FLIP_WEST
        },
        new BlockRenderer__SizeData[]{
            BlockRenderer__SizeData.UP,
            BlockRenderer__SizeData.FLIP_EAST,
            BlockRenderer__SizeData.UP,
            BlockRenderer__SizeData.EAST,
            BlockRenderer__SizeData.FLIP_UP,
            BlockRenderer__SizeData.EAST,
            BlockRenderer__SizeData.FLIP_UP,
            BlockRenderer__SizeData.FLIP_EAST
        },
        new BlockRenderer__SizeData[]{
            BlockRenderer__SizeData.DOWN,
            BlockRenderer__SizeData.FLIP_EAST,
            BlockRenderer__SizeData.DOWN,
            BlockRenderer__SizeData.EAST,
            BlockRenderer__SizeData.FLIP_DOWN,
            BlockRenderer__SizeData.EAST,
            BlockRenderer__SizeData.FLIP_DOWN,
            BlockRenderer__SizeData.FLIP_EAST
        },
        new BlockRenderer__SizeData[]{
            BlockRenderer__SizeData.DOWN,
            BlockRenderer__SizeData.FLIP_WEST,
            BlockRenderer__SizeData.DOWN,
            BlockRenderer__SizeData.WEST,
            BlockRenderer__SizeData.FLIP_DOWN,
            BlockRenderer__SizeData.WEST,
            BlockRenderer__SizeData.FLIP_DOWN,
            BlockRenderer__SizeData.FLIP_WEST
        }
    ),
    SOUTH(
        new Direction[]{Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP},
        0.8F,
        true,
        new BlockRenderer__SizeData[]{
            BlockRenderer__SizeData.UP,
            BlockRenderer__SizeData.FLIP_WEST,
            BlockRenderer__SizeData.FLIP_UP,
            BlockRenderer__SizeData.FLIP_WEST,
            BlockRenderer__SizeData.FLIP_UP,
            BlockRenderer__SizeData.WEST,
            BlockRenderer__SizeData.UP,
            BlockRenderer__SizeData.WEST
        },
        new BlockRenderer__SizeData[]{
            BlockRenderer__SizeData.DOWN,
            BlockRenderer__SizeData.FLIP_WEST,
            BlockRenderer__SizeData.FLIP_DOWN,
            BlockRenderer__SizeData.FLIP_WEST,
            BlockRenderer__SizeData.FLIP_DOWN,
            BlockRenderer__SizeData.WEST,
            BlockRenderer__SizeData.DOWN,
            BlockRenderer__SizeData.WEST
        },
        new BlockRenderer__SizeData[]{
            BlockRenderer__SizeData.DOWN,
            BlockRenderer__SizeData.FLIP_EAST,
            BlockRenderer__SizeData.FLIP_DOWN,
            BlockRenderer__SizeData.FLIP_EAST,
            BlockRenderer__SizeData.FLIP_DOWN,
            BlockRenderer__SizeData.EAST,
            BlockRenderer__SizeData.DOWN,
            BlockRenderer__SizeData.EAST
        },
        new BlockRenderer__SizeData[]{
            BlockRenderer__SizeData.UP,
            BlockRenderer__SizeData.FLIP_EAST,
            BlockRenderer__SizeData.FLIP_UP,
            BlockRenderer__SizeData.FLIP_EAST,
            BlockRenderer__SizeData.FLIP_UP,
            BlockRenderer__SizeData.EAST,
            BlockRenderer__SizeData.UP,
            BlockRenderer__SizeData.EAST
        }
    ),
    WEST(
        new Direction[]{Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH},
        0.6F,
        true,
        new BlockRenderer__SizeData[]{
            BlockRenderer__SizeData.UP,
            BlockRenderer__SizeData.SOUTH,
            BlockRenderer__SizeData.UP,
            BlockRenderer__SizeData.FLIP_SOUTH,
            BlockRenderer__SizeData.FLIP_UP,
            BlockRenderer__SizeData.FLIP_SOUTH,
            BlockRenderer__SizeData.FLIP_UP,
            BlockRenderer__SizeData.SOUTH
        },
        new BlockRenderer__SizeData[]{
            BlockRenderer__SizeData.UP,
            BlockRenderer__SizeData.NORTH,
            BlockRenderer__SizeData.UP,
            BlockRenderer__SizeData.FLIP_NORTH,
            BlockRenderer__SizeData.FLIP_UP,
            BlockRenderer__SizeData.FLIP_NORTH,
            BlockRenderer__SizeData.FLIP_UP,
            BlockRenderer__SizeData.NORTH
        },
        new BlockRenderer__SizeData[]{
            BlockRenderer__SizeData.DOWN,
            BlockRenderer__SizeData.NORTH,
            BlockRenderer__SizeData.DOWN,
            BlockRenderer__SizeData.FLIP_NORTH,
            BlockRenderer__SizeData.FLIP_DOWN,
            BlockRenderer__SizeData.FLIP_NORTH,
            BlockRenderer__SizeData.FLIP_DOWN,
            BlockRenderer__SizeData.NORTH
        },
        new BlockRenderer__SizeData[]{
            BlockRenderer__SizeData.DOWN,
            BlockRenderer__SizeData.SOUTH,
            BlockRenderer__SizeData.DOWN,
            BlockRenderer__SizeData.FLIP_SOUTH,
            BlockRenderer__SizeData.FLIP_DOWN,
            BlockRenderer__SizeData.FLIP_SOUTH,
            BlockRenderer__SizeData.FLIP_DOWN,
            BlockRenderer__SizeData.SOUTH
        }
    ),
    EAST(
        new Direction[]{Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH},
        0.6F,
        true,
        new BlockRenderer__SizeData[]{
            BlockRenderer__SizeData.FLIP_DOWN,
            BlockRenderer__SizeData.SOUTH,
            BlockRenderer__SizeData.FLIP_DOWN,
            BlockRenderer__SizeData.FLIP_SOUTH,
            BlockRenderer__SizeData.DOWN,
            BlockRenderer__SizeData.FLIP_SOUTH,
            BlockRenderer__SizeData.DOWN,
            BlockRenderer__SizeData.SOUTH
        },
        new BlockRenderer__SizeData[]{
            BlockRenderer__SizeData.FLIP_DOWN,
            BlockRenderer__SizeData.NORTH,
            BlockRenderer__SizeData.FLIP_DOWN,
            BlockRenderer__SizeData.FLIP_NORTH,
            BlockRenderer__SizeData.DOWN,
            BlockRenderer__SizeData.FLIP_NORTH,
            BlockRenderer__SizeData.DOWN,
            BlockRenderer__SizeData.NORTH
        },
        new BlockRenderer__SizeData[]{
            BlockRenderer__SizeData.FLIP_UP,
            BlockRenderer__SizeData.NORTH,
            BlockRenderer__SizeData.FLIP_UP,
            BlockRenderer__SizeData.FLIP_NORTH,
            BlockRenderer__SizeData.UP,
            BlockRenderer__SizeData.FLIP_NORTH,
            BlockRenderer__SizeData.UP,
            BlockRenderer__SizeData.NORTH
        },
        new BlockRenderer__SizeData[]{
            BlockRenderer__SizeData.FLIP_UP,
            BlockRenderer__SizeData.SOUTH,
            BlockRenderer__SizeData.FLIP_UP,
            BlockRenderer__SizeData.FLIP_SOUTH,
            BlockRenderer__SizeData.UP,
            BlockRenderer__SizeData.FLIP_SOUTH,
            BlockRenderer__SizeData.UP,
            BlockRenderer__SizeData.SOUTH
        }
    );

    protected final Direction[] corners;
    protected final float weight;
    protected final boolean nonCubicWeight;
    protected final BlockRenderer__SizeData[] vertex1Weights;
    protected final BlockRenderer__SizeData[] vertex2Weights;
    protected final BlockRenderer__SizeData[] vertex3Weights;
    protected final BlockRenderer__SizeData[] vertex4Weights;
    private static final BlockRenderer__AdjacencyData[] ALL = new BlockRenderer__AdjacencyData[6];

    BlockRenderer__AdjacencyData(
        Direction[] var3,
        float var4,
        boolean var5,
        BlockRenderer__SizeData[] var6,
        BlockRenderer__SizeData[] var7,
        BlockRenderer__SizeData[] var8,
        BlockRenderer__SizeData[] var9
    ) {
        this.corners = var3;
        this.weight = var4;
        this.nonCubicWeight = var5;
        this.vertex1Weights = var6;
        this.vertex2Weights = var7;
        this.vertex3Weights = var8;
        this.vertex4Weights = var9;
    }

    public static BlockRenderer__AdjacencyData byDirection(Direction var0) {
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

