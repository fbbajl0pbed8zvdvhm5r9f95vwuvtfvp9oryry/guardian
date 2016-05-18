package net.minecraft.inventory.slot;

import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.Trader;
import net.minecraft.world.village.trade.TraderInventory;

public class TradeResultSlot extends InventorySlot {
    private final TraderInventory traderInventory;
    private final PlayerEntity player;
    private int removeAmount;
    private final Trader trader;

    public TradeResultSlot(PlayerEntity playerEntity, Trader trader, TraderInventory traderInventory, int i, int j, int k) {
        super(traderInventory, i, j, k);
        this.player = playerEntity;
        this.trader = trader;
        this.traderInventory = traderInventory;
    }

    @Override
    public boolean isItemAllowed(@Nullable ItemStack itemStack) {
        return false;
    }

    @Override
    public ItemStack removeItem(int i) {
        if (this.hasItem()) {
            this.removeAmount = this.removeAmount + Math.min(i, this.getItem().size);
        }

        return super.removeItem(i);
    }

    @Override
    protected void onQuickMoved(ItemStack itemStack, int i) {
        this.removeAmount += i;
        this.checkAchievements(itemStack);
    }

    @Override
    protected void checkAchievements(ItemStack itemStack) {
        itemStack.onResult(this.player.world, this.player, this.removeAmount);
        this.removeAmount = 0;
    }

    @Override
    public void onItemRemoved(PlayerEntity playerEntity, ItemStack itemStack) {
        this.checkAchievements(itemStack);
        TradeOffer tradeOffer = this.traderInventory.getOffer();
        if (tradeOffer != null) {
            ItemStack itemStack2 = this.traderInventory.getItem(0);
            ItemStack itemStack3 = this.traderInventory.getItem(1);
            if (this.acceptPayment(tradeOffer, itemStack2, itemStack3) || this.acceptPayment(tradeOffer, itemStack3, itemStack2)) {
                this.trader.trade(tradeOffer);
                playerEntity.incrementStat(Stats.TRADED_WITH_VILLAGER);
                if (itemStack2 != null && itemStack2.size <= 0) {
                    itemStack2 = null;
                }

                if (itemStack3 != null && itemStack3.size <= 0) {
                    itemStack3 = null;
                }

                this.traderInventory.setItem(0, itemStack2);
                this.traderInventory.setItem(1, itemStack3);
            }
        }
    }

    private boolean acceptPayment(TradeOffer tradeOffer, ItemStack itemStack, ItemStack itemStack2) {
        ItemStack itemStack3 = tradeOffer.getPrimaryPayment();
        ItemStack itemStack4 = tradeOffer.getSecondaryPayment();
        if (itemStack != null && itemStack.getItem() == itemStack3.getItem() && itemStack.size >= itemStack3.size) {
            if (itemStack4 != null && itemStack2 != null && itemStack4.getItem() == itemStack2.getItem() && itemStack2.size >= itemStack4.size) {
                itemStack.size = itemStack.size - itemStack3.size;
                itemStack2.size = itemStack2.size - itemStack4.size;
                return true;
            }

            if (itemStack4 == null && itemStack2 == null) {
                itemStack.size = itemStack.size - itemStack3.size;
                return true;
            }
        }

        return false;
    }
}

