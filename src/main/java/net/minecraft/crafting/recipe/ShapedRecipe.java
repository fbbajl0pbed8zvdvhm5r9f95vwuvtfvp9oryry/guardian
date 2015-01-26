package net.minecraft.crafting.recipe;

import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class ShapedRecipe implements Recipe {
    private final int width;
    private final int height;
    private final ItemStack[] ingredients;
    private final ItemStack result;
    private boolean copyNbt;

    public ShapedRecipe(int i, int j, ItemStack[] itemStacks, ItemStack itemStack) {
        this.width = i;
        this.height = j;
        this.ingredients = itemStacks;
        this.result = itemStack;
    }

    @Override
    public ItemStack getResult() {
        return this.result;
    }

    @Override
    public ItemStack[] getRemainder(CraftingInventory craftingInventory) {
        ItemStack[] itemStacks = new ItemStack[craftingInventory.getSize()];

        for (int i = 0; i < itemStacks.length; i++) {
            ItemStack itemStack = craftingInventory.getItem(i);
            if (itemStack != null && itemStack.getItem().hasRecipeRemainder()) {
                itemStacks[i] = new ItemStack(itemStack.getItem().getRecipeRemainder());
            }
        }

        return itemStacks;
    }

    @Override
    public boolean matches(CraftingInventory craftingInventory, World world) {
        for (int i = 0; i <= 3 - this.width; i++) {
            for (int j = 0; j <= 3 - this.height; j++) {
                if (this.matches(craftingInventory, i, j, true)) {
                    return true;
                }

                if (this.matches(craftingInventory, i, j, false)) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean matches(CraftingInventory craftingInventory, int i, int j, boolean bl) {
        for (int k = 0; k < 3; k++) {
            for (int l = 0; l < 3; l++) {
                int m = k - i;
                int n = l - j;
                ItemStack itemStack = null;
                if (m >= 0 && n >= 0 && m < this.width && n < this.height) {
                    if (bl) {
                        itemStack = this.ingredients[this.width - m - 1 + n * this.width];
                    } else {
                        itemStack = this.ingredients[m + n * this.width];
                    }
                }

                ItemStack itemStack2 = craftingInventory.getItem(k, l);
                if (itemStack2 != null || itemStack != null) {
                    if (itemStack2 == null && itemStack != null || itemStack2 != null && itemStack == null) {
                        return false;
                    }

                    if (itemStack.getItem() != itemStack2.getItem()) {
                        return false;
                    }

                    if (itemStack.getMetadata() != 32767 && itemStack.getMetadata() != itemStack2.getMetadata()) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    @Override
    public ItemStack getResult(CraftingInventory craftingInventory) {
        ItemStack itemStack = this.getResult().copy();
        if (this.copyNbt) {
            for (int i = 0; i < craftingInventory.getSize(); i++) {
                ItemStack itemStack2 = craftingInventory.getItem(i);
                if (itemStack2 != null && itemStack2.hasNbt()) {
                    itemStack.setNbt((NbtCompound)itemStack2.getNbt().copy());
                }
            }
        }

        return itemStack;
    }

    @Override
    public int size() {
        return this.width * this.height;
    }

    public ShapedRecipe setCopyNbt() {
        this.copyNbt = true;
        return this;
    }
}

