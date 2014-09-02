package net.minecraft.inventory.slot;

import net.minecraft.entity.data.Trader;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TraderInventory;

public class TradeOutputSlot extends Slot {
    private final TraderInventory traderInventory;
    private PlayerEntity player;
    private int amount;
    private final Trader trader;

    public TradeOutputSlot(PlayerEntity var1, Trader var2, TraderInventory var3, int var4, int var5, int var6) {
        super(var3, var4, var5, var6);
        this.player = var1;
        this.trader = var2;
        this.traderInventory = var3;
    }

    @Override
    public boolean canInsert(ItemStack var1) {
        return false;
    }

    @Override
    public ItemStack takeStack(int var1) {
        if (this.hasStack()) {
            this.amount = this.amount + Math.min(var1, this.getStack().count);
        }

        return super.takeStack(var1);
    }

    @Override
    protected void onCrafted(ItemStack var1, int var2) {
        this.amount += var2;
        this.onCrafted(var1);
    }

    @Override
    protected void onCrafted(ItemStack var1) {
        var1.onCraft(this.player.world, this.player, this.amount);
        this.amount = 0;
    }

    @Override
    public void onTakeItem(PlayerEntity var1, ItemStack var2) {
        this.onCrafted(var2);
        TradeOffer var3 = this.traderInventory.getTradeOffer();
        if (var3 != null) {
            ItemStack var4 = this.traderInventory.getInvStack(0);
            ItemStack var5 = this.traderInventory.getInvStack(1);
            if (this.depleteBuyItems(var3, var4, var5) || this.depleteBuyItems(var3, var5, var4)) {
                this.trader.trade(var3);
                var1.incrementStat(Stats.TRADED_WITH_VILLAGER);
                if (var4 != null && var4.count <= 0) {
                    var4 = null;
                }

                if (var5 != null && var5.count <= 0) {
                    var5 = null;
                }

                this.traderInventory.setInvStack(0, var4);
                this.traderInventory.setInvStack(1, var5);
            }
        }
    }

    private boolean depleteBuyItems(TradeOffer var1, ItemStack var2, ItemStack var3) {
        ItemStack var4 = var1.getFirstStack();
        ItemStack var5 = var1.getSecondStack();
        if (var2 != null && var2.getItem() == var4.getItem()) {
            if (var5 != null && var3 != null && var5.getItem() == var3.getItem()) {
                var2.count = var2.count - var4.count;
                var3.count = var3.count - var5.count;
                return true;
            }

            if (var5 == null && var3 == null) {
                var2.count = var2.count - var4.count;
                return true;
            }
        }

        return false;
    }
}

