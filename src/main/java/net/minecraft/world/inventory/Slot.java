package net.minecraft.world.inventory;

import com.mojang.datafixers.util.Pair;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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

    public ItemStack onTake(Player player, ItemStack stack) {
        this.setChanged();
        return stack;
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
        return this.getMaxStackSize();
    }

    @Nullable
    @Environment(EnvType.CLIENT)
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
    @Environment(EnvType.CLIENT)
    public boolean isActive() {
        return true;
    }
}

