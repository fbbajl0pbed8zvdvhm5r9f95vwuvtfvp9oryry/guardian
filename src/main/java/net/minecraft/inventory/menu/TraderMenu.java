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
    private final Trader trader;
    private final TraderInventory inventory;
    private final World world;

    public TraderMenu(PlayerInventory playerInventory, Trader trader, World world) {
        this.trader = trader;
        this.world = world;
        this.inventory = new TraderInventory(playerInventory.player, trader);
        this.addSlot(new InventorySlot(this.inventory, 0, 36, 53));
        this.addSlot(new InventorySlot(this.inventory, 1, 62, 53));
        this.addSlot(new TradeResultSlot(playerInventory.player, trader, this.inventory, 2, 120, 53));

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new InventorySlot(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }

        for (int k = 0; k < 9; k++) {
            this.addSlot(new InventorySlot(playerInventory, k, 8 + k * 18, 142));
        }
    }

    public TraderInventory getTraderInventory() {
        return this.inventory;
    }

    @Override
    public void addListener(InventoryMenuListener inventoryMenuListener) {
        super.addListener(inventoryMenuListener);
    }

    @Override
    public void updateListeners() {
        super.updateListeners();
    }

    @Override
    public void onContentsChanged(Inventory inventory) {
        this.inventory.updateOffer();
        super.onContentsChanged(inventory);
    }

    public void setRecipeIndex(int i) {
        this.inventory.setOffer(i);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setData(int i, int j) {
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.trader.getCustomer() == playerEntity;
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            if (i == 2) {
                if (!this.moveItem(itemStack2, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }

                inventorySlot.onQuickMoved(itemStack2, itemStack);
            } else if (i != 0 && i != 1) {
                if (i >= 3 && i < 30) {
                    if (!this.moveItem(itemStack2, 30, 39, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (i >= 30 && i < 39 && !this.moveItem(itemStack2, 3, 30, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItem(itemStack2, 3, 39, false)) {
                return ItemStack.EMPTY;
            }

            if (itemStack2.isEmpty()) {
                inventorySlot.setItem(ItemStack.EMPTY);
            } else {
                inventorySlot.markDirty();
            }

            if (itemStack2.getSize() == itemStack.getSize()) {
                return ItemStack.EMPTY;
            }

            inventorySlot.onItemRemoved(playerEntity, itemStack2);
        }

        return itemStack;
    }

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);
        this.trader.setCustomer(null);
        super.close(playerEntity);
        if (!this.world.isClient) {
            ItemStack itemStack = this.inventory.removeItemQuietly(0);
            if (!itemStack.isEmpty()) {
                playerEntity.dropItem(itemStack, false);
            }

            itemStack = this.inventory.removeItemQuietly(1);
            if (!itemStack.isEmpty()) {
                playerEntity.dropItem(itemStack, false);
            }
        }
    }
}

