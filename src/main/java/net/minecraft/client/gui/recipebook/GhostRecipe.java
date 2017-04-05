package net.minecraft.client.gui.recipebook;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class GhostRecipe {
    private Recipe recipe;
    private List<GhostRecipe.GhostIngredient> ingredients = Lists.newArrayList();

    public void clear() {
        this.recipe = null;
        this.ingredients.clear();
    }

    public GhostRecipe.GhostIngredient getIngredient(int i) {
        return this.ingredients.get(i);
    }

    public void addIngredient(GhostRecipe.GhostIngredient ghostIngredient) {
        this.ingredients.add(ghostIngredient);
    }

    public int size() {
        return this.ingredients.size();
    }

    public Recipe getRecipe() {
        return this.recipe;
    }

    public void setRecipe(Recipe recipe) {
        this.recipe = recipe;
    }

    @Environment(EnvType.CLIENT)
    public static class GhostIngredient {
        public ItemStack stack;
        public int x;
        public int y;
        private boolean f_36680166;

        public GhostIngredient(ItemStack itemStack, int i, int j, boolean bl) {
            this.stack = itemStack;
            this.x = i;
            this.y = j;
            this.f_36680166 = bl;
        }
    }
}

