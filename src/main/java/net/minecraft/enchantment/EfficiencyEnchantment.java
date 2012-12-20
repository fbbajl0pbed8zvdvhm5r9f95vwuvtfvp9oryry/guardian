package net.minecraft.enchantment;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class EfficiencyEnchantment extends Enchantment {
    protected EfficiencyEnchantment(int var1, int var2) {
        super(var1, var2, EnchantmentTarget.DIGGER);
        this.setName("digging");
    }

    @Override
    public int getMinimumPower(int var1) {
        return 1 + 10 * (var1 - 1);
    }

    @Override
    public int getMaximumPower(int var1) {
        return super.getMinimumPower(var1) + 50;
    }

    @Override
    public int getMaximumLevel() {
        return 5;
    }

    @Override
    public boolean isAcceptableItem(ItemStack var1) {
        return var1.getItem().id == Item.SHEARS.id ? true : super.isAcceptableItem(var1);
    }
}

