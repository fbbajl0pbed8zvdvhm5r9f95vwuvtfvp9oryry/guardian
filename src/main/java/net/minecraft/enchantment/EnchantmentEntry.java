package net.minecraft.enchantment;

import net.minecraft.util.WeightedPicker__Entry;

public class EnchantmentEntry extends WeightedPicker__Entry {
    public final Enchantment enchantment;
    public final int level;

    public EnchantmentEntry(Enchantment var1, int var2) {
        super(var1.getType());
        this.enchantment = var1;
        this.level = var2;
    }
}

