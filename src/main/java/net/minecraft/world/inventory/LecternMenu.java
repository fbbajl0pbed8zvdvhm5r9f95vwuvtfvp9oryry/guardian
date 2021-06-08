package net.minecraft.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class LecternMenu extends AbstractContainerMenu {
    private static final int DATA_COUNT = 1;
    private static final int SLOT_COUNT = 1;
    public static final int BUTTON_PREV_PAGE = 1;
    public static final int BUTTON_NEXT_PAGE = 2;
    public static final int BUTTON_TAKE_BOOK = 3;
    public static final int BUTTON_PAGE_JUMP_RANGE_START = 100;
    private final Container lectern;
    private final ContainerData lecternData;

    public LecternMenu(int i) {
        this(i, new SimpleContainer(1), new SimpleContainerData(1));
    }

    public LecternMenu(int i, Container container, ContainerData containerData) {
        super(MenuType.LECTERN, i);
        checkContainerSize(container, 1);
        checkContainerDataCount(containerData, 1);
        this.lectern = container;
        this.lecternData = containerData;
        this.addSlot(new Slot(container, 0, 0, 0) {
            /**
             * Called when the stack in a Slot changes
             */
            @Override
            public void setChanged() {
                super.setChanged();
                LecternMenu.this.slotsChanged(this.container);
            }
        });
        this.addDataSlots(containerData);
    }

    /**
     * Handles the given Button-click on the server, currently only used by enchanting. Name is for legacy.
     */
    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id >= 100) {
            int i = id - 100;
            this.setData(0, i);
            return true;
        }

        switch (id) {
            case 1:
                int k = this.lecternData.get(0);
                this.setData(0, k - 1);
                return true;
            case 2:
                int j = this.lecternData.get(0);
                this.setData(0, j + 1);
                return true;
            case 3:
                if (!player.mayBuild()) {
                    return false;
                }

                ItemStack itemStack = this.lectern.removeItemNoUpdate(0);
                this.lectern.setChanged();
                if (!player.getInventory().add(itemStack)) {
                    player.drop(itemStack, false);
                }

                return true;
            default:
                return false;
        }
    }

    @Override
    public void setData(int id, int data) {
        super.setData(id, data);
        this.broadcastChanges();
    }

    /**
     * Determines whether supplied player can use this container
     */
    @Override
    public boolean stillValid(Player player) {
        return this.lectern.stillValid(player);
    }

    public ItemStack getBook() {
        return this.lectern.getItem(0);
    }

    public int getPage() {
        return this.lecternData.get(0);
    }
}

