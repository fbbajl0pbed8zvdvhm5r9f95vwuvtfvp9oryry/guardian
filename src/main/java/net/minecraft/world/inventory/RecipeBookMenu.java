package net.minecraft.world.inventory;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

public abstract class RecipeBookMenu extends AbstractContainerMenu {
    public RecipeBookMenu(final MenuType<?> menuType, final int containerId) {
        super(menuType, containerId);
    }

    public abstract RecipeBookMenu.PostPlaceAction handlePlacement(
        boolean useMaxItems,
        boolean allowDroppingItemsToClear,
        RecipeHolder<?> recipe,
        ServerLevel level,
        Inventory inventory,
        RecipeManager.ServerDisplayInfo displayInfo
    );

    public abstract void fillCraftSlotsStackedContents(StackedItemContents stackedContents);

    public abstract RecipeBookType getRecipeBookType();

    public enum PostPlaceAction {
        NOTHING,
        PLACE_GHOST_RECIPE;
    }
}

