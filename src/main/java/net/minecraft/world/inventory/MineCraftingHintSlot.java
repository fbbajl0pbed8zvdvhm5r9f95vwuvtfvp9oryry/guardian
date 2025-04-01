package net.minecraft.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class MineCraftingHintSlot extends Slot {
    final MineCraftingMenu menu;

    public MineCraftingHintSlot(Container container, int i, int j, int k, MineCraftingMenu mineCraftingMenu) {
        super(container, i, j, k);
        this.menu = mineCraftingMenu;
    }

    @Override
    public boolean mayPickup(Player player) {
        return false;
    }

    @Override
    public boolean mayPlace(ItemStack itemStack) {
        return false;
    }

    @Override
    public boolean isActive() {
        return super.isActive() && !this.getItem().isEmpty() && (!this.menu.isBossMine() || this.menu.isMineCompleted());
    }
}

