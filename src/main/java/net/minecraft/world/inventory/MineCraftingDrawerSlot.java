package net.minecraft.world.inventory;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WorldModifiers;

public class MineCraftingDrawerSlot extends Slot {
    final MineCraftingMenu menu;

    public MineCraftingDrawerSlot(Container container, int i, int j, int k, MineCraftingMenu mineCraftingMenu) {
        super(container, i, j, k);
        this.menu = mineCraftingMenu;
    }

    @Override
    public boolean mayPlace(ItemStack itemStack) {
        return true;
    }

    @Override
    public boolean mayPickup(Player player) {
        boolean bl = this.couldBeAddedToMine();
        if (!bl) {
            this.menu.setCarried(ItemStack.EMPTY);
        }

        return super.mayPickup(player) && bl;
    }

    public boolean couldBeAddedToMine() {
        if (this.getItem().isEmpty()) {
            return true;
        }

        WorldModifiers worldModifiers = this.getItem().get(DataComponents.WORLD_MODIFIERS);
        return worldModifiers == null
            ? false
            : this.menu.getCraftingEffects().allMatch(worldEffect -> worldEffect.isValidWith(worldModifiers.effects()))
                && this.menu.getCraftingEffects().noneMatch(worldEffect -> worldModifiers.effects().contains(worldEffect));
    }

    @Override
    public void onTake(Player player, ItemStack itemStack) {
        this.set(itemStack.copyWithCount(1));
    }

    @Override
    public void setByPlayer(ItemStack itemStack, ItemStack itemStack2) {
        if (!itemStack2.isEmpty()) {
            this.set(itemStack2.copyWithCount(1));
        }
    }

    @Override
    public boolean isActive() {
        return super.isActive() && (!this.menu.isBossMine() || this.menu.isMineCompleted());
    }
}

