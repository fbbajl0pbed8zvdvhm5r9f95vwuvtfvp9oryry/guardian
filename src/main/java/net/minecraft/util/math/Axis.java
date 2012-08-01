package net.minecraft.util.math;

public class Axis {
    public static final int[] OFFSET_X = new int[]{0, -1, 0, 1};
    public static final int[] OFFSET_Z = new int[]{1, 0, -1, 0};
    public static final int[] AXIS_TO_DIRECTION = new int[]{3, 4, 2, 5};
    public static final int[] DIRECTION_TO_AXIS = new int[]{-1, -1, 2, 0, 1, 3};
    public static final int[] OPPOSITE = new int[]{2, 3, 0, 1};
    public static final int[] ROTATE_CLOCKWISE = new int[]{1, 2, 3, 0};
    public static final int[] ROTATE_COUNTER_CLOCKWISE = new int[]{3, 0, 1, 2};
    public static final int[][] field_2919 = new int[][]{{1, 0, 3, 2, 5, 4}, {1, 0, 5, 4, 2, 3}, {1, 0, 2, 3, 4, 5}, {1, 0, 4, 5, 3, 2}};
}

