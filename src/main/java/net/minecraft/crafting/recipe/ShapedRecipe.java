package net.minecraft.crafting.recipe;

import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;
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

        for (int k = 0; k < this.ingredients.length; k++) {
            if (this.ingredients[k] == null) {
                this.ingredients[k] = ItemStack.EMPTY;
            }
        }

        this.result = itemStack;
    }

    @Override
    public ItemStack getResult() {
        return this.result;
    }

    @Override
    public DefaultedList<ItemStack> getRemainder(CraftingInventory craftingInventory) {
        DefaultedList<ItemStack> defaultedList = DefaultedList.of(craftingInventory.getSize(), ItemStack.EMPTY);

        for (int i = 0; i < defaultedList.size(); i++) {
            ItemStack itemStack = craftingInventory.getItem(i);
            if (itemStack.getItem().hasRecipeRemainder()) {
                defaultedList.set(i, new ItemStack(itemStack.getItem().getRecipeRemainder()));
            }
        }

        return defaultedList;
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
                ItemStack itemStack = ItemStack.EMPTY;
                if (m >= 0 && n >= 0 && m < this.width && n < this.height) {
                    if (bl) {
                        itemStack = this.ingredients[this.width - m - 1 + n * this.width];
                    } else {
                        itemStack = this.ingredients[m + n * this.width];
                    }
                }

                ItemStack itemStack2 = craftingInventory.getItem(k, l);
                if (!itemStack2.isEmpty() || !itemStack.isEmpty()) {
                    if (itemStack2.isEmpty() != itemStack.isEmpty()) {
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
                if (!itemStack2.isEmpty() && itemStack2.hasNbt()) {
                    itemStack.setNbt(itemStack2.getNbt().copy());
                }
            }
        }

        return itemStack;
    }

    @Override
    public int size() {
        return this.width * this.height;
    }
}

