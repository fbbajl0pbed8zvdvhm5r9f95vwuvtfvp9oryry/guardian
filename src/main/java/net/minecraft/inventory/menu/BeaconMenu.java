package net.minecraft.inventory.menu;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class BeaconMenu extends InventoryMenu {
    private final Inventory inventory;
    private final BeaconMenu.PaymentSlot paymentSlot;

    public BeaconMenu(Inventory inventory, Inventory inventory2) {
        this.inventory = inventory2;
        this.paymentSlot = new BeaconMenu.PaymentSlot(inventory2, 0, 136, 110);
        this.addSlot(this.paymentSlot);
        int i = 36;
        int j = 137;

        for (int k = 0; k < 3; k++) {
            for (int l = 0; l < 9; l++) {
                this.addSlot(new InventorySlot(inventory, l + k * 9 + 9, 36 + l * 18, 137 + k * 18));
            }
        }

        for (int m = 0; m < 9; m++) {
            this.addSlot(new InventorySlot(inventory, m, 36 + m * 18, 195));
        }
    }

    @Override
    public void addListener(InventoryMenuListener inventoryMenuListener) {
        super.addListener(inventoryMenuListener);
        inventoryMenuListener.updateData(this, this.inventory);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setData(int i, int j) {
        this.inventory.setData(i, j);
    }

    public Inventory getBeacon() {
        return this.inventory;
    }

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);
        if (playerEntity != null && !playerEntity.world.isClient) {
            ItemStack itemStack = this.paymentSlot.removeItem(this.paymentSlot.getMaxStackSize());
            if (itemStack != null) {
                playerEntity.dropItem(itemStack, false);
            }
        }
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.inventory.isValid(playerEntity);
    }

    @Nullable
    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = null;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            if (i == 0) {
                if (!this.moveItem(itemStack2, 1, 37, true)) {
                    return null;
                }

                inventorySlot.onQuickMoved(itemStack2, itemStack);
            } else if (!this.paymentSlot.hasItem() && this.paymentSlot.isItemAllowed(itemStack2) && itemStack2.size == 1) {
                if (!this.moveItem(itemStack2, 0, 1, false)) {
                    return null;
                }
            } else if (i >= 1 && i < 28) {
                if (!this.moveItem(itemStack2, 28, 37, false)) {
                    return null;
                }
            } else if (i >= 28 && i < 37) {
                if (!this.moveItem(itemStack2, 1, 28, false)) {
                    return null;
                }
            } else if (!this.moveItem(itemStack2, 1, 37, false)) {
                return null;
            }

            if (itemStack2.size == 0) {
                inventorySlot.setItem(null);
            } else {
                inventorySlot.markDirty();
            }

            if (itemStack2.size == itemStack.size) {
                return null;
            }

            inventorySlot.onItemRemoved(playerEntity, itemStack2);
        }

        return itemStack;
    }

    class PaymentSlot extends InventorySlot {
        public PaymentSlot(Inventory inventory, int i, int j, int k) {
            super(inventory, i, j, k);
        }

        @Override
        public boolean isItemAllowed(@Nullable ItemStack itemStack) {
            return itemStack == null
                ? false
                : itemStack.getItem() == Items.EMERALD
                    || itemStack.getItem() == Items.DIAMOND
                    || itemStack.getItem() == Items.GOLD_INGOT
                    || itemStack.getItem() == Items.IRON_INGOT;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }
}

