package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.entity.mob.player.PlayerInventory;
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
    public ItemStack quickMoveItem(int var1) {
        ItemStack var2 = null;
        InventorySlot var3 = (InventorySlot)this.slots.get(var1);
        if (var3 != null && var3.hasItem()) {
            ItemStack var4 = var3.getItem();
            var2 = var4.copy();
            if (var1 == 2) {
                if (!this.moveItem(var4, 3, 39, true)) {
                    return null;
                }

                var3.onQuickMoved(var4, var2);
            } else if (var1 != 0 && var1 != 1) {
                if (var1 >= 3 && var1 < 30) {
                    if (!this.moveItem(var4, 30, 39, false)) {
                        return null;
                    }
                } else if (var1 >= 30 && var1 < 39 && !this.moveItem(var4, 3, 30, false)) {
                    return null;
                }
            } else if (!this.moveItem(var4, 3, 39, false)) {
                return null;
            }

            if (var4.size == 0) {
                var3.setItem(null);
            } else {
                var3.markDirty();
            }

            if (var4.size == var2.size) {
                return null;
            }

            var3.onItemRemoved(var4);
        }

        return var2;
    }

    @Override
    public void close(PlayerEntity var1) {
        super.close(var1);
        this.trader.setCustomer(null);
        super.close(var1);
        if (!this.world.isMultiplayer) {
            ItemStack var2 = this.inventory.removeItemQuietly(0);
            if (var2 != null) {
                var1.dropItem(var2);
            }

            var2 = this.inventory.removeItemQuietly(1);
            if (var2 != null) {
                var1.dropItem(var2);
            }
        }
    }
}

