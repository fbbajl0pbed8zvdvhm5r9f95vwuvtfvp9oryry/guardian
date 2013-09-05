package net.minecraft.enchantment;

import java.util.Random;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;

public class UnbreakingEnchantment extends Enchantment {
    protected UnbreakingEnchantment(int var1, int var2) {
        super(var1, var2, EnchantmentCategory.BREAKABLE);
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

    public static boolean shouldReduceDamage(ItemStack var0, int var1, Random var2) {
        return var0.getItem() instanceof ArmorItem && var2.nextFloat() < 0.6F ? false : var2.nextInt(var1 + 1) > 0;
    }
}

