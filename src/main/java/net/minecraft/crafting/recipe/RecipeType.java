package net.minecraft.crafting.recipe;

import java.util.Optional;
import net.minecraft.inventory.Inventory;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;

public interface RecipeType<T extends Recipe<?>> {
    RecipeType<CraftingRecipe> CRAFTING = m_03483223("crafting");
    RecipeType<FurnaceRecipe> SMELTING = m_03483223("smelting");
    RecipeType<BlastFurnaceRecipe> BLASTING = m_03483223("blasting");
    RecipeType<SmokerRecipe> SMOKING = m_03483223("smoking");
    RecipeType<CampfireRecipe> CAMPFIRE = m_03483223("campfire_cooking");
    RecipeType<StonecutterRecipe> STONECUTTER = m_03483223("stonecutting");

    static <T extends Recipe<?>> RecipeType<T> m_03483223(final String string) {
        return Registry.register(Registry.RECIPE_TYPE, new Identifier(string), new RecipeType<T>() {
            @Override
            public String toString() {
                return string;
            }
        });
    }

    default <C extends Inventory> Optional<T> m_29061376(Recipe<C> recipe, World world, C inventory) {
        return recipe.matches(inventory, world) ? Optional.of((T)recipe) : Optional.empty();
    }
}

