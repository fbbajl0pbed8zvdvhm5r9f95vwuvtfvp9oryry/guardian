package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum ArmorMaterial {
    LEATHER("leather", 5, new int[]{1, 3, 2, 1}, 15),
    CHAIN("chainmail", 15, new int[]{2, 5, 4, 1}, 12),
    IRON("iron", 15, new int[]{2, 6, 5, 2}, 9),
    GOLD("gold", 7, new int[]{2, 5, 3, 1}, 25),
    DIAMOND("diamond", 33, new int[]{3, 8, 6, 3}, 10);

    private final String field_12155;
    private final int field_4166;
    private final int[] field_4167;
    private final int field_4168;

    ArmorMaterial(String var3, int var4, int[] var5, int var6) {
        this.field_12155 = var3;
        this.field_4166 = var4;
        this.field_4167 = var5;
        this.field_4168 = var6;
    }

    public int method_3306(int var1) {
        return ArmorItem.method_3304()[var1] * this.field_4166;
    }

    public int method_3307(int var1) {
        return this.field_4167[var1];
    }

    public int method_3305() {
        return this.field_4168;
    }

    public Item method_6339() {
        if (this == LEATHER) {
            return Items.LEATHER;
        } else if (this == CHAIN) {
            return Items.IRON_INGOT;
        } else if (this == GOLD) {
            return Items.GOLD_INGOT;
        } else if (this == IRON) {
            return Items.IRON_INGOT;
        } else {
            return this == DIAMOND ? Items.DIAMOND : null;
        }
    }

    @Environment(EnvType.CLIENT)
    public String method_11266() {
        return this.field_12155;
    }
}

