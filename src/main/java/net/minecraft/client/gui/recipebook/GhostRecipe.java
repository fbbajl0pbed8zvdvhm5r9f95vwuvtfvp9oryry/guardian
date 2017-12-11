package net.minecraft.client.gui.recipebook;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class GhostRecipe {
    private Recipe recipe;
    private final List<GhostRecipe.GhostIngredient> ingredients = Lists.newArrayList();
    private float time;

    public void clear() {
        this.recipe = null;
        this.ingredients.clear();
        this.time = 0.0F;
    }

    public void addIngredient(Ingredient ingredient, int i, int j) {
        this.ingredients.add(new GhostRecipe.GhostIngredient(ingredient, i, j));
    }

    public GhostRecipe.GhostIngredient getIngredient(int i) {
        return this.ingredients.get(i);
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

    public void render(Minecraft minecraft, int i, int j, boolean bl, float f) {
        if (!Screen.isControlDown()) {
            this.time += f;
        }

        Lighting.turnOnGui();
        GlStateManager.disableLighting();

        for (int k = 0; k < this.ingredients.size(); k++) {
            GhostRecipe.GhostIngredient ghostIngredient = this.ingredients.get(k);
            int l = ghostIngredient.getX() + i;
            int m = ghostIngredient.getY() + j;
            if (k == 0 && bl) {
                GuiElement.fill(l - 4, m - 4, l + 20, m + 20, 822018048);
            } else {
                GuiElement.fill(l, m, l + 16, m + 16, 822018048);
            }

            GlStateManager.disableLighting();
            ItemStack itemStack = ghostIngredient.getItem();
            ItemRenderer itemRenderer = minecraft.getItemRenderer();
            itemRenderer.renderGuiItem(minecraft.player, itemStack, l, m);
            GlStateManager.depthFunc(516);
            GuiElement.fill(l, m, l + 16, m + 16, 822083583);
            GlStateManager.depthFunc(515);
            if (k == 0) {
                itemRenderer.renderGuiItemDecoration(minecraft.textRenderer, itemStack, l, m);
            }

            GlStateManager.enableLighting();
        }

        Lighting.turnOff();
    }

    @Environment(EnvType.CLIENT)
    public class GhostIngredient {
        private final Ingredient ingredient;
        private final int x;
        private final int y;

        public GhostIngredient(Ingredient ingredient, int i, int j) {
            this.ingredient = ingredient;
            this.x = i;
            this.y = j;
        }

        public int getX() {
            return this.x;
        }

        public int getY() {
            return this.y;
        }

        public ItemStack getItem() {
            ItemStack[] itemStacks = this.ingredient.getItems();
            int i = itemStacks.length;
            return itemStacks[MathHelper.floor(GhostRecipe.this.time / 30.0F) % i];
        }
    }
}

