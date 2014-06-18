package net.minecraft.block;

public enum StonebrickBlock__Variant {
    DEFAULT(0, "default"),
    MOSSY(1, "mossy"),
    CRACKED(2, "cracked"),
    CHISELED(3, "chiseled");

    private static final StonebrickBlock__Variant[] BY_ID = new StonebrickBlock__Variant[values().length];
    private final int id;
    private final String name;

    StonebrickBlock__Variant(int var3, String var4) {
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
        return this.name;
    }

    public static StonebrickBlock__Variant byId(int var0) {
        if (var0 < 0 || var0 >= BY_ID.length) {
            var0 = 0;
        }

        return BY_ID[var0];
    }

    static {
        for (StonebrickBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

