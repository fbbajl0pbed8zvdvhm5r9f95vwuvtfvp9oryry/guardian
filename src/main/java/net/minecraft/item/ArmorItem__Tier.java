package net.minecraft.item;

public enum ArmorItem__Tier {
    CLOTH(5, new int[]{1, 3, 2, 1}, 15),
    CHAIN(15, new int[]{2, 5, 4, 1}, 12),
    IRON(15, new int[]{2, 6, 5, 2}, 9),
    GOLD(7, new int[]{2, 5, 3, 1}, 25),
    DIAMOND(33, new int[]{3, 8, 6, 3}, 10);

    private int durability;
    private int[] protection;
    private int enchantability;

    ArmorItem__Tier(int var3, int[] var4, int var5) {
        this.durability = var3;
        this.protection = var4;
        this.enchantability = var5;
    }

    public int getDurability(int var1) {
        return ArmorItem.getBaseDurability()[var1] * this.durability;
    }

    public int getProtection(int var1) {
        return this.protection[var1];
    }

    public int getEnchantability() {
        return this.enchantability;
    }

    public int getRepairIngredient() {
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

