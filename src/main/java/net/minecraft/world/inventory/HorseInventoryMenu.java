package net.minecraft.world.inventory;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.Container;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class HorseInventoryMenu extends AbstractContainerMenu {
    private final Container horseContainer;
    private final AbstractHorse horse;

    public HorseInventoryMenu(int i, Inventory inventory, Container container, final AbstractHorse abstractHorse) {
        super((MenuType)null, i);
        this.horseContainer = container;
        this.horse = abstractHorse;
        int j = true;
        container.startOpen(inventory.player);
        int k = true;
        this.addSlot(new Slot(container, 0, 8, 18) {
            public boolean mayPlace(ItemStack itemStack) {
                return itemStack.is(Items.SADDLE) && !this.hasItem() && abstractHorse.isSaddleable();
            }

            @Environment(EnvType.CLIENT)
            public boolean isActive() {
                return abstractHorse.isSaddleable();
            }
        });
        this.addSlot(new Slot(container, 1, 8, 36) {
            public boolean mayPlace(ItemStack itemStack) {
                return abstractHorse.isArmor(itemStack);
            }

            @Environment(EnvType.CLIENT)
            public boolean isActive() {
                return abstractHorse.canWearArmor();
            }

            public int getMaxStackSize() {
                return 1;
            }
        });
        int p;
        int o;
        if (this.hasChest(abstractHorse)) {
            for(p = 0; p < 3; ++p) {
                for(o = 0; o < ((AbstractChestedHorse)abstractHorse).getInventoryColumns(); ++o) {
                    this.addSlot(new Slot(container, 2 + o + p * ((AbstractChestedHorse)abstractHorse).getInventoryColumns(), 80 + o * 18, 18 + p * 18));
                }
            }
        }

        for(p = 0; p < 3; ++p) {
            for(o = 0; o < 9; ++o) {
                this.addSlot(new Slot(inventory, o + p * 9 + 9, 8 + o * 18, 102 + p * 18 + -18));
            }
        }

        for(p = 0; p < 9; ++p) {
            this.addSlot(new Slot(inventory, p, 8 + p * 18, 142));
        }

    }

    public boolean stillValid(Player player) {
        return !this.horse.hasInventoryChanged(this.horseContainer) && this.horseContainer.stillValid(player) && this.horse.isAlive() && this.horse.distanceTo(player) < 8.0F;
    }

    private boolean hasChest(AbstractHorse abstractHorse) {
        return abstractHorse instanceof AbstractChestedHorse && ((AbstractChestedHorse)abstractHorse).hasChest();
    }

    public ItemStack quickMoveStack(Player player, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = (Slot)this.slots.get(i);
        if (slot != null && slot.hasItem()) {
            ItemStack itemStack2 = slot.getItem();
            itemStack = itemStack2.copy();
            int j = this.horseContainer.getContainerSize();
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
            } else if (j <= 2 || !this.moveItemStackTo(itemStack2, 2, j, false)) {
                int l = j + 27;
                int n = l + 9;
                if (i >= l && i < n) {
                    if (!this.moveItemStackTo(itemStack2, j, l, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (i >= j && i < l) {
                    if (!this.moveItemStackTo(itemStack2, l, n, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(itemStack2, l, l, false)) {
                    return ItemStack.EMPTY;
                }

                return ItemStack.EMPTY;
            }

            if (itemStack2.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }

        return itemStack;
    }

    public void removed(Player player) {
        super.removed(player);
        this.horseContainer.stopOpen(player);
    }
}

