package net.minecraft;

import net.minecraft.util.StringIdentifiable;

public enum class_2219 implements StringIdentifiable {
    STONE(0, "stone"),
    SAND(1, "sandstone", "sand"),
    WOOD(2, "wood_old", "wood"),
    COBBLESTONE(3, "cobblestone", "cobble"),
    BRICK(4, "brick"),
    SMOOTHBRICK(5, "stone_brick", "smoothStoneBrick"),
    NETHERBRICK(6, "nether_brick", "netherBrick"),
    QUARTZ(7, "quartz");

    private static final class_2219[] field_9729 = new class_2219[values().length];
    private final int field_9730;
    private final String field_9732;
    private final String field_9733;

    class_2219(int var3, String var4) {
        this(var3, var4, var4);
    }

    class_2219(int var3, String var4, String var5) {
        this.field_9730 = var3;
        this.field_9732 = var4;
        this.field_9733 = var5;
    }

    public int method_8926() {
        return this.field_9730;
    }

    @Override
    public String toString() {
        return this.field_9732;
    }

    public static class_2219 method_8927(int var0) {
        if (var0 < 0 || var0 >= field_9729.length) {
            var0 = 0;
        }

        return field_9729[var0];
    }

    @Override
    public String asString() {
        return this.field_9732;
    }

    public String method_8929() {
        return this.field_9733;
    }

    static {
        for (class_2219 var3 : values()) {
            field_9729[var3.method_8926()] = var3;
        }
    }
}

