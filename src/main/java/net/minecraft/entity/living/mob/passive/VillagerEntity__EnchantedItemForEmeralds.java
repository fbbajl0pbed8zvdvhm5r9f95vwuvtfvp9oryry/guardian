package net.minecraft.entity.living.mob.passive;

import java.util.Random;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentEntry;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;

class VillagerEntity__EnchantedItemForEmeralds implements VillagerEntity__TradeSource {
    public VillagerEntity__EnchantedItemForEmeralds() {
    }

    @Override
    public void provide(TradeOffers var1, Random var2) {
        Enchantment var3 = Enchantment.ALL[var2.nextInt(Enchantment.ALL.length)];
        int var4 = MathHelper.nextInt(var2, var3.getMinLevel(), var3.getMaxLevel());
        ItemStack var5 = Items.ENCHANTED_BOOK.withEnchantment(new EnchantmentEntry(var3, var4));
        int var6 = 2 + var2.nextInt(5 + var4 * 10) + 3 * var4;
        if (var6 > 64) {
            var6 = 64;
        }

        var1.add(new TradeOffer(new ItemStack(Items.BOOK), new ItemStack(Items.EMERALD, var6), var5));
    }
}

