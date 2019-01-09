package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.item.StackedContents;

public abstract class AbstractRecipeMenu<T extends AbstractRecipeMenu<T>> extends InventoryMenu {
    public AbstractRecipeMenu(int i) {
        super(i);
    }

    public abstract void populateRecipeFinder(StackedContents stackedContents);

    public abstract void clearCraftingSlots();

    public abstract boolean matches(Recipe recipe);

    public abstract int getCraftingResultSlotIndex();

    public abstract int getCraftingWidth();

    public abstract int getCraftingHeight();

    @Environment(EnvType.CLIENT)
    public abstract int getCraftingSlotCount();
}

