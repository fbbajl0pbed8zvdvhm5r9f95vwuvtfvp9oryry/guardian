package net.minecraft.enchantment;

import net.minecraft.resource.Identifier;

public class LureEnchantment extends Enchantment {
    protected LureEnchantment(int var1, Identifier var2, int var3, EnchantmentCategory var4) {
        super(var1, var2, var3, var4);
        this.setKey("fishingSpeed");
    }

    @Override
    public int getMinXpRequirement(int var1) {
        return 15 + (var1 - 1) * 9;
    }

    @Override
    public int getMaxXpRequirement(int var1) {
        return super.getMinXpRequirement(var1) + 50;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }
}

