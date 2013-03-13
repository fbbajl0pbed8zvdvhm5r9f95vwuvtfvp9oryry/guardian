package net.minecraft.util.math;

public enum Direction {
    DOWN(0, 1, 0, -1, 0),
    UP(1, 0, 0, 1, 0),
    NORTH(2, 3, 0, 0, -1),
    SOUTH(3, 2, 0, 0, 1),
    EAST(4, 5, -1, 0, 0),
    WEST(5, 4, 1, 0, 0);

    private final int id;
    private final int opposite;
    private final int offsetX;
    private final int offsetY;
    private final int offsetZ;
    private static final Direction[] ALL = new Direction[6];

    Direction(int var3, int var4, int var5, int var6, int var7) {
        this.id = var3;
        this.opposite = var4;
        this.offsetX = var5;
        this.offsetY = var6;
        this.offsetZ = var7;
    }

    public int getOffsetX() {
        return this.offsetX;
    }

    public int getOffsetY() {
        return this.offsetY;
    }

    public int getOffsetZ() {
        return this.offsetZ;
    }

    public static Direction getById(int var0) {
        return ALL[var0 % ALL.length];
    }

    static {
        for (Direction var3 : values()) {
            ALL[var3.id] = var3;
        }
    }
}

