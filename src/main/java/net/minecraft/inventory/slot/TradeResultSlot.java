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
            if (!this.trader.getTradeWorld().isClient() && tradeOffer.isDisabled()) {
                this.trader.trade(tradeOffer);
            } else if (!tradeOffer.isDisabled()) {
                ItemStack itemStack2 = this.traderInventory.getItem(0);
                ItemStack itemStack3 = this.traderInventory.getItem(1);
                if (tradeOffer.m_09649776(itemStack2, itemStack3) || tradeOffer.m_09649776(itemStack3, itemStack2)) {
                    this.trader.trade(tradeOffer);
                    playerEntity.incrementStat(Stats.TRADED_WITH_VILLAGER);
                    this.traderInventory.setItem(0, itemStack2);
                    this.traderInventory.setItem(1, itemStack3);
                }
            }

            this.trader.m_02960218(this.trader.m_34899738() + tradeOffer.m_38277586());
        }

        return itemStack;
    }
}

