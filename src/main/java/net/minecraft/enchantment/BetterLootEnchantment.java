package net.minecraft.enchantment;

import net.minecraft.entity.EquipmentSlot;

public class BetterLootEnchantment extends Enchantment {
    protected BetterLootEnchantment(Enchantment.Rarity rarity, EnchantmentCategory enchantmentCategory, EquipmentSlot... equipmentSlots) {
        super(rarity, enchantmentCategory, equipmentSlots);
        if (enchantmentCategory == EnchantmentCategory.DIGGER) {
            this.setKey("lootBonusDigger");
        } else if (enchantmentCategory == EnchantmentCategory.FISHING_ROD) {
            this.setKey("lootBonusFishing");
        } else {
            this.setKey("lootBonus");
        }
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 15 + (i - 1) * 9;
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return super.getMinXpRequirement(i) + 50;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public boolean isCompatible(Enchantment enchantment) {
        return super.isCompatible(enchantment) && enchantment != Enchantments.SILK_TOUCH;
    }
}

