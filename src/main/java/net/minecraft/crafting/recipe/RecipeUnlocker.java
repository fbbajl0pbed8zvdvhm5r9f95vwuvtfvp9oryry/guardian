package net.minecraft.crafting.recipe;

import java.util.Collections;
import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

public interface RecipeUnlocker {
    void setRecipe(@Nullable Recipe<?> recipe);

    @Nullable
    Recipe<?> getRecipe();

    default void unlockLastRecipe(PlayerEntity playerEntity) {
        Recipe<?> recipe = this.getRecipe();
        if (recipe != null && !recipe.isSpecial()) {
            playerEntity.unlockRecipes(Collections.singleton(recipe));
            this.setRecipe(null);
        }
    }

    default boolean shouldCraftRecipe(World world, ServerPlayerEntity serverPlayerEntity, Recipe<?> recipe) {
        if (!recipe.isSpecial() && world.getGameRules().getBoolean(GameRules.DO_LIMITED_CRAFTING) && !serverPlayerEntity.getRecipeBook().contains(recipe)) {
            return false;
        }

        this.setRecipe(recipe);
        return true;
    }
}

