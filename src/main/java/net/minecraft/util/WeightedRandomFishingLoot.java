package net.minecraft.util;

import java.util.Random;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.Weight;

public class WeightedRandomFishingLoot extends Weight {
    private final ItemStack stack;
    private float damagePercent;
    private boolean enchantable;

    public WeightedRandomFishingLoot(ItemStack var1, int var2) {
        super(var2);
        this.stack = var1;
    }

    public ItemStack getItemStack(Random var1) {
        ItemStack var2 = this.stack.copy();
        if (this.damagePercent > 0.0F) {
            int var3 = (int)(this.damagePercent * this.stack.getMaxDamage());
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

    public WeightedRandomFishingLoot setDamagePercent(float var1) {
        this.damagePercent = var1;
        return this;
    }

    public WeightedRandomFishingLoot setEnchantable() {
        this.enchantable = true;
        return this;
    }
}

