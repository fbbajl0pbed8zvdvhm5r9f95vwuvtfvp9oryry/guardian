package net.minecraft.world.ticks;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface ContainerSingleItem extends Container {
    ItemStack getTheItem();

    ItemStack splitTheItem(int var1);

    void setTheItem(ItemStack var1);

    BlockEntity getContainerBlockEntity();

    default ItemStack removeTheItem() {
        return this.splitTheItem(this.getMaxStackSize());
    }

    default int getContainerSize() {
        return 1;
    }

    default boolean isEmpty() {
        return this.getTheItem().isEmpty();
    }

    default void clearContent() {
        this.removeTheItem();
    }

    default ItemStack removeItemNoUpdate(int i) {
        return this.removeItem(i, this.getMaxStackSize());
    }

    default ItemStack getItem(int i) {
        return i == 0 ? this.getTheItem() : ItemStack.EMPTY;
    }

    default ItemStack removeItem(int i, int j) {
        return i != 0 ? ItemStack.EMPTY : this.splitTheItem(j);
    }

    default void setItem(int i, ItemStack itemStack) {
        if (i == 0) {
            this.setTheItem(itemStack);
        }

    }

    default boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this.getContainerBlockEntity(), player);
    }
}

