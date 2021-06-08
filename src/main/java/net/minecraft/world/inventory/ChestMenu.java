package net.minecraft.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ChestMenu extends AbstractContainerMenu {
    private static final int SLOTS_PER_ROW = 9;
    private final Container container;
    private final int containerRows;

    private ChestMenu(MenuType<?> menuType, int i, Inventory inventory, int j) {
        this(menuType, i, inventory, new SimpleContainer(9 * j), j);
    }

    public static ChestMenu oneRow(int id, Inventory player) {
        return new ChestMenu(MenuType.GENERIC_9x1, id, player, 1);
    }

    public static ChestMenu twoRows(int id, Inventory player) {
        return new ChestMenu(MenuType.GENERIC_9x2, id, player, 2);
    }

    public static ChestMenu threeRows(int id, Inventory player) {
        return new ChestMenu(MenuType.GENERIC_9x3, id, player, 3);
    }

    public static ChestMenu fourRows(int id, Inventory player) {
        return new ChestMenu(MenuType.GENERIC_9x4, id, player, 4);
    }

    public static ChestMenu fiveRows(int id, Inventory player) {
        return new ChestMenu(MenuType.GENERIC_9x5, id, player, 5);
    }

    public static ChestMenu sixRows(int id, Inventory player) {
        return new ChestMenu(MenuType.GENERIC_9x6, id, player, 6);
    }

    public static ChestMenu threeRows(int id, Inventory player, Container blockEntity) {
        return new ChestMenu(MenuType.GENERIC_9x3, id, player, blockEntity, 3);
    }

    public static ChestMenu sixRows(int id, Inventory player, Container blockEntity) {
        return new ChestMenu(MenuType.GENERIC_9x6, id, player, blockEntity, 6);
    }

    public ChestMenu(MenuType<?> menuType, int i, Inventory inventory, Container container, int j) {
        super(menuType, i);
        checkContainerSize(container, j * 9);
        this.container = container;
        this.containerRows = j;
        container.startOpen(inventory.player);
        int k = (this.containerRows - 4) * 18;

        for (int l = 0; l < this.containerRows; l++) {
            for (int m = 0; m < 9; m++) {
                this.addSlot(new Slot(container, m + l * 9, 8 + m * 18, 18 + l * 18));
            }
        }

        for (int n = 0; n < 3; n++) {
            for (int o = 0; o < 9; o++) {
                this.addSlot(new Slot(inventory, o + n * 9 + 9, 8 + o * 18, 103 + n * 18 + k));
            }
        }

        for (int p = 0; p < 9; p++) {
            this.addSlot(new Slot(inventory, p, 8 + p * 18, 161 + k));
        }
    }

    /**
     * Determines whether supplied player can use this container
     */
    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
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
            if (index < this.containerRows * 9) {
                if (!this.moveItemStackTo(itemStack2, this.containerRows * 9, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(itemStack2, 0, this.containerRows * 9, false)) {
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
        this.container.stopOpen(player);
    }

    /**
     * Gets the inventory associated with this chest container.
     * 
     * @see #field_75155_e
     */
    public Container getContainer() {
        return this.container;
    }

    public int getRowCount() {
        return this.containerRows;
    }
}

