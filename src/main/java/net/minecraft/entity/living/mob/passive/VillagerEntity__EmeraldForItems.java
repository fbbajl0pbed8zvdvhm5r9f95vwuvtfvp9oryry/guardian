package net.minecraft.entity.living.mob.passive;

import java.util.Random;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;

class VillagerEntity__EmeraldForItems implements VillagerEntity__TradeSource {
    public Item item;
    public VillagerEntity__RandomAmount cost;

    public VillagerEntity__EmeraldForItems(Item var1, VillagerEntity__RandomAmount var2) {
        this.item = var1;
        this.cost = var2;
    }

    @Override
    public void provide(TradeOffers var1, Random var2) {
        int var3 = 1;
        if (this.cost != null) {
            var3 = this.cost.pick(var2);
        }

        var1.add(new TradeOffer(new ItemStack(this.item, var3, 0), Items.EMERALD));
    }
}

