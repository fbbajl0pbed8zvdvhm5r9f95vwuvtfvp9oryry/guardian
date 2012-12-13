package net.minecraft.enchantment;

import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;

public class ThornsEnchantment extends Enchantment {
    public ThornsEnchantment(int var1, int var2) {
        super(var1, var2, EnchantmentCategory.ARMOR_TORSO);
        this.setKey("thorns");
    }

    @Override
    public int getMinXpRequirement(int var1) {
        return 10 + 20 * (var1 - 1);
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
        return var1.getItem() instanceof ArmorItem ? true : super.canEnchant(var1);
    }
}

