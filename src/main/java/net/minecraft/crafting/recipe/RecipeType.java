package net.minecraft.crafting.recipe;

import java.util.Optional;
import net.minecraft.inventory.Inventory;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;

public interface RecipeType<T extends Recipe<?>> {
    RecipeType<CraftingRecipe> CRAFTING = m_0294643("crafting");
    RecipeType<FurnaceRecipe> SMELTING = m_0294643("smelting");
    RecipeType<BlastFurnaceRecipe> BLASTING = m_0294643("blasting");
    RecipeType<SmokerRecipe> SMOKING = m_0294643("smoking");
    RecipeType<CampfireRecipe> CAMPFIRE = m_0294643("campfire_cooking");
    RecipeType<StonecutterRecipe> STONECUTTER = m_0294643("stonecutting");

    static <T extends Recipe<?>> RecipeType<T> m_0294643(final String string) {
        return Registry.register(Registry.RECIPE_TYPE, new Identifier(string), new RecipeType<T>() {
            @Override
            public String toString() {
                return string;
            }
        });
    }

    default <C extends Inventory> Optional<T> m_4670834(Recipe<C> recipe, World world, C inventory) {
        return recipe.matches(inventory, world) ? Optional.of((T)recipe) : Optional.empty();
    }
}

