package net.minecraft.inventory.slot;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.Trader;
import net.minecraft.world.village.trade.TraderInventory;

public class TradeResultSlot extends InventorySlot {
    private final TraderInventory traderInventory;
    private PlayerEntity player;
    private int removeAmount;
    private final Trader trader;

    public TradeResultSlot(PlayerEntity var1, Trader var2, TraderInventory var3, int var4, int var5, int var6) {
        super(var3, var4, var5, var6);
        this.player = var1;
        this.trader = var2;
        this.traderInventory = var3;
    }

    @Override
    public boolean isItemAllowed(ItemStack var1) {
        return false;
    }

    @Override
    public ItemStack removeItem(int var1) {
        if (this.hasItem()) {
            this.removeAmount = this.removeAmount + Math.min(var1, this.getItem().size);
        }

        return super.removeItem(var1);
    }

    @Override
    protected void onQuickMoved(ItemStack var1, int var2) {
        this.removeAmount += var2;
        this.checkAchievements(var1);
    }

    @Override
    protected void checkAchievements(ItemStack var1) {
        var1.onResult(this.player.world, this.player, this.removeAmount);
        this.removeAmount = 0;
    }

    @Override
    public void onItemRemoved(PlayerEntity var1, ItemStack var2) {
        this.checkAchievements(var2);
        TradeOffer var3 = this.traderInventory.getOffer();
        if (var3 != null) {
            ItemStack var4 = this.traderInventory.getItem(0);
            ItemStack var5 = this.traderInventory.getItem(1);
            if (this.acceptPayment(var3, var4, var5) || this.acceptPayment(var3, var5, var4)) {
                this.trader.trade(var3);
                var1.incrementStat(Stats.TRADED_WITH_VILLAGER);
                if (var4 != null && var4.size <= 0) {
                    var4 = null;
                }

                if (var5 != null && var5.size <= 0) {
                    var5 = null;
                }

                this.traderInventory.setItem(0, var4);
                this.traderInventory.setItem(1, var5);
            }
        }
    }

    private boolean acceptPayment(TradeOffer var1, ItemStack var2, ItemStack var3) {
        ItemStack var4 = var1.getPrimaryPayment();
        ItemStack var5 = var1.getSecondaryPayment();
        if (var2 != null && var2.getItem() == var4.getItem()) {
            if (var5 != null && var3 != null && var5.getItem() == var3.getItem()) {
                var2.size = var2.size - var4.size;
                var3.size = var3.size - var5.size;
                return true;
            }

            if (var5 == null && var3 == null) {
                var2.size = var2.size - var4.size;
                return true;
            }
        }

        return false;
    }
}

