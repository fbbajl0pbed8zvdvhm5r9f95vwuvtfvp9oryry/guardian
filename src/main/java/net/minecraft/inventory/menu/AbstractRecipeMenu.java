package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.StackedContents;
import net.minecraft.server.crafting.RecipePlacementHelper;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.unmapped.C_1533903;

public abstract class AbstractRecipeMenu<C extends Inventory> extends InventoryMenu {
    public AbstractRecipeMenu(C_1533903<?> c_1533903, int i) {
        super(c_1533903, i);
    }

    public void m_9409339(boolean bl, Recipe<?> recipe, ServerPlayerEntity serverPlayerEntity) {
        new RecipePlacementHelper<>(this).clickRecipe(serverPlayerEntity, (Recipe<C>)recipe, bl);
    }

    public abstract void populateRecipeFinder(StackedContents stackedContents);

    public abstract void clearCraftingSlots();

    public abstract boolean matches(Recipe<? super C> recipe);

    public abstract int getCraftingResultSlotIndex();

    public abstract int getCraftingWidth();

    public abstract int getCraftingHeight();

    @Environment(EnvType.CLIENT)
    public abstract int getCraftingSlotCount();
}

