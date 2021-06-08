package net.minecraft.world.inventory;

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
        super(null, i);
        this.horseContainer = container;
        this.horse = abstractHorse;
        int j = 3;
        container.startOpen(inventory.player);
        int k = -18;
        this.addSlot(
            new Slot(container, 0, 8, 18) {
                /**
                 * Check if the stack is allowed to be placed in this slot, used for armor slots as well as furnace fuel.
                 */
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return stack.is(Items.SADDLE) && !this.hasItem() && abstractHorse.isSaddleable();
                }

                /**
                 * Actualy only call when we want to render the white square effect over the slots. Return always True, except for the armor slot of the Donkey/Mule (we can't interact with the Undead and Skeleton horses)
                 */
                @Override
                public boolean isActive() {
                    return abstractHorse.isSaddleable();
                }
            }
        );
        this.addSlot(
            new Slot(container, 1, 8, 36) {
                /**
                 * Check if the stack is allowed to be placed in this slot, used for armor slots as well as furnace fuel.
                 */
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return abstractHorse.isArmor(stack);
                }

                /**
                 * Actualy only call when we want to render the white square effect over the slots. Return always True, except for the armor slot of the Donkey/Mule (we can't interact with the Undead and Skeleton horses)
                 */
                @Override
                public boolean isActive() {
                    return abstractHorse.canWearArmor();
                }

                /**
                 * Returns the maximum stack size for a given slot (usually the same as getInventoryStackLimit(), but 1 in the case of armor slots)
                 */
                @Override
                public int getMaxStackSize() {
                    return 1;
                }
            }
        );
        if (this.hasChest(abstractHorse)) {
            for (int l = 0; l < 3; l++) {
                for (int m = 0; m < ((AbstractChestedHorse)abstractHorse).getInventoryColumns(); m++) {
                    this.addSlot(new Slot(container, 2 + m + l * ((AbstractChestedHorse)abstractHorse).getInventoryColumns(), 80 + m * 18, 18 + l * 18));
                }
            }
        }

        for (int n = 0; n < 3; n++) {
            for (int o = 0; o < 9; o++) {
                this.addSlot(new Slot(inventory, o + n * 9 + 9, 8 + o * 18, 102 + n * 18 + -18));
            }
        }

        for (int p = 0; p < 9; p++) {
            this.addSlot(new Slot(inventory, p, 8 + p * 18, 142));
        }
    }

    /**
     * Determines whether supplied player can use this container
     */
    @Override
    public boolean stillValid(Player player) {
        return !this.horse.hasInventoryChanged(this.horseContainer)
            && this.horseContainer.stillValid(player)
            && this.horse.isAlive()
            && this.horse.distanceTo(player) < 8.0F;
    }

    private boolean hasChest(AbstractHorse abstractHorse) {
        return abstractHorse instanceof AbstractChestedHorse && ((AbstractChestedHorse)abstractHorse).hasChest();
    }

    /**
     * Handle when the stack in slot {@code index} is shift-clicked. Normally this moves the stack between the player inventory and the other inventory(s).
     */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack itemStack2 = slot.getItem();
            itemStack = itemStack2.copy();
            int i = this.horseContainer.getContainerSize();
            if (index < i) {
                if (!this.moveItemStackTo(itemStack2, i, this.slots.size(), true)) {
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
            } else if (i <= 2 || !this.moveItemStackTo(itemStack2, 2, i, false)) {
                int j = i;
                int k = j + 27;
                int l = k;
                int m = l + 9;
                if (index >= l && index < m) {
                    if (!this.moveItemStackTo(itemStack2, j, k, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (index >= j && index < k) {
                    if (!this.moveItemStackTo(itemStack2, l, m, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(itemStack2, l, k, false)) {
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

    /**
     * Called when the container is closed.
     */
    @Override
    public void removed(Player player) {
        super.removed(player);
        this.horseContainer.stopOpen(player);
    }
}

