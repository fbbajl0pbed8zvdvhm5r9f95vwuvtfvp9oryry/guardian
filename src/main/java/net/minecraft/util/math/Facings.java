package net.minecraft.util.math;

public class Facings {
    public static final int[] X_OFFSET = new int[]{0, -1, 0, 1};
    public static final int[] Z_OFFSET = new int[]{1, 0, -1, 0};
    public static final int[] TO_DIR = new int[]{Direction.SOUTH.getId(), Direction.WEST.getId(), Direction.NORTH.getId(), Direction.EAST.getId()};
    public static final int[] FROM_DIR = new int[]{-1, -1, 2, 0, 1, 3};
    public static final int[] OPPOSITE = new int[]{2, 3, 0, 1};
    public static final int[] CLOCKWISE = new int[]{1, 2, 3, 0};
    public static final int[] ANTICLOCKWISE = new int[]{3, 0, 1, 2};
    public static final int[][] BED_FACINGS = new int[][]{
        {Direction.UP.getId(), Direction.DOWN.getId(), Direction.SOUTH.getId(), Direction.NORTH.getId(), Direction.EAST.getId(), Direction.WEST.getId()},
        {Direction.UP.getId(), Direction.DOWN.getId(), Direction.EAST.getId(), Direction.WEST.getId(), Direction.NORTH.getId(), Direction.SOUTH.getId()},
        {Direction.UP.getId(), Direction.DOWN.getId(), Direction.NORTH.getId(), Direction.SOUTH.getId(), Direction.WEST.getId(), Direction.EAST.getId()},
        {Direction.UP.getId(), Direction.DOWN.getId(), Direction.WEST.getId(), Direction.EAST.getId(), Direction.SOUTH.getId(), Direction.NORTH.getId()}
    };

    public static int fromRelativePosition(double var0, double var2) {
        if (MathHelper.abs((float)var0) > MathHelper.abs((float)var2)) {
            return var0 > 0.0 ? 1 : 3;
        } else {
            return var2 > 0.0 ? 2 : 0;
        }
    }
}

