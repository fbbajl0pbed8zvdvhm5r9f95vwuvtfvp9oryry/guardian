package net.minecraft.world.inventory;

import java.util.Optional;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class NonInteractiveResultSlot extends Slot {
    public NonInteractiveResultSlot(Container container, int i, int j, int k) {
        super(container, i, j, k);
    }

    public void onQuickCraft(ItemStack itemStack, ItemStack itemStack2) {
    }

    public boolean mayPickup(Player player) {
        return false;
    }

    public Optional<ItemStack> tryRemove(int i, int j, Player player) {
        return Optional.empty();
    }

    public ItemStack safeTake(int i, int j, Player player) {
        return ItemStack.EMPTY;
    }

    public ItemStack safeInsert(ItemStack itemStack) {
        return ItemStack.EMPTY;
    }

    public ItemStack safeInsert(ItemStack itemStack, int i) {
        return ItemStack.EMPTY;
    }

    public boolean allowModification(Player player) {
        return false;
    }

    public boolean mayPlace(ItemStack itemStack) {
        return false;
    }

    public ItemStack remove(int i) {
        return ItemStack.EMPTY;
    }

    public void onTake(Player player, ItemStack itemStack) {
    }

    public boolean isHighlightable() {
        return false;
    }
}

