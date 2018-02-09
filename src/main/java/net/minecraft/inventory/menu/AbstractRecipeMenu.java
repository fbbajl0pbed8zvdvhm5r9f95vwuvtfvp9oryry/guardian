package net.minecraft.inventory.menu;

import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.item.StackedContents;

public abstract class AbstractRecipeMenu extends InventoryMenu {
    public abstract void populateRecipeFinder(StackedContents stackedContents);

    public abstract void clearCraftingSlots();

    public abstract boolean matches(Recipe recipe);

    public abstract int getCraftingResultSlotIndex();

    public abstract int getCraftingWidth();

    public abstract int getCraftingHeight();
}

