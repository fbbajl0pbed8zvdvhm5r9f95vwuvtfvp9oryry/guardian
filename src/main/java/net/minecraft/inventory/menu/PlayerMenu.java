package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.ResultInventory;
import net.minecraft.inventory.slot.CraftingResultSlot;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class PlayerMenu extends InventoryMenu {
    public CraftingInventory craftingInventory = new CraftingInventory(this, 2, 2);
    public Inventory resultInventory = new ResultInventory();
    public boolean active;
    private final PlayerEntity player;

    public PlayerMenu(PlayerInventory playerInventory, boolean bl, PlayerEntity playerEntity) {
        this.active = bl;
        this.player = playerEntity;
        this.addSlot(new CraftingResultSlot(playerInventory.player, this.craftingInventory, this.resultInventory, 0, 144, 36));

        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                this.addSlot(new InventorySlot(this.craftingInventory, j + i * 2, 88 + j * 18, 26 + i * 18));
            }
        }

        for (int k = 0; k < 4; k++) {
            final int l = k;
            this.addSlot(new InventorySlot(playerInventory, playerInventory.getSize() - 1 - k, 8, 8 + k * 18) {
                @Override
                public int getMaxStackSize() {
                    return 1;
                }

                @Override
                public boolean isItemAllowed(ItemStack itemStack) {
                    if (itemStack == null) {
                        return false;
                    } else if (itemStack.getItem() instanceof ArmorItem) {
                        return ((ArmorItem)itemStack.getItem()).slot == l;
                    } else {
                        return itemStack.getItem() != Item.byBlock(Blocks.PUMPKIN) && itemStack.getItem() != Items.SKULL ? false : l == 0;
                    }
                }

                @Environment(EnvType.CLIENT)
                @Override
                public String getTexture() {
                    return ArmorItem.EMPTY_SLOTS[l];
                }
            });
        }

        for (int m = 0; m < 3; m++) {
            for (int n = 0; n < 9; n++) {
                this.addSlot(new InventorySlot(playerInventory, n + (m + 1) * 9, 8 + n * 18, 84 + m * 18));
            }
        }

        for (int o = 0; o < 9; o++) {
            this.addSlot(new InventorySlot(playerInventory, o, 8 + o * 18, 142));
        }

        this.onContentsChanged(this.craftingInventory);
    }

    @Override
    public void onContentsChanged(Inventory inventory) {
        this.resultInventory.setItem(0, CraftingManager.getInstance().getResult(this.craftingInventory, this.player.world));
    }

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);

        for (int i = 0; i < 4; i++) {
            ItemStack itemStack = this.craftingInventory.removeItemQuietly(i);
            if (itemStack != null) {
                playerEntity.dropItem(itemStack, false);
            }
        }

        this.resultInventory.setItem(0, null);
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return true;
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = null;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            if (i == 0) {
                if (!this.moveItem(itemStack2, 9, 45, true)) {
                    return null;
                }

                inventorySlot.onQuickMoved(itemStack2, itemStack);
            } else if (i >= 1 && i < 5) {
                if (!this.moveItem(itemStack2, 9, 45, false)) {
                    return null;
                }
            } else if (i >= 5 && i < 9) {
                if (!this.moveItem(itemStack2, 9, 45, false)) {
                    return null;
                }
            } else if (itemStack.getItem() instanceof ArmorItem && !this.slots.get(5 + ((ArmorItem)itemStack.getItem()).slot).hasItem()) {
                int j = 5 + ((ArmorItem)itemStack.getItem()).slot;
                if (!this.moveItem(itemStack2, j, j + 1, false)) {
                    return null;
                }
            } else if (i >= 9 && i < 36) {
                if (!this.moveItem(itemStack2, 36, 45, false)) {
                    return null;
                }
            } else if (i >= 36 && i < 45) {
                if (!this.moveItem(itemStack2, 9, 36, false)) {
                    return null;
                }
            } else if (!this.moveItem(itemStack2, 9, 45, false)) {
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

    @Override
    public boolean canRemoveForPickupAll(ItemStack itemStack, InventorySlot inventorySlot) {
        return inventorySlot.inventory != this.resultInventory && super.canRemoveForPickupAll(itemStack, inventorySlot);
    }
}

