package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.mob.passive.animal.ChestedHorseEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.unmapped.C_43668050;

public class HorseMenu extends InventoryMenu {
    private final Inventory inventory;
    private final HorseBaseEntity horse;

    public HorseMenu(int i, PlayerInventory playerInventory, Inventory inventory, final HorseBaseEntity horseBaseEntity) {
        super(i);
        this.inventory = inventory;
        this.horse = horseBaseEntity;
        int j = 3;
        inventory.onOpen(playerInventory.player);
        int k = -18;
        this.addSlot(new InventorySlot(inventory, 0, 8, 18) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return itemStack.getItem() == Items.SADDLE && !this.hasItem() && horseBaseEntity.shouldAmbientStand();
            }

            @Environment(EnvType.CLIENT)
            @Override
            public boolean isActive() {
                return horseBaseEntity.shouldAmbientStand();
            }
        });
        this.addSlot(new InventorySlot(inventory, 1, 8, 36) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return horseBaseEntity.isHorseArmor(itemStack);
            }

            @Environment(EnvType.CLIENT)
            @Override
            public boolean isActive() {
                return horseBaseEntity.hasArmorSlot();
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        if (horseBaseEntity instanceof ChestedHorseEntity && ((ChestedHorseEntity)horseBaseEntity).hasChest()) {
            for (int l = 0; l < 3; l++) {
                for (int m = 0; m < ((ChestedHorseEntity)horseBaseEntity).getInventoryColumns(); m++) {
                    this.addSlot(
                        new InventorySlot(inventory, 2 + m + l * ((ChestedHorseEntity)horseBaseEntity).getInventoryColumns(), 80 + m * 18, 18 + l * 18)
                    );
                }
            }
        }

        for (int n = 0; n < 3; n++) {
            for (int o = 0; o < 9; o++) {
                this.addSlot(new InventorySlot(playerInventory, o + n * 9 + 9, 8 + o * 18, 102 + n * 18 + -18));
            }
        }

        for (int p = 0; p < 9; p++) {
            this.addSlot(new InventorySlot(playerInventory, p, 8 + p * 18, 142));
        }
    }

    @Override
    public C_43668050<HorseMenu> m_20734866() {
        throw new UnsupportedOperationException("This menu can't be created in normal way");
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.inventory.isValid(playerEntity) && this.horse.isAlive() && this.horse.distanceTo(playerEntity) < 8.0F;
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            if (i < this.inventory.getSize()) {
                if (!this.moveItem(itemStack2, this.inventory.getSize(), this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (this.getSlot(1).isItemAllowed(itemStack2) && !this.getSlot(1).hasItem()) {
                if (!this.moveItem(itemStack2, 1, 2, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (this.getSlot(0).isItemAllowed(itemStack2)) {
                if (!this.moveItem(itemStack2, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (this.inventory.getSize() <= 2 || !this.moveItem(itemStack2, 2, this.inventory.getSize(), false)) {
                return ItemStack.EMPTY;
            }

            if (itemStack2.isEmpty()) {
                inventorySlot.setItem(ItemStack.EMPTY);
            } else {
                inventorySlot.markDirty();
            }
        }

        return itemStack;
    }

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);
        this.inventory.onClose(playerEntity);
    }
}

