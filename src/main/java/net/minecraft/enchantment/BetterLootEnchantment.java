package net.minecraft.enchantment;

public class BetterLootEnchantment extends Enchantment {
    protected BetterLootEnchantment(int var1, int var2, EnchantmentCategory var3) {
        super(var1, var2, var3);
        if (var3 == EnchantmentCategory.DIGGER) {
            this.setKey("lootBonusDigger");
        } else if (var3 == EnchantmentCategory.FISHING_ROD) {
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

