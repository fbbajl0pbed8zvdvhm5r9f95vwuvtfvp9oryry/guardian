package net.minecraft.entity;

import java.util.Random;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedPicker;

public class FishingLootEntry extends WeightedPicker.Entry {
    private final ItemStack item;
    private float damage;
    private boolean enchantable;

    public FishingLootEntry(ItemStack itemStack, int i) {
        super(i);
        this.item = itemStack;
    }

    public ItemStack getItem(Random random) {
        ItemStack itemStack = this.item.copy();
        if (this.damage > 0.0F) {
            int i = (int)(this.damage * this.item.getMaxDamage());
            int j = itemStack.getMaxDamage() - random.nextInt(random.nextInt(i) + 1);
            if (j > i) {
                j = i;
            }

            if (j < 1) {
                j = 1;
            }

            itemStack.setDamage(j);
        }

        if (this.enchantable) {
            EnchantmentHelper.addRandomEnchantment(random, itemStack, 30, true);
        }

        return itemStack;
    }

    public FishingLootEntry setDamage(float f) {
        this.damage = f;
        return this;
    }

    public FishingLootEntry setEnchantable() {
        this.enchantable = true;
        return this;
    }
}

