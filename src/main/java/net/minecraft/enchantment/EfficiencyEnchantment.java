package net.minecraft.enchantment;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;

public class EfficiencyEnchantment extends Enchantment {
    protected EfficiencyEnchantment(int i, Identifier identifier, int j) {
        super(i, identifier, j, EnchantmentCategory.DIGGER);
        this.setKey("digging");
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 1 + 10 * (i - 1);
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return super.getMinXpRequirement(i) + 50;
    }

    @Override
    public int getMaxLevel() {
        return 5;
    }

    @Override
    public boolean canEnchant(ItemStack itemStack) {
        return itemStack.getItem() == Items.SHEARS ? true : super.canEnchant(itemStack);
    }
}

