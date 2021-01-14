package net.minecraft.client.gui.screens.inventory;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class LecternScreen extends BookViewScreen implements MenuAccess<LecternMenu> {
    private final LecternMenu menu;
    private final ContainerListener listener = new ContainerListener() {
        @Override
        public void refreshContainer(AbstractContainerMenu containerToSend, NonNullList<ItemStack> itemsList) {
            LecternScreen.this.bookChanged();
        }

        /**
         * Sends the contents of an inventory slot to the client-side Container. This doesn't have to match the actual contents of that slot.
         */
        @Override
        public void slotChanged(AbstractContainerMenu containerToSend, int slotInd, ItemStack stack) {
            LecternScreen.this.bookChanged();
        }

        @Override
        public void setContainerData(AbstractContainerMenu container, int varToUpdate, int newValue) {
            if (varToUpdate == 0) {
                LecternScreen.this.pageChanged();
            }
        }
    };

    public LecternScreen(LecternMenu lecternMenu, Inventory playerInventory, Component title) {
        this.menu = lecternMenu;
    }

    public LecternMenu getMenu() {
        return this.menu;
    }

    @Override
    protected void init() {
        super.init();
        this.menu.addSlotListener(this.listener);
    }

    @Override
    public void onClose() {
        this.minecraft.player.closeContainer();
        super.onClose();
    }

    @Override
    public void removed() {
        super.removed();
        this.menu.removeSlotListener(this.listener);
    }

    @Override
    protected void createMenuControls() {
        if (this.minecraft.player.mayBuild()) {
            this.addButton(new Button(this.width / 2 - 100, 196, 98, 20, CommonComponents.GUI_DONE, button -> this.minecraft.setScreen(null)));
            this.addButton(new Button(this.width / 2 + 2, 196, 98, 20, new TranslatableComponent("lectern.take_book"), button -> this.sendButtonClick(3)));
        } else {
            super.createMenuControls();
        }
    }

    /**
     * Moves the display back one page
     */
    @Override
    protected void pageBack() {
        this.sendButtonClick(1);
    }

    /**
     * Moves the display forward one page
     */
    @Override
    protected void pageForward() {
        this.sendButtonClick(2);
    }

    /**
     * I'm not sure why this exists. The function it calls is public and does all of the work
     */
    @Override
    protected boolean forcePage(int pageNum) {
        if (pageNum != this.menu.getPage()) {
            this.sendButtonClick(100 + pageNum);
            return true;
        } else {
            return false;
        }
    }

    private void sendButtonClick(int pageData) {
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, pageData);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void bookChanged() {
        ItemStack itemStack = this.menu.getBook();
        this.setBookAccess(BookViewScreen.BookAccess.fromItem(itemStack));
    }

    private void pageChanged() {
        this.setPage(this.menu.getPage());
    }
}

