package net.minecraft.world.inventory;

import java.util.Iterator;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

public class MerchantContainer implements Container {
    private final Merchant merchant;
    private final NonNullList<ItemStack> itemStacks;
    @Nullable
    private MerchantOffer activeOffer;
    private int selectionHint;
    private int futureXp;

    public MerchantContainer(Merchant merchant) {
        this.itemStacks = NonNullList.withSize(3, ItemStack.EMPTY);
        this.merchant = merchant;
    }

    public int getContainerSize() {
        return this.itemStacks.size();
    }

    public boolean isEmpty() {
        Iterator var1 = this.itemStacks.iterator();

        ItemStack itemStack;
        do {
            if (!var1.hasNext()) {
                return true;
            }

            itemStack = (ItemStack)var1.next();
        } while(itemStack.isEmpty());

        return false;
    }

    public ItemStack getItem(int i) {
        return (ItemStack)this.itemStacks.get(i);
    }

    public ItemStack removeItem(int i, int j) {
        ItemStack itemStack = (ItemStack)this.itemStacks.get(i);
        if (i == 2 && !itemStack.isEmpty()) {
            return ContainerHelper.removeItem(this.itemStacks, i, itemStack.getCount());
        } else {
            ItemStack itemStack2 = ContainerHelper.removeItem(this.itemStacks, i, j);
            if (!itemStack2.isEmpty() && this.isPaymentSlot(i)) {
                this.updateSellItem();
            }

            return itemStack2;
        }
    }

    private boolean isPaymentSlot(int i) {
        return i == 0 || i == 1;
    }

    public ItemStack removeItemNoUpdate(int i) {
        return ContainerHelper.takeItem(this.itemStacks, i);
    }

    public void setItem(int i, ItemStack itemStack) {
        this.itemStacks.set(i, itemStack);
        if (!itemStack.isEmpty() && itemStack.getCount() > this.getMaxStackSize()) {
            itemStack.setCount(this.getMaxStackSize());
        }

        if (this.isPaymentSlot(i)) {
            this.updateSellItem();
        }

    }

    public boolean stillValid(Player player) {
        return this.merchant.getTradingPlayer() == player;
    }

    public void setChanged() {
        this.updateSellItem();
    }

    public void updateSellItem() {
        this.activeOffer = null;
        ItemStack itemStack3;
        ItemStack itemStack4;
        if (((ItemStack)this.itemStacks.get(0)).isEmpty()) {
            itemStack3 = (ItemStack)this.itemStacks.get(1);
            itemStack4 = ItemStack.EMPTY;
        } else {
            itemStack3 = (ItemStack)this.itemStacks.get(0);
            itemStack4 = (ItemStack)this.itemStacks.get(1);
        }

        if (itemStack3.isEmpty()) {
            this.setItem(2, ItemStack.EMPTY);
            this.futureXp = 0;
        } else {
            MerchantOffers merchantOffers = this.merchant.getOffers();
            if (!merchantOffers.isEmpty()) {
                MerchantOffer merchantOffer = merchantOffers.getRecipeFor(itemStack3, itemStack4, this.selectionHint);
                if (merchantOffer == null || merchantOffer.isOutOfStock()) {
                    this.activeOffer = merchantOffer;
                    merchantOffer = merchantOffers.getRecipeFor(itemStack4, itemStack3, this.selectionHint);
                }

                if (merchantOffer != null && !merchantOffer.isOutOfStock()) {
                    this.activeOffer = merchantOffer;
                    this.setItem(2, merchantOffer.assemble());
                    this.futureXp = merchantOffer.getXp();
                } else {
                    this.setItem(2, ItemStack.EMPTY);
                    this.futureXp = 0;
                }
            }

            this.merchant.notifyTradeUpdated(this.getItem(2));
        }
    }

    @Nullable
    public MerchantOffer getActiveOffer() {
        return this.activeOffer;
    }

    public void setSelectionHint(int i) {
        this.selectionHint = i;
        this.updateSellItem();
    }

    public void clearContent() {
        this.itemStacks.clear();
    }

    @Environment(EnvType.CLIENT)
    public int getFutureXp() {
        return this.futureXp;
    }
}

