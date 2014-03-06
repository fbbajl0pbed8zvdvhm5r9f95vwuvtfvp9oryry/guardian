package net.minecraft.client.resource.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public enum BakedQuad__BlockFace {
    DOWN(
        new BakedQuad__BlockFace__Vertex(Direction.WEST, Direction.DOWN, Direction.SOUTH, null),
        new BakedQuad__BlockFace__Vertex(Direction.WEST, Direction.DOWN, Direction.NORTH, null),
        new BakedQuad__BlockFace__Vertex(Direction.EAST, Direction.DOWN, Direction.NORTH, null),
        new BakedQuad__BlockFace__Vertex(Direction.EAST, Direction.DOWN, Direction.SOUTH, null)
    ),
    UP(
        new BakedQuad__BlockFace__Vertex(Direction.WEST, Direction.UP, Direction.NORTH, null),
        new BakedQuad__BlockFace__Vertex(Direction.WEST, Direction.UP, Direction.SOUTH, null),
        new BakedQuad__BlockFace__Vertex(Direction.EAST, Direction.UP, Direction.SOUTH, null),
        new BakedQuad__BlockFace__Vertex(Direction.EAST, Direction.UP, Direction.NORTH, null)
    ),
    NORTH(
        new BakedQuad__BlockFace__Vertex(Direction.EAST, Direction.UP, Direction.NORTH, null),
        new BakedQuad__BlockFace__Vertex(Direction.EAST, Direction.DOWN, Direction.NORTH, null),
        new BakedQuad__BlockFace__Vertex(Direction.WEST, Direction.DOWN, Direction.NORTH, null),
        new BakedQuad__BlockFace__Vertex(Direction.WEST, Direction.UP, Direction.NORTH, null)
    ),
    SOUTH(
        new BakedQuad__BlockFace__Vertex(Direction.WEST, Direction.UP, Direction.SOUTH, null),
        new BakedQuad__BlockFace__Vertex(Direction.WEST, Direction.DOWN, Direction.SOUTH, null),
        new BakedQuad__BlockFace__Vertex(Direction.EAST, Direction.DOWN, Direction.SOUTH, null),
        new BakedQuad__BlockFace__Vertex(Direction.EAST, Direction.UP, Direction.SOUTH, null)
    ),
    WEST(
        new BakedQuad__BlockFace__Vertex(Direction.WEST, Direction.UP, Direction.NORTH, null),
        new BakedQuad__BlockFace__Vertex(Direction.WEST, Direction.DOWN, Direction.NORTH, null),
        new BakedQuad__BlockFace__Vertex(Direction.WEST, Direction.DOWN, Direction.SOUTH, null),
        new BakedQuad__BlockFace__Vertex(Direction.WEST, Direction.UP, Direction.SOUTH, null)
    ),
    EAST(
        new BakedQuad__BlockFace__Vertex(Direction.EAST, Direction.UP, Direction.SOUTH, null),
        new BakedQuad__BlockFace__Vertex(Direction.EAST, Direction.DOWN, Direction.SOUTH, null),
        new BakedQuad__BlockFace__Vertex(Direction.EAST, Direction.DOWN, Direction.NORTH, null),
        new BakedQuad__BlockFace__Vertex(Direction.EAST, Direction.UP, Direction.NORTH, null)
    );

    private static final BakedQuad__BlockFace[] ALL = new BakedQuad__BlockFace[6];
    protected final BakedQuad__BlockFace__Vertex f_77309093;
    protected final BakedQuad__BlockFace__Vertex f_10173717;
    protected final BakedQuad__BlockFace__Vertex f_12165424;
    protected final BakedQuad__BlockFace__Vertex f_23453342;

    public static BakedQuad__BlockFace byDirection(Direction var0) {
        return ALL[var0.getId()];
    }

    BakedQuad__BlockFace(
        BakedQuad__BlockFace__Vertex var3, BakedQuad__BlockFace__Vertex var4, BakedQuad__BlockFace__Vertex var5, BakedQuad__BlockFace__Vertex var6
    ) {
        this.f_77309093 = var3;
        this.f_10173717 = var4;
        this.f_12165424 = var5;
        this.f_23453342 = var6;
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

