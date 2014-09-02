package net.minecraft.enchantment;

import java.util.Random;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class UnbreakingEnchantment extends Enchantment {
    protected UnbreakingEnchantment(int var1, Identifier var2, int var3) {
        super(var1, var2, var3, EnchantmentTarget.BREAKABLE);
        this.setName("durability");
    }

    @Override
    public int getMinimumPower(int var1) {
        return 5 + (var1 - 1) * 8;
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
    public boolean isAcceptableItem(ItemStack var1) {
        return var1.isDamageable() ? true : super.isAcceptableItem(var1);
    }

    public static boolean shouldPreventDamage(ItemStack var0, int var1, Random var2) {
        return var0.getItem() instanceof ArmorItem && var2.nextFloat() < 0.6F ? false : var2.nextInt(var1 + 1) > 0;
    }
}

