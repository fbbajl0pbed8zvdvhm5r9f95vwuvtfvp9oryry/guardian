package net.minecraft.entity.living.mob.passive;

import java.util.Random;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;

class VillagerEntity__ItemsForItemsAndEmeralds implements VillagerEntity__TradeSource {
    public ItemStack item;
    public VillagerEntity__RandomAmount cost;
    public ItemStack result;
    public VillagerEntity__RandomAmount amount;

    public VillagerEntity__ItemsForItemsAndEmeralds(Item var1, VillagerEntity__RandomAmount var2, Item var3, VillagerEntity__RandomAmount var4) {
        this.item = new ItemStack(var1);
        this.cost = var2;
        this.result = new ItemStack(var3);
        this.amount = var4;
    }

    @Override
    public void provide(TradeOffers var1, Random var2) {
        int var3 = 1;
        if (this.cost != null) {
            var3 = this.cost.pick(var2);
        }

        int var4 = 1;
        if (this.amount != null) {
            var4 = this.amount.pick(var2);
        }

        var1.add(
            new TradeOffer(
                new ItemStack(this.item.getItem(), var3, this.item.getMetadata()),
                new ItemStack(Items.EMERALD),
                new ItemStack(this.result.getItem(), var4, this.result.getMetadata())
            )
        );
    }
}

