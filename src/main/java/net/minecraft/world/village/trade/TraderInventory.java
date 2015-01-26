package net.minecraft.world.village.trade;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class TraderInventory implements Inventory {
    private final Trader trader;
    private ItemStack[] items = new ItemStack[3];
    private final PlayerEntity player;
    private TradeOffer offer;
    private int offerIndex;

    public TraderInventory(PlayerEntity playerEntity, Trader trader) {
        this.player = playerEntity;
        this.trader = trader;
    }

    @Override
    public int getSize() {
        return this.items.length;
    }

    @Override
    public ItemStack getItem(int i) {
        return this.items[i];
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        if (this.items[i] != null) {
            if (i == 2) {
                ItemStack itemStack = this.items[i];
                this.items[i] = null;
                return itemStack;
            }

            if (this.items[i].size <= j) {
                ItemStack itemStack2 = this.items[i];
                this.items[i] = null;
                if (this.isInputSlot(i)) {
                    this.updateOffer();
                }

                return itemStack2;
            } else {
                ItemStack itemStack3 = this.items[i].split(j);
                if (this.items[i].size == 0) {
                    this.items[i] = null;
                }

                if (this.isInputSlot(i)) {
                    this.updateOffer();
                }

                return itemStack3;
            }
        } else {
            return null;
        }
    }

    private boolean isInputSlot(int i) {
        return i == 0 || i == 1;
    }

    @Override
    public ItemStack removeItemQuietly(int i) {
        if (this.items[i] != null) {
            ItemStack itemStack = this.items[i];
            this.items[i] = null;
            return itemStack;
        } else {
            return null;
        }
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        this.items[i] = itemStack;
        if (itemStack != null && itemStack.size > this.getMaxStackSize()) {
            itemStack.size = this.getMaxStackSize();
        }

        if (this.isInputSlot(i)) {
            this.updateOffer();
        }
    }

    @Override
    public String getName() {
        return "mob.villager";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public Text getDisplayName() {
        return this.hasCustomName() ? new LiteralText(this.getName()) : new TranslatableText(this.getName());
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.trader.getCustomer() == playerEntity;
    }

    @Override
    public void onOpen(PlayerEntity playerEntity) {
    }

    @Override
    public void onClose(PlayerEntity playerEntity) {
    }

    @Override
    public boolean isItemAllowed(int i, ItemStack itemStack) {
        return true;
    }

    @Override
    public void markDirty() {
        this.updateOffer();
    }

    public void updateOffer() {
        this.offer = null;
        ItemStack itemStack = this.items[0];
        ItemStack itemStack2 = this.items[1];
        if (itemStack == null) {
            itemStack = itemStack2;
            itemStack2 = null;
        }

        if (itemStack == null) {
            this.setItem(2, null);
        } else {
            TradeOffers tradeOffers = this.trader.getOffers(this.player);
            if (tradeOffers != null) {
                TradeOffer tradeOffer = tradeOffers.get(itemStack, itemStack2, this.offerIndex);
                if (tradeOffer != null && !tradeOffer.isDisabled()) {
                    this.offer = tradeOffer;
                    this.setItem(2, tradeOffer.getResult().copy());
                } else if (itemStack2 != null) {
                    tradeOffer = tradeOffers.get(itemStack2, itemStack, this.offerIndex);
                    if (tradeOffer != null && !tradeOffer.isDisabled()) {
                        this.offer = tradeOffer;
                        this.setItem(2, tradeOffer.getResult().copy());
                    } else {
                        this.setItem(2, null);
                    }
                } else {
                    this.setItem(2, null);
                }
            }
        }

        this.trader.updateOffer(this.getItem(2));
    }

    public TradeOffer getOffer() {
        return this.offer;
    }

    public void setOffer(int i) {
        this.offerIndex = i;
        this.updateOffer();
    }

    @Override
    public int getData(int i) {
        return 0;
    }

    @Override
    public void setData(int i, int j) {
    }

    @Override
    public int getDataSize() {
        return 0;
    }

    @Override
    public void clear() {
        for (int i = 0; i < this.items.length; i++) {
            this.items[i] = null;
        }
    }
}

