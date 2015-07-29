package net.minecraft.enchantment;

import net.minecraft.entity.EquipmentSlot;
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

    public boolean canEnchant(Item item) {
        if (this == ALL) {
            return true;
        }

        if (this == BREAKABLE && item.isDamageable()) {
            return true;
        }

        if (item instanceof ArmorItem) {
            if (this == ARMOR) {
                return true;
            } else {
                ArmorItem armorItem = (ArmorItem)item;
                if (armorItem.slot == EquipmentSlot.HEAD) {
                    return this == ARMOR_HEAD;
                } else if (armorItem.slot == EquipmentSlot.LEGS) {
                    return this == ARMOR_LEGS;
                } else if (armorItem.slot == EquipmentSlot.CHEST) {
                    return this == ARMOR_TORSO;
                } else {
                    return armorItem.slot == EquipmentSlot.FEET ? this == ARMOR_FEET : false;
                }
            }
        } else if (item instanceof SwordItem) {
            return this == WEAPON;
        } else if (item instanceof ToolItem) {
            return this == DIGGER;
        } else if (item instanceof BowItem) {
            return this == BOW;
        } else {
            return item instanceof FishingRodItem ? this == FISHING_ROD : false;
        }
    }
}

