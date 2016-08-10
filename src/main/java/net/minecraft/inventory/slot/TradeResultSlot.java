package net.minecraft.inventory.slot;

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
    public boolean isItemAllowed(ItemStack itemStack) {
        return false;
    }

    @Override
    public ItemStack removeItem(int i) {
        if (this.hasItem()) {
            this.removeAmount = this.removeAmount + Math.min(i, this.getItem().getSize());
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
    public ItemStack onItemRemoved(PlayerEntity playerEntity, ItemStack itemStack) {
        this.checkAchievements(itemStack);
        TradeOffer tradeOffer = this.traderInventory.getOffer();
        if (tradeOffer != null) {
            ItemStack itemStack2 = this.traderInventory.getItem(0);
            ItemStack itemStack3 = this.traderInventory.getItem(1);
            if (this.acceptPayment(tradeOffer, itemStack2, itemStack3) || this.acceptPayment(tradeOffer, itemStack3, itemStack2)) {
                this.trader.trade(tradeOffer);
                playerEntity.incrementStat(Stats.TRADED_WITH_VILLAGER);
                this.traderInventory.setItem(0, itemStack2);
                this.traderInventory.setItem(1, itemStack3);
            }
        }

        return itemStack;
    }

    private boolean acceptPayment(TradeOffer tradeOffer, ItemStack itemStack, ItemStack itemStack2) {
        ItemStack itemStack3 = tradeOffer.getPrimaryPayment();
        ItemStack itemStack4 = tradeOffer.getSecondaryPayment();
        if (itemStack.getItem() == itemStack3.getItem() && itemStack.getSize() >= itemStack3.getSize()) {
            if (!itemStack4.isEmpty() && !itemStack2.isEmpty() && itemStack4.getItem() == itemStack2.getItem() && itemStack2.getSize() >= itemStack4.getSize()) {
                itemStack.decrease(itemStack3.getSize());
                itemStack2.decrease(itemStack4.getSize());
                return true;
            }

            if (itemStack4.isEmpty() && itemStack2.isEmpty()) {
                itemStack.decrease(itemStack3.getSize());
                return true;
            }
        }

        return false;
    }
}

