package net.minecraft.world.village.trade;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;

public class TraderInventory implements Inventory {
    private final Trader trader;
    private final DefaultedList<ItemStack> items = DefaultedList.of(3, ItemStack.EMPTY);
    @Nullable
    private TradeOffer offer;
    private int offerIndex;
    private int f_60639701;

    public TraderInventory(Trader trader) {
        this.trader = trader;
    }

    @Override
    public int getSize() {
        return this.items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemStack : this.items) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack getItem(int i) {
        return this.items.get(i);
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        ItemStack itemStack = this.items.get(i);
        if (i == 2 && !itemStack.isEmpty()) {
            return InventoryHelper.split(this.items, i, itemStack.getSize());
        }

        ItemStack itemStack2 = InventoryHelper.split(this.items, i, j);
        if (!itemStack2.isEmpty() && this.isInputSlot(i)) {
            this.updateOffer();
        }

        return itemStack2;
    }

    private boolean isInputSlot(int i) {
        return i == 0 || i == 1;
    }

    @Override
    public ItemStack removeItemQuietly(int i) {
        return InventoryHelper.remove(this.items, i);
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        this.items.set(i, itemStack);
        if (!itemStack.isEmpty() && itemStack.getSize() > this.getMaxStackSize()) {
            itemStack.setSize(this.getMaxStackSize());
        }

        if (this.isInputSlot(i)) {
            this.updateOffer();
        }
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.trader.getCustomer() == playerEntity;
    }

    @Override
    public void markDirty() {
        this.updateOffer();
    }

    public void updateOffer() {
        this.offer = null;
        ItemStack itemStack;
        ItemStack itemStack2;
        if (this.items.get(0).isEmpty()) {
            itemStack = this.items.get(1);
            itemStack2 = ItemStack.EMPTY;
        } else {
            itemStack = this.items.get(0);
            itemStack2 = this.items.get(1);
        }

        if (itemStack.isEmpty()) {
            this.setItem(2, ItemStack.EMPTY);
            this.f_60639701 = 0;
        } else {
            TradeOffers tradeOffers = this.trader.getOffers();
            if (!tradeOffers.isEmpty()) {
                TradeOffer tradeOffer = tradeOffers.get(itemStack, itemStack2, this.offerIndex);
                if (tradeOffer == null || tradeOffer.isDisabled()) {
                    this.offer = tradeOffer;
                    tradeOffer = tradeOffers.get(itemStack2, itemStack, this.offerIndex);
                }

                if (tradeOffer != null && !tradeOffer.isDisabled()) {
                    this.offer = tradeOffer;
                    this.setItem(2, tradeOffer.m_15976445());
                    this.f_60639701 = tradeOffer.m_15976445().getSize();
                } else {
                    this.setItem(2, ItemStack.EMPTY);
                    this.f_60639701 = 0;
                }
            }

            this.trader.updateOffer(this.getItem(2));
        }
    }

    @Nullable
    public TradeOffer getOffer() {
        return this.offer;
    }

    public void setOffer(int i) {
        this.offerIndex = i;
        this.updateOffer();
    }

    @Override
    public void clear() {
        this.items.clear();
    }

    @Environment(EnvType.CLIENT)
    public int m_80422717() {
        return this.f_60639701;
    }
}

