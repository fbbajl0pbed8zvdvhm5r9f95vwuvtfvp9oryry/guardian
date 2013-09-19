package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.inventory.slot.TradeResultSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.village.trade.Trader;
import net.minecraft.world.village.trade.TraderInventory;

public class TraderMenu extends InventoryMenu {
    private Trader trader;
    private TraderInventory inventory;
    private final World world;

    public TraderMenu(PlayerInventory var1, Trader var2, World var3) {
        this.trader = var2;
        this.world = var3;
        this.inventory = new TraderInventory(var1.player, var2);
        this.addSlot(new InventorySlot(this.inventory, 0, 36, 53));
        this.addSlot(new InventorySlot(this.inventory, 1, 62, 53));
        this.addSlot(new TradeResultSlot(var1.player, var2, this.inventory, 2, 120, 53));

        for (int var4 = 0; var4 < 3; var4++) {
            for (int var5 = 0; var5 < 9; var5++) {
                this.addSlot(new InventorySlot(var1, var5 + var4 * 9 + 9, 8 + var5 * 18, 84 + var4 * 18));
            }
        }

        for (int var6 = 0; var6 < 9; var6++) {
            this.addSlot(new InventorySlot(var1, var6, 8 + var6 * 18, 142));
        }
    }

    public TraderInventory getTraderInventory() {
        return this.inventory;
    }

    @Override
    public void addListener(InventoryMenuListener var1) {
        super.addListener(var1);
    }

    @Override
    public void updateListeners() {
        super.updateListeners();
    }

    @Override
    public void onContentsChanged(Inventory var1) {
        this.inventory.updateOffer();
        super.onContentsChanged(var1);
    }

    public void setRecipeIndex(int var1) {
        this.inventory.setOffer(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setData(int var1, int var2) {
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.trader.getCustomer() == var1;
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity var1, int var2) {
        ItemStack var3 = null;
        InventorySlot var4 = (InventorySlot)this.slots.get(var2);
        if (var4 != null && var4.hasItem()) {
            ItemStack var5 = var4.getItem();
            var3 = var5.copy();
            if (var2 == 2) {
                if (!this.moveItem(var5, 3, 39, true)) {
                    return null;
                }

                var4.onQuickMoved(var5, var3);
            } else if (var2 != 0 && var2 != 1) {
                if (var2 >= 3 && var2 < 30) {
                    if (!this.moveItem(var5, 30, 39, false)) {
                        return null;
                    }
                } else if (var2 >= 30 && var2 < 39 && !this.moveItem(var5, 3, 30, false)) {
                    return null;
                }
            } else if (!this.moveItem(var5, 3, 39, false)) {
                return null;
            }

            if (var5.size == 0) {
                var4.setItem(null);
            } else {
                var4.markDirty();
            }

            if (var5.size == var3.size) {
                return null;
            }

            var4.onItemRemoved(var1, var5);
        }

        return var3;
    }

    @Override
    public void close(PlayerEntity var1) {
        super.close(var1);
        this.trader.setCustomer(null);
        super.close(var1);
        if (!this.world.isMultiplayer) {
            ItemStack var2 = this.inventory.removeItemQuietly(0);
            if (var2 != null) {
                var1.dropItem(var2, false);
            }

            var2 = this.inventory.removeItemQuietly(1);
            if (var2 != null) {
                var1.dropItem(var2, false);
            }
        }
    }
}

