package net.minecraft.world.inventory;

import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class Slot {
    private final int slot;
    public final Container container;
    public int index;
    public final int x;
    public final int y;

    public Slot(Container container, int index, int x, int y) {
        this.container = container;
        this.slot = index;
        this.x = x;
        this.y = y;
    }

    /**
     * if par2 has more items than par1, onCrafting(item,countIncrease) is called
     */
    public void onQuickCraft(ItemStack oldStack, ItemStack newStack) {
        int i = newStack.getCount() - oldStack.getCount();
        if (i > 0) {
            this.onQuickCraft(newStack, i);
        }
    }

    /**
     * the itemStack passed in is the output - ie, iron ingots, and pickaxes, not ore and wood. Typically increases an internal count then calls onCrafting(item).
     */
    protected void onQuickCraft(ItemStack stack, int amount) {
    }

    protected void onSwapCraft(int numItemsCrafted) {
    }

    /**
     * the itemStack passed in is the output - ie, iron ingots, and pickaxes, not ore and wood.
     */
    protected void checkTakeAchievements(ItemStack stack) {
    }

    public void onTake(Player player, ItemStack stack) {
        this.setChanged();
    }

    /**
     * Check if the stack is allowed to be placed in this slot, used for armor slots as well as furnace fuel.
     */
    public boolean mayPlace(ItemStack stack) {
        return true;
    }

    /**
     * Helper fnct to get the stack in the slot.
     */
    public ItemStack getItem() {
        return this.container.getItem(this.slot);
    }

    /**
     * Returns if this slot contains a stack.
     */
    public boolean hasItem() {
        return !this.getItem().isEmpty();
    }

    /**
     * Helper method to put a stack in the slot.
     */
    public void set(ItemStack stack) {
        this.container.setItem(this.slot, stack);
        this.setChanged();
    }

    /**
     * Called when the stack in a Slot changes
     */
    public void setChanged() {
        this.container.setChanged();
    }

    /**
     * Returns the maximum stack size for a given slot (usually the same as getInventoryStackLimit(), but 1 in the case of armor slots)
     */
    public int getMaxStackSize() {
        return this.container.getMaxStackSize();
    }

    public int getMaxStackSize(ItemStack stack) {
        return Math.min(this.getMaxStackSize(), stack.getMaxStackSize());
    }

    @Nullable
    public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
        return null;
    }

    /**
     * Decrease the size of the stack in slot (first int arg) by the amount of the second int arg. Returns the new stack.
     */
    public ItemStack remove(int amount) {
        return this.container.removeItem(this.slot, amount);
    }

    /**
     * Return whether this slot's stack can be taken from this slot.
     */
    public boolean mayPickup(Player player) {
        return true;
    }

    /**
     * Actualy only call when we want to render the white square effect over the slots. Return always True, except for the armor slot of the Donkey/Mule (we can't interact with the Undead and Skeleton horses)
     */
    public boolean isActive() {
        return true;
    }

    public Optional<ItemStack> tryRemove(int i, int j, Player player) {
        if (!this.mayPickup(player)) {
            return Optional.empty();
        }

        if (!this.allowModification(player) && j < this.getItem().getCount()) {
            return Optional.empty();
        }

        i = Math.min(i, j);
        ItemStack itemStack = this.remove(i);
        if (itemStack.isEmpty()) {
            return Optional.empty();
        }

        if (this.getItem().isEmpty()) {
            this.set(ItemStack.EMPTY);
        }

        return Optional.of(itemStack);
    }

    public ItemStack safeTake(int i, int j, Player player) {
        Optional<ItemStack> optional = this.tryRemove(i, j, player);
        optional.ifPresent(itemStack -> this.onTake(player, itemStack));
        return optional.orElse(ItemStack.EMPTY);
    }

    public ItemStack safeInsert(ItemStack itemStack) {
        return this.safeInsert(itemStack, itemStack.getCount());
    }

    public ItemStack safeInsert(ItemStack itemStack, int i) {
        if (!itemStack.isEmpty() && this.mayPlace(itemStack)) {
            ItemStack itemStack2 = this.getItem();
            int j = Math.min(Math.min(i, itemStack.getCount()), this.getMaxStackSize(itemStack) - itemStack2.getCount());
            if (itemStack2.isEmpty()) {
                this.set(itemStack.split(j));
            } else if (ItemStack.isSameItemSameTags(itemStack2, itemStack)) {
                itemStack.shrink(j);
                itemStack2.grow(j);
                this.set(itemStack2);
            }

            return itemStack;
        } else {
            return itemStack;
        }
    }

    public boolean allowModification(Player player) {
        return this.mayPickup(player) && this.mayPlace(this.getItem());
    }

    public int getContainerSlot() {
        return this.slot;
    }
}

