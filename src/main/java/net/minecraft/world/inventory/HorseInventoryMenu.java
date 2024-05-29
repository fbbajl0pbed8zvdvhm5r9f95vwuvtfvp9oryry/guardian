package net.minecraft.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class HorseInventoryMenu extends AbstractContainerMenu {
    private final Container horseContainer;
    private final Container armorContainer;
    private final AbstractHorse horse;
    private static final int SLOT_BODY_ARMOR = 1;
    private static final int SLOT_HORSE_INVENTORY_START = 2;

    public HorseInventoryMenu(int i, Inventory inventory, Container container, final AbstractHorse abstractHorse, int j) {
        super(null, i);
        this.horseContainer = container;
        this.armorContainer = abstractHorse.getBodyArmorAccess();
        this.horse = abstractHorse;
        int k = 3;
        container.startOpen(inventory.player);
        int l = -18;
        this.addSlot(new Slot(container, 0, 8, 18) {
            @Override
            public boolean mayPlace(ItemStack itemStack) {
                return itemStack.is(Items.SADDLE) && !this.hasItem() && abstractHorse.isSaddleable();
            }

            @Override
            public boolean isActive() {
                return abstractHorse.isSaddleable();
            }
        });
        this.addSlot(new ArmorSlot(this.armorContainer, abstractHorse, EquipmentSlot.BODY, 0, 8, 36, null) {
            @Override
            public boolean mayPlace(ItemStack itemStack) {
                return abstractHorse.isBodyArmorItem(itemStack);
            }

            @Override
            public boolean isActive() {
                return abstractHorse.canUseSlot(EquipmentSlot.BODY);
            }
        });
        if (j > 0) {
            for (int m = 0; m < 3; m++) {
                for (int n = 0; n < j; n++) {
                    this.addSlot(new Slot(container, 1 + n + m * j, 80 + n * 18, 18 + m * 18));
                }
            }
        }

        for (int o = 0; o < 3; o++) {
            for (int p = 0; p < 9; p++) {
                this.addSlot(new Slot(inventory, p + o * 9 + 9, 8 + p * 18, 102 + o * 18 + -18));
            }
        }

        for (int q = 0; q < 9; q++) {
            this.addSlot(new Slot(inventory, q, 8 + q * 18, 142));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return !this.horse.hasInventoryChanged(this.horseContainer)
            && this.horseContainer.stillValid(player)
            && this.armorContainer.stillValid(player)
            && this.horse.isAlive()
            && player.canInteractWithEntity(this.horse, 4.0);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(i);
        if (slot != null && slot.hasItem()) {
            ItemStack itemStack2 = slot.getItem();
            itemStack = itemStack2.copy();
            int j = this.horseContainer.getContainerSize() + 1;
            if (i < j) {
                if (!this.moveItemStackTo(itemStack2, j, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (this.getSlot(1).mayPlace(itemStack2) && !this.getSlot(1).hasItem()) {
                if (!this.moveItemStackTo(itemStack2, 1, 2, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (this.getSlot(0).mayPlace(itemStack2)) {
                if (!this.moveItemStackTo(itemStack2, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (j <= 1 || !this.moveItemStackTo(itemStack2, 2, j, false)) {
                int k = j;
                int l = k + 27;
                int m = l;
                int n = m + 9;
                if (i >= m && i < n) {
                    if (!this.moveItemStackTo(itemStack2, k, l, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (i >= k && i < l) {
                    if (!this.moveItemStackTo(itemStack2, m, n, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(itemStack2, m, l, false)) {
                    return ItemStack.EMPTY;
                }

                return ItemStack.EMPTY;
            }

            if (itemStack2.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }

        return itemStack;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.horseContainer.stopOpen(player);
    }
}

