package net.minecraft.enchantment;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class SilkTouchEnchantment extends Enchantment {
    protected SilkTouchEnchantment(int var1, int var2) {
        super(var1, var2, EnchantmentCategory.DIGGER);
        this.setKey("untouching");
    }

    @Override
    public int getMinXpRequirement(int var1) {
        return 15;
    }

    @Override
    public int getMaxXpRequirement(int var1) {
        return super.getMinXpRequirement(var1) + 50;
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }

    @Override
    public boolean isCompatible(Enchantment var1) {
        return super.isCompatible(var1) && var1.id != FORTUNE.id;
    }

    @Override
    public boolean canEnchant(ItemStack var1) {
        return var1.getItem().id == Item.SHEARS.id ? true : super.canEnchant(var1);
    }
}

