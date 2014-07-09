package net.minecraft.enchantment;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;

public class EfficiencyEnchantment extends Enchantment {
    protected EfficiencyEnchantment(int var1, Identifier var2, int var3) {
        super(var1, var2, var3, EnchantmentCategory.DIGGER);
        this.setKey("digging");
    }

    @Override
    public int getMinXpRequirement(int var1) {
        return 1 + 10 * (var1 - 1);
    }

    @Override
    public int getMaxXpRequirement(int var1) {
        return super.getMinXpRequirement(var1) + 50;
    }

    @Override
    public int getMaxLevel() {
        return 5;
    }

    @Override
    public boolean canEnchant(ItemStack var1) {
        return var1.getItem() == Items.SHEARS ? true : super.canEnchant(var1);
    }
}

