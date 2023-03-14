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

    public void render(PoseStack poseStack, Minecraft minecraft, int leftPos, int topPos, boolean bl, float partialTick) {
        if (!Screen.hasControlDown()) {
            this.time += partialTick;
        }

        for (int i = 0; i < this.ingredients.size(); i++) {
            GhostRecipe.GhostIngredient ghostIngredient = this.ingredients.get(i);
            int j = ghostIngredient.getX() + leftPos;
            int k = ghostIngredient.getY() + topPos;
            if (i == 0 && bl) {
                GuiComponent.fill(poseStack, j - 4, k - 4, j + 20, k + 20, 822018048);
            } else {
                GuiComponent.fill(poseStack, j, k, j + 16, k + 16, 822018048);
            }

            ItemStack itemStack = ghostIngredient.getItem();
            ItemRenderer itemRenderer = minecraft.getItemRenderer();
            itemRenderer.renderAndDecorateFakeItem(poseStack, itemStack, j, k);
            RenderSystem.depthFunc(516);
            GuiComponent.fill(poseStack, j, k, j + 16, k + 16, 822083583);
            RenderSystem.depthFunc(515);
            if (i == 0) {
                itemRenderer.renderGuiItemDecorations(poseStack, minecraft.font, itemStack, j, k);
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

