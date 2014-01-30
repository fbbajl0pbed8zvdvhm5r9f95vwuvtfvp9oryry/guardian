package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum ArmorItem__Tier {
    CLOTH("leather", 5, new int[]{1, 3, 2, 1}, 15),
    CHAIN("chainmail", 15, new int[]{2, 5, 4, 1}, 12),
    IRON("iron", 15, new int[]{2, 6, 5, 2}, 9),
    GOLD("gold", 7, new int[]{2, 5, 3, 1}, 25),
    DIAMOND("diamond", 33, new int[]{3, 8, 6, 3}, 10);

    private final String key;
    private final int durability;
    private final int[] protection;
    private final int enchantability;

    ArmorItem__Tier(String var3, int var4, int[] var5, int var6) {
        this.key = var3;
        this.durability = var4;
        this.protection = var5;
        this.enchantability = var6;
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

    public Item getRepairIngredient() {
        if (this == CLOTH) {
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
    public String getKey() {
        return this.key;
    }
}

