package net.minecraft.client.gui.recipebook;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class GhostRecipe {
    private Recipe recipe;
    private final List<GhostRecipe.GhostIngredient> ingredients = Lists.newArrayList();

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

    @Nullable
    public Recipe getRecipe() {
        return this.recipe;
    }

    public void setRecipe(Recipe recipe) {
        this.recipe = recipe;
    }

    @Environment(EnvType.CLIENT)
    public static class GhostIngredient {
        private final List<ItemStack> f_41258834;
        private Iterator<ItemStack> f_14335384;
        private ItemStack stack;
        private final int x;
        private final int y;
        private final boolean f_36680166;
        private float f_05325501;

        public GhostIngredient(List<ItemStack> list, int i, int j) {
            this.f_41258834 = list;
            this.f_14335384 = list.iterator();
            this.x = i;
            this.y = j;
            this.f_36680166 = list.size() > 1;
            this.stack = this.f_14335384.next();
        }

        public void m_07267029(float f) {
            if (this.f_36680166) {
                if (this.f_05325501 > 30.0F) {
                    if (!this.f_14335384.hasNext()) {
                        this.f_14335384 = this.f_41258834.iterator();
                    }

                    this.stack = this.f_14335384.next();
                    this.f_05325501 = 0.0F;
                }

                this.f_05325501 += f;
            }
        }

        public int getX() {
            return this.x;
        }

        public int getY() {
            return this.y;
        }

        public ItemStack getItem() {
            return this.stack;
        }
    }
}

