package net.minecraft.entity.living.mob.passive;

import java.util.Random;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;

class VillagerEntity__ItemsForEmeralds implements VillagerEntity__TradeSource {
    public ItemStack item;
    public VillagerEntity__RandomAmount emeralds;

    public VillagerEntity__ItemsForEmeralds(Item var1, VillagerEntity__RandomAmount var2) {
        this.item = new ItemStack(var1);
        this.emeralds = var2;
    }

    @Override
    public void provide(TradeOffers var1, Random var2) {
        int var3 = 1;
        if (this.emeralds != null) {
            var3 = this.emeralds.pick(var2);
        }

        ItemStack var4 = new ItemStack(Items.EMERALD, var3, 0);
        ItemStack var5 = new ItemStack(this.item.getItem(), 1, this.item.getMetadata());
        var5 = EnchantmentHelper.addRandomEnchantment(var2, var5, 5 + var2.nextInt(15));
        var1.add(new TradeOffer(var4, var5));
    }
}

