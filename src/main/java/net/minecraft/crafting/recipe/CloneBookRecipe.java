package net.minecraft.crafting.recipe;

import javax.annotation.Nullable;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class CloneBookRecipe implements Recipe {
    @Override
    public boolean matches(CraftingInventory craftingInventory, World world) {
        int i = 0;
        ItemStack itemStack = null;

        for (int j = 0; j < craftingInventory.getSize(); j++) {
            ItemStack itemStack2 = craftingInventory.getItem(j);
            if (itemStack2 != null) {
                if (itemStack2.getItem() == Items.WRITTEN_BOOK) {
                    if (itemStack != null) {
                        return false;
                    }

                    itemStack = itemStack2;
                } else {
                    if (itemStack2.getItem() != Items.WRITABLE_BOOK) {
                        return false;
                    }

                    i++;
                }
            }
        }

        return itemStack != null && i > 0;
    }

    @Nullable
    @Override
    public ItemStack getResult(CraftingInventory craftingInventory) {
        int i = 0;
        ItemStack itemStack = null;

        for (int j = 0; j < craftingInventory.getSize(); j++) {
            ItemStack itemStack2 = craftingInventory.getItem(j);
            if (itemStack2 != null) {
                if (itemStack2.getItem() == Items.WRITTEN_BOOK) {
                    if (itemStack != null) {
                        return null;
                    }

                    itemStack = itemStack2;
                } else {
                    if (itemStack2.getItem() != Items.WRITABLE_BOOK) {
                        return null;
                    }

                    i++;
                }
            }
        }

        if (itemStack != null && i >= 1 && WrittenBookItem.getGeneration(itemStack) < 2) {
            ItemStack itemStack3 = new ItemStack(Items.WRITTEN_BOOK, i);
            itemStack3.setNbt((NbtCompound)itemStack.getNbt().copy());
            itemStack3.getNbt().putInt("generation", WrittenBookItem.getGeneration(itemStack) + 1);
            if (itemStack.hasCustomHoverName()) {
                itemStack3.setHoverName(itemStack.getHoverName());
            }

            return itemStack3;
        } else {
            return null;
        }
    }

    @Override
    public int size() {
        return 9;
    }

    @Nullable
    @Override
    public ItemStack getResult() {
        return null;
    }

    @Override
    public ItemStack[] getRemainder(CraftingInventory craftingInventory) {
        ItemStack[] itemStacks = new ItemStack[craftingInventory.getSize()];

        for (int i = 0; i < itemStacks.length; i++) {
            ItemStack itemStack = craftingInventory.getItem(i);
            if (itemStack != null && itemStack.getItem() instanceof WrittenBookItem) {
                itemStacks[i] = itemStack.copy();
                itemStacks[i].size = 1;
                break;
            }
        }

        return itemStacks;
    }
}

