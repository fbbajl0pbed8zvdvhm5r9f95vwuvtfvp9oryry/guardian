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

    public TraderInventory(PlayerEntity var1, Trader var2) {
        this.player = var1;
        this.trader = var2;
    }

    @Override
    public int getSize() {
        return this.items.length;
    }

    @Override
    public ItemStack getItem(int var1) {
        return this.items[var1];
    }

    @Override
    public ItemStack removeItem(int var1, int var2) {
        if (this.items[var1] != null) {
            if (var1 == 2) {
                ItemStack var5 = this.items[var1];
                this.items[var1] = null;
                return var5;
            }

            if (this.items[var1].size <= var2) {
                ItemStack var4 = this.items[var1];
                this.items[var1] = null;
                if (this.isInputSlot(var1)) {
                    this.updateOffer();
                }

                return var4;
            } else {
                ItemStack var3 = this.items[var1].split(var2);
                if (this.items[var1].size == 0) {
                    this.items[var1] = null;
                }

                if (this.isInputSlot(var1)) {
                    this.updateOffer();
                }

                return var3;
            }
        } else {
            return null;
        }
    }

    private boolean isInputSlot(int var1) {
        return var1 == 0 || var1 == 1;
    }

    @Override
    public ItemStack removeItemQuietly(int var1) {
        if (this.items[var1] != null) {
            ItemStack var2 = this.items[var1];
            this.items[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setItem(int var1, ItemStack var2) {
        this.items[var1] = var2;
        if (var2 != null && var2.size > this.getMaxStackSize()) {
            var2.size = this.getMaxStackSize();
        }

        if (this.isInputSlot(var1)) {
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
    public boolean isValid(PlayerEntity var1) {
        return this.trader.getCustomer() == var1;
    }

    @Override
    public void onOpen(PlayerEntity var1) {
    }

    @Override
    public void onClose(PlayerEntity var1) {
    }

    @Override
    public boolean isItemAllowed(int var1, ItemStack var2) {
        return true;
    }

    @Override
    public void markDirty() {
        this.updateOffer();
    }

    public void updateOffer() {
        this.offer = null;
        ItemStack var1 = this.items[0];
        ItemStack var2 = this.items[1];
        if (var1 == null) {
            var1 = var2;
            var2 = null;
        }

        if (var1 == null) {
            this.setItem(2, null);
        } else {
            TradeOffers var3 = this.trader.getOffers(this.player);
            if (var3 != null) {
                TradeOffer var4 = var3.get(var1, var2, this.offerIndex);
                if (var4 != null && !var4.isDisabled()) {
                    this.offer = var4;
                    this.setItem(2, var4.getResult().copy());
                } else if (var2 != null) {
                    var4 = var3.get(var2, var1, this.offerIndex);
                    if (var4 != null && !var4.isDisabled()) {
                        this.offer = var4;
                        this.setItem(2, var4.getResult().copy());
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

    public void setOffer(int var1) {
        this.offerIndex = var1;
        this.updateOffer();
    }

    @Override
    public int getData(int var1) {
        return 0;
    }

    @Override
    public void setData(int var1, int var2) {
    }

    @Override
    public int getDataSize() {
        return 0;
    }

    @Override
    public void clear() {
        for (int var1 = 0; var1 < this.items.length; var1++) {
            this.items[var1] = null;
        }
    }
}

