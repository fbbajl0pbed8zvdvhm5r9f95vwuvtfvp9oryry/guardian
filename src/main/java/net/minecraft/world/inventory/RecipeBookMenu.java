package net.minecraft.world.inventory;

import net.minecraft.recipebook.ServerPlaceRecipe;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

public abstract class RecipeBookMenu<C extends Container> extends AbstractContainerMenu {
    public RecipeBookMenu(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    public void handlePlacement(boolean placeAll, RecipeHolder<?> recipe, ServerPlayer player) {
        new ServerPlaceRecipe<>(this).recipeClicked(player, (RecipeHolder<? extends Recipe<C>>)recipe, placeAll);
    }

    public abstract void fillCraftSlotsStackedContents(StackedContents itemHelper);

    public abstract void clearCraftingContent();

    public abstract boolean recipeMatches(RecipeHolder<? extends Recipe<C>> recipe);

    public abstract int getResultSlotIndex();

    public abstract int getGridWidth();

    public abstract int getGridHeight();

    public abstract int getSize();

    public abstract RecipeBookType getRecipeBookType();

    public abstract boolean shouldMoveToInventory(int slotIndex);
}

