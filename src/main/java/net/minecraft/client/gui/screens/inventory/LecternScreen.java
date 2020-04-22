package net.minecraft.client.gui.screens.inventory;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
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
        public void refreshContainer(AbstractContainerMenu abstractContainerMenu, NonNullList<ItemStack> nonNullList) {
            LecternScreen.this.bookChanged();
        }

        public void slotChanged(AbstractContainerMenu abstractContainerMenu, int i, ItemStack itemStack) {
            LecternScreen.this.bookChanged();
        }

        public void setContainerData(AbstractContainerMenu abstractContainerMenu, int i, int j) {
            if (i == 0) {
                LecternScreen.this.pageChanged();
            }

        }
    };

    public LecternScreen(LecternMenu lecternMenu, Inventory inventory, Component component) {
        this.menu = lecternMenu;
    }

    public LecternMenu getMenu() {
        return this.menu;
    }

    protected void init() {
        super.init();
        this.menu.addSlotListener(this.listener);
    }

    public void onClose() {
        this.minecraft.player.closeContainer();
        super.onClose();
    }

    public void removed() {
        super.removed();
        this.menu.removeSlotListener(this.listener);
    }

    protected void createMenuControls() {
        if (this.minecraft.player.mayBuild()) {
            this.addButton(new Button(this.width / 2 - 100, 196, 98, 20, CommonComponents.GUI_DONE, (button) -> {
                this.minecraft.setScreen((Screen)null);
            }));
            this.addButton(new Button(this.width / 2 + 2, 196, 98, 20, new TranslatableComponent("lectern.take_book"), (button) -> {
                this.sendButtonClick(3);
            }));
        } else {
            super.createMenuControls();
        }

    }

    protected void pageBack() {
        this.sendButtonClick(1);
    }

    protected void pageForward() {
        this.sendButtonClick(2);
    }

    protected boolean forcePage(int i) {
        if (i != this.menu.getPage()) {
            this.sendButtonClick(100 + i);
            return true;
        } else {
            return false;
        }
    }

    private void sendButtonClick(int i) {
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, i);
    }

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

