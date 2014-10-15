package net.minecraft;

import net.minecraft.block.material.MaterialColor;
import net.minecraft.util.StringIdentifiable;

public enum class_2219 implements StringIdentifiable {
    STONE(0, MaterialColor.STONE, "stone"),
    SAND(1, MaterialColor.SAND, "sandstone", "sand"),
    WOOD(2, MaterialColor.WOOD, "wood_old", "wood"),
    COBBLESTONE(3, MaterialColor.STONE, "cobblestone", "cobble"),
    BRICK(4, MaterialColor.RED, "brick"),
    SMOOTHBRICK(5, MaterialColor.STONE, "stone_brick", "smoothStoneBrick"),
    NETHERBRICK(6, MaterialColor.NETHER, "nether_brick", "netherBrick"),
    QUARTZ(7, MaterialColor.QUARTZ, "quartz");

    private static final class_2219[] field_9729 = new class_2219[values().length];
    private final int field_9730;
    private final MaterialColor field_9731;
    private final String field_9732;
    private final String field_9733;

    class_2219(int var3, MaterialColor var4, String var5) {
        this(var3, var4, var5, var5);
    }

    class_2219(int var3, MaterialColor var4, String var5, String var6) {
        this.field_9730 = var3;
        this.field_9731 = var4;
        this.field_9732 = var5;
        this.field_9733 = var6;
    }

    public int method_8926() {
        return this.field_9730;
    }

    public MaterialColor method_8928() {
        return this.field_9731;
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

