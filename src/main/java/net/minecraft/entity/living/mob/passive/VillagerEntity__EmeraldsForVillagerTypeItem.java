package net.minecraft.entity.living.mob.passive;

import java.util.Random;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;

class VillagerEntity__EmeraldsForVillagerTypeItem implements VillagerEntity__TradeSource {
    public ItemStack item;
    public VillagerEntity__RandomAmount cost;

    public VillagerEntity__EmeraldsForVillagerTypeItem(Item var1, VillagerEntity__RandomAmount var2) {
        this.item = new ItemStack(var1);
        this.cost = var2;
    }

    public VillagerEntity__EmeraldsForVillagerTypeItem(ItemStack var1, VillagerEntity__RandomAmount var2) {
        this.item = var1;
        this.cost = var2;
    }

    @Override
    public void provide(TradeOffers var1, Random var2) {
        int var3 = 1;
        if (this.cost != null) {
            var3 = this.cost.pick(var2);
        }

        ItemStack var4;
        ItemStack var5;
        if (var3 < 0) {
            var4 = new ItemStack(Items.EMERALD, 1, 0);
            var5 = new ItemStack(this.item.getItem(), -var3, this.item.getMetadata());
        } else {
            var4 = new ItemStack(Items.EMERALD, var3, 0);
            var5 = new ItemStack(this.item.getItem(), 1, this.item.getMetadata());
        }

        var1.add(new TradeOffer(var4, var5));
    }
}

