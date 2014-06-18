package net.minecraft.block;

public enum DirtBlock__Variant {
    DIRT(0, "default"),
    COARSE_DIRT(1, "coarse"),
    PODZOL(2, "podzol");

    private static final DirtBlock__Variant[] BY_ID = new DirtBlock__Variant[values().length];
    private final int id;
    private final String name;

    DirtBlock__Variant(int var3, String var4) {
        this.id = var3;
        this.name = var4;
    }

    public int getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public String toString() {
        return this == COARSE_DIRT ? "coarse_dirt" : this.name;
    }

    public static DirtBlock__Variant byId(int var0) {
        if (var0 < 0 || var0 >= BY_ID.length) {
            var0 = 0;
        }

        return BY_ID[var0];
    }

    static {
        for (DirtBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

