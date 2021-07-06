package net.minecraft.client.gui.screens.recipebook;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

@Environment(EnvType.CLIENT)
public class GhostRecipe {
    @Nullable
    private Recipe<?> recipe;
    private final List<GhostRecipe.GhostIngredient> ingredients = Lists.newArrayList();
    float time;

    public void clear() {
        this.recipe = null;
        this.ingredients.clear();
        this.time = 0.0F;
    }

    public void addIngredient(Ingredient ingredient, int x, int y) {
        this.ingredients.add(new GhostRecipe.GhostIngredient(ingredient, x, y));
    }

    public GhostRecipe.GhostIngredient get(int index) {
        return this.ingredients.get(index);
    }

    public int size() {
        return this.ingredients.size();
    }

    @Nullable
    public Recipe<?> getRecipe() {
        return this.recipe;
    }

    public void setRecipe(Recipe<?> recipe) {
        this.recipe = recipe;
    }

    public void render(PoseStack poseStack, Minecraft minecraft, int i, int j, boolean bl, float partialTick) {
        if (!Screen.hasControlDown()) {
            this.time += partialTick;
        }

        for (int k = 0; k < this.ingredients.size(); k++) {
            GhostRecipe.GhostIngredient ghostIngredient = this.ingredients.get(k);
            int l = ghostIngredient.getX() + i;
            int m = ghostIngredient.getY() + j;
            if (k == 0 && bl) {
                GuiComponent.fill(poseStack, l - 4, m - 4, l + 20, m + 20, 822018048);
            } else {
                GuiComponent.fill(poseStack, l, m, l + 16, m + 16, 822018048);
            }

            ItemStack itemStack = ghostIngredient.getItem();
            ItemRenderer itemRenderer = minecraft.getItemRenderer();
            itemRenderer.renderAndDecorateFakeItem(itemStack, l, m);
            RenderSystem.depthFunc(516);
            GuiComponent.fill(poseStack, l, m, l + 16, m + 16, 822083583);
            RenderSystem.depthFunc(515);
            if (k == 0) {
                itemRenderer.renderGuiItemDecorations(minecraft.font, itemStack, l, m);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public class GhostIngredient {
        private final Ingredient ingredient;
        private final int x;
        private final int y;

        public GhostIngredient(Ingredient ingredient, int x, int y) {
            this.ingredient = ingredient;
            this.x = x;
            this.y = y;
        }

        public int getX() {
            return this.x;
        }

        public int getY() {
            return this.y;
        }

        public ItemStack getItem() {
            ItemStack[] itemStacks = this.ingredient.getItems();
            return itemStacks.length == 0 ? ItemStack.EMPTY : itemStacks[Mth.floor(GhostRecipe.this.time / 30.0F) % itemStacks.length];
        }
    }
}

