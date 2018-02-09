package net.minecraft.crafting.recipe;

import com.google.common.collect.Lists;
import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.world.World;

public interface RecipeUnlocker {
    void setRecipe(@Nullable Recipe recipe);

    @Nullable
    Recipe getRecipe();

    default void unlockLastRecipe(PlayerEntity playerEntity) {
        Recipe recipe = this.getRecipe();
        if (recipe != null && !recipe.isSpecial()) {
            playerEntity.unlockRecipes(Lists.newArrayList(recipe));
            this.setRecipe(null);
        }
    }

    default boolean shouldCraftRecipe(World world, ServerPlayerEntity serverPlayerEntity, @Nullable Recipe recipe) {
        if (recipe == null
            || !recipe.isSpecial() && world.getGameRules().getBoolean("doLimitedCrafting") && !serverPlayerEntity.getRecipeBook().contains(recipe)) {
            return false;
        }

        this.setRecipe(recipe);
        return true;
    }
}

