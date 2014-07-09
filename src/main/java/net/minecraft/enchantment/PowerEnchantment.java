package net.minecraft.enchantment;

import net.minecraft.resource.Identifier;

public class PowerEnchantment extends Enchantment {
    public PowerEnchantment(int var1, Identifier var2, int var3) {
        super(var1, var2, var3, EnchantmentCategory.BOW);
        this.setKey("arrowDamage");
    }

    @Override
    public int getMinXpRequirement(int var1) {
        return 1 + (var1 - 1) * 10;
    }

    @Override
    public int getMaxXpRequirement(int var1) {
        return this.getMinXpRequirement(var1) + 15;
    }

    @Override
    public int getMaxLevel() {
        return 5;
    }
}

