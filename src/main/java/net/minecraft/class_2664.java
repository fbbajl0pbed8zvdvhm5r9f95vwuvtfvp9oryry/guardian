package net.minecraft;

import java.util.Random;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TraderOfferList;

class class_2664 implements class_2668 {
    public class_2664() {
    }

    @Override
    public void method_11230(TraderOfferList var1, Random var2) {
        Enchantment var3 = Enchantment.ALL_ENCHANTMENTS[var2.nextInt(Enchantment.ALL_ENCHANTMENTS.length)];
        int var4 = MathHelper.nextInt(var2, var3.getMinimumLevel(), var3.getMaximumLevel());
        ItemStack var5 = Items.ENCHANTED_BOOK.getAsItemStack(new EnchantmentLevelEntry(var3, var4));
        int var6 = 2 + var2.nextInt(5 + var4 * 10) + 3 * var4;
        if (var6 > 64) {
            var6 = 64;
        }

        var1.add(new TradeOffer(new ItemStack(Items.BOOK), new ItemStack(Items.EMERALD, var6), var5));
    }
}

