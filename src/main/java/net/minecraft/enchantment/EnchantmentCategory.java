package net.minecraft.enchantment;

import net.minecraft.item.ArmorItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.Item;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolItem;

public enum EnchantmentCategory {
    ALL,
    ARMOR,
    ARMOR_FEET,
    ARMOR_LEGS,
    ARMOR_TORSO,
    ARMOR_HEAD,
    WEAPON,
    DIGGER,
    FISHING_ROD,
    BREAKABLE,
    BOW;

    public boolean canEnchant(Item var1) {
        if (this == ALL) {
            return true;
        }

        if (this == BREAKABLE && var1.isDamageable()) {
            return true;
        }

        if (var1 instanceof ArmorItem) {
            if (this == ARMOR) {
                return true;
            } else {
                ArmorItem var2 = (ArmorItem)var1;
                if (var2.slot == 0) {
                    return this == ARMOR_HEAD;
                } else if (var2.slot == 2) {
                    return this == ARMOR_LEGS;
                } else if (var2.slot == 1) {
                    return this == ARMOR_TORSO;
                } else {
                    return var2.slot == 3 ? this == ARMOR_FEET : false;
                }
            }
        } else if (var1 instanceof SwordItem) {
            return this == WEAPON;
        } else if (var1 instanceof ToolItem) {
            return this == DIGGER;
        } else if (var1 instanceof BowItem) {
            return this == BOW;
        } else {
            return var1 instanceof FishingRodItem ? this == FISHING_ROD : false;
        }
    }
}

