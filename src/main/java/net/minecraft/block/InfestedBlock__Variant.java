package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.util.StringSerializable;

public enum InfestedBlock__Variant implements StringSerializable {
    STONE(0, "stone"),
    COBBLESTONE(1, "cobblestone", "cobble"),
    STONEBRICK(2, "stone_brick", "brick"),
    MOSSY_STONEBRICK(3, "mossy_brick", "mossybrick"),
    CRACKED_STONEBRICK(4, "cracked_brick", "crackedbrick"),
    CHISELED_STONEBRICK(5, "chiseled_brick", "chiseledbrick");

    private static final InfestedBlock__Variant[] BY_ID = new InfestedBlock__Variant[values().length];
    private final int id;
    private final String key;
    private final String name;

    InfestedBlock__Variant(int var3, String var4) {
        this(var3, var4, var4);
    }

    InfestedBlock__Variant(int var3, String var4, String var5) {
        this.id = var3;
        this.key = var4;
        this.name = var5;
    }

    public int getId() {
        return this.id;
    }

    @Override
    public String toString() {
        return this.key;
    }

    public static InfestedBlock__Variant byId(int var0) {
        if (var0 < 0 || var0 >= BY_ID.length) {
            var0 = 0;
        }

        return BY_ID[var0];
    }

    @Override
    public String serializeToString() {
        return this.key;
    }

    public String getName() {
        return this.name;
    }

    public abstract BlockState getHostState();

    public static InfestedBlock__Variant byHostState(BlockState var0) {
        for (InfestedBlock__Variant var4 : values()) {
            if (var0 == var4.getHostState()) {
                return var4;
            }
        }

        return STONE;
    }

    static {
        for (InfestedBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

