package net.minecraft.enchantment;

import net.minecraft.item.ItemStack;

public class UnbreakingEnchantment extends Enchantment {
    protected UnbreakingEnchantment(int var1, int var2) {
        super(var1, var2, EnchantmentCategory.DIGGER);
        this.setKey("durability");
    }

    @Override
    public int getMinXpRequirement(int var1) {
        return 5 + (var1 - 1) * 8;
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
    public boolean canEnchant(ItemStack var1) {
        return var1.isDamageable() ? true : super.canEnchant(var1);
    }
}

