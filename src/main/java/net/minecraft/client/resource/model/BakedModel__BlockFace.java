package net.minecraft.client.resource.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public enum BakedModel__BlockFace {
    DOWN(
        new BakedModel__BlockFace__Vertex(Direction.WEST, Direction.DOWN, Direction.SOUTH, null),
        new BakedModel__BlockFace__Vertex(Direction.WEST, Direction.DOWN, Direction.NORTH, null),
        new BakedModel__BlockFace__Vertex(Direction.EAST, Direction.DOWN, Direction.NORTH, null),
        new BakedModel__BlockFace__Vertex(Direction.EAST, Direction.DOWN, Direction.SOUTH, null)
    ),
    UP(
        new BakedModel__BlockFace__Vertex(Direction.WEST, Direction.UP, Direction.NORTH, null),
        new BakedModel__BlockFace__Vertex(Direction.WEST, Direction.UP, Direction.SOUTH, null),
        new BakedModel__BlockFace__Vertex(Direction.EAST, Direction.UP, Direction.SOUTH, null),
        new BakedModel__BlockFace__Vertex(Direction.EAST, Direction.UP, Direction.NORTH, null)
    ),
    NORTH(
        new BakedModel__BlockFace__Vertex(Direction.EAST, Direction.UP, Direction.NORTH, null),
        new BakedModel__BlockFace__Vertex(Direction.EAST, Direction.DOWN, Direction.NORTH, null),
        new BakedModel__BlockFace__Vertex(Direction.WEST, Direction.DOWN, Direction.NORTH, null),
        new BakedModel__BlockFace__Vertex(Direction.WEST, Direction.UP, Direction.NORTH, null)
    ),
    SOUTH(
        new BakedModel__BlockFace__Vertex(Direction.WEST, Direction.UP, Direction.SOUTH, null),
        new BakedModel__BlockFace__Vertex(Direction.WEST, Direction.DOWN, Direction.SOUTH, null),
        new BakedModel__BlockFace__Vertex(Direction.EAST, Direction.DOWN, Direction.SOUTH, null),
        new BakedModel__BlockFace__Vertex(Direction.EAST, Direction.UP, Direction.SOUTH, null)
    ),
    WEST(
        new BakedModel__BlockFace__Vertex(Direction.WEST, Direction.UP, Direction.NORTH, null),
        new BakedModel__BlockFace__Vertex(Direction.WEST, Direction.DOWN, Direction.NORTH, null),
        new BakedModel__BlockFace__Vertex(Direction.WEST, Direction.DOWN, Direction.SOUTH, null),
        new BakedModel__BlockFace__Vertex(Direction.WEST, Direction.UP, Direction.SOUTH, null)
    ),
    EAST(
        new BakedModel__BlockFace__Vertex(Direction.EAST, Direction.UP, Direction.SOUTH, null),
        new BakedModel__BlockFace__Vertex(Direction.EAST, Direction.DOWN, Direction.SOUTH, null),
        new BakedModel__BlockFace__Vertex(Direction.EAST, Direction.DOWN, Direction.NORTH, null),
        new BakedModel__BlockFace__Vertex(Direction.EAST, Direction.UP, Direction.NORTH, null)
    );

    private static final BakedModel__BlockFace[] ALL = new BakedModel__BlockFace[6];
    protected final BakedModel__BlockFace__Vertex f_8753600;
    protected final BakedModel__BlockFace__Vertex f_9556669;
    protected final BakedModel__BlockFace__Vertex f_4878944;
    protected final BakedModel__BlockFace__Vertex f_1741225;

    public static BakedModel__BlockFace byDirection(Direction var0) {
        return ALL[var0.getId()];
    }

    BakedModel__BlockFace(
        BakedModel__BlockFace__Vertex var3, BakedModel__BlockFace__Vertex var4, BakedModel__BlockFace__Vertex var5, BakedModel__BlockFace__Vertex var6
    ) {
        this.f_8753600 = var3;
        this.f_9556669 = var4;
        this.f_4878944 = var5;
        this.f_1741225 = var6;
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

