package net.minecraft.enchantment;

public class BetterLootEnchantment extends Enchantment {
    protected BetterLootEnchantment(int var1, int var2, EnchantmentTarget var3) {
        super(var1, var2, var3);
        if (var3 == EnchantmentTarget.DIGGER) {
            this.setName("lootBonusDigger");
        } else if (var3 == EnchantmentTarget.FISHING_ROD) {
            this.setName("lootBonusFishing");
        } else {
            this.setName("lootBonus");
        }
    }

    @Override
    public int getMinimumPower(int var1) {
        return 15 + (var1 - 1) * 9;
    }

    @Override
    public int getMaximumPower(int var1) {
        return super.getMinimumPower(var1) + 50;
    }

    @Override
    public int getMaximumLevel() {
        return 3;
    }

    @Override
    public boolean differs(Enchantment var1) {
        return super.differs(var1) && var1.id != SILK_TOUCH.id;
    }
}

