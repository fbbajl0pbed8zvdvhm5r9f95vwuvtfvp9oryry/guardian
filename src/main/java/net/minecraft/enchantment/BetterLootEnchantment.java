package net.minecraft.enchantment;

import net.minecraft.resource.Identifier;

public class BetterLootEnchantment extends Enchantment {
    protected BetterLootEnchantment(int var1, Identifier var2, int var3, EnchantmentCategory var4) {
        super(var1, var2, var3, var4);
        if (var4 == EnchantmentCategory.DIGGER) {
            this.setKey("lootBonusDigger");
        } else if (var4 == EnchantmentCategory.FISHING_ROD) {
            this.setKey("lootBonusFishing");
        } else {
            this.setKey("lootBonus");
        }
    }

    @Override
    public int getMinXpRequirement(int var1) {
        return 15 + (var1 - 1) * 9;
    }

    @Override
    public int getMaxXpRequirement(int var1) {
        return super.getMinXpRequirement(var1) + 50;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public boolean isCompatible(Enchantment var1) {
        return super.isCompatible(var1) && var1.id != SILK_TOUCH.id;
    }
}

