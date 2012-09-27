package net.minecraft.util.math;

public class Directions {
    public static final int[] OPPOSITE = new int[]{1, 0, 3, 2, 5, 4};
    public static final int[] X_OFFSET = new int[]{0, 0, 0, 0, -1, 1};
    public static final int[] Y_OFFSET = new int[]{-1, 1, 0, 0, 0, 0};
    public static final int[] Z_OFFSET = new int[]{0, 0, -1, 1, 0, 0};
    public static final String[] NAMES = new String[]{"DOWN", "UP", "NORTH", "SOUTH", "WEST", "EAST"};
}

