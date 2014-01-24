package net.minecraft.entity;

import java.util.Random;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedPicker__Entry;

public class FishingLootEntry extends WeightedPicker__Entry {
    private final ItemStack item;
    private float damage;
    private boolean enchantable;

    public FishingLootEntry(ItemStack var1, int var2) {
        super(var2);
        this.item = var1;
    }

    public ItemStack getItem(Random var1) {
        ItemStack var2 = this.item.copy();
        if (this.damage > 0.0F) {
            int var3 = (int)(this.damage * this.item.getMaxDamage());
            int var4 = var2.getMaxDamage() - var1.nextInt(var1.nextInt(var3) + 1);
            if (var4 > var3) {
                var4 = var3;
            }

            if (var4 < 1) {
                var4 = 1;
            }

            var2.setDamage(var4);
        }

        if (this.enchantable) {
            EnchantmentHelper.addRandomEnchantment(var1, var2, 30);
        }

        return var2;
    }

    public FishingLootEntry setDamage(float var1) {
        this.damage = var1;
        return this;
    }

    public FishingLootEntry setEnchantable() {
        this.enchantable = true;
        return this;
    }
}

