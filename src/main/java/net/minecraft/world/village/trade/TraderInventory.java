package net.minecraft.world.village.trade;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.DefaultedList;

public class TraderInventory implements Inventory {
    private final Trader trader;
    private final DefaultedList<ItemStack> items = DefaultedList.of(3, ItemStack.EMPTY);
    private final PlayerEntity player;
    private TradeOffer offer;
    private int offerIndex;

    public TraderInventory(PlayerEntity playerEntity, Trader trader) {
        this.player = playerEntity;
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
        ItemStack itemStack = this.items.get(0);
        ItemStack itemStack2 = this.items.get(1);
        if (itemStack.isEmpty()) {
            itemStack = itemStack2;
            itemStack2 = ItemStack.EMPTY;
        }

        if (itemStack.isEmpty()) {
            this.setItem(2, ItemStack.EMPTY);
        } else {
            TradeOffers tradeOffers = this.trader.getOffers(this.player);
            if (tradeOffers != null) {
                TradeOffer tradeOffer = tradeOffers.get(itemStack, itemStack2, this.offerIndex);
                if (tradeOffer != null && !tradeOffer.isDisabled()) {
                    this.offer = tradeOffer;
                    this.setItem(2, tradeOffer.getResult().copy());
                } else if (!itemStack2.isEmpty()) {
                    tradeOffer = tradeOffers.get(itemStack2, itemStack, this.offerIndex);
                    if (tradeOffer != null && !tradeOffer.isDisabled()) {
                        this.offer = tradeOffer;
                        this.setItem(2, tradeOffer.getResult().copy());
                    } else {
                        this.setItem(2, ItemStack.EMPTY);
                    }
                } else {
                    this.setItem(2, ItemStack.EMPTY);
                }
            }

            this.trader.updateOffer(this.getItem(2));
        }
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
        this.items.clear();
    }
}

