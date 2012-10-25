package net.minecraft.item;

public enum ArmorMaterial {
    CLOTH(5, new int[]{1, 3, 2, 1}, 15),
    CHAIN(15, new int[]{2, 5, 4, 1}, 12),
    IRON(15, new int[]{2, 6, 5, 2}, 9),
    GOLD(7, new int[]{2, 5, 3, 1}, 25),
    DIAMOND(33, new int[]{3, 8, 6, 3}, 10);

    private int field_4166;
    private int[] field_4167;
    private int field_4168;

    ArmorMaterial(int var3, int[] var4, int var5) {
        this.field_4166 = var3;
        this.field_4167 = var4;
        this.field_4168 = var5;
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

    public int getRepairMaterial() {
        if (this == CLOTH) {
            return Item.LEATHER.id;
        } else if (this == CHAIN) {
            return Item.IRON_INGOT.id;
        } else if (this == GOLD) {
            return Item.GOLD_INGOT.id;
        } else if (this == IRON) {
            return Item.IRON_INGOT.id;
        } else {
            return this == DIAMOND ? Item.DIAMOND.id : 0;
        }
    }
}

