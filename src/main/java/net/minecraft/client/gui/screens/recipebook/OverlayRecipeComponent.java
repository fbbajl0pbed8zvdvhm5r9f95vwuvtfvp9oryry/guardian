package net.minecraft.client.gui.screens.recipebook;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.recipebook.PlaceRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

@Environment(EnvType.CLIENT)
public class OverlayRecipeComponent extends GuiComponent implements Renderable, GuiEventListener {
    static final ResourceLocation RECIPE_BOOK_LOCATION = new ResourceLocation("textures/gui/recipe_book.png");
    private static final int MAX_ROW = 4;
    private static final int MAX_ROW_LARGE = 5;
    private static final float ITEM_RENDER_SCALE = 0.375F;
    private final List<OverlayRecipeComponent.OverlayRecipeButton> recipeButtons = Lists.newArrayList();
    private boolean isVisible;
    private int x;
    private int y;
    Minecraft minecraft;
    private RecipeCollection collection;
    @Nullable
    private Recipe<?> lastRecipeClicked;
    float time;
    boolean isFurnaceMenu;

    public void init(Minecraft minecraft, RecipeCollection collection, int x, int y, int i, int j, float f) {
        this.minecraft = minecraft;
        this.collection = collection;
        if (minecraft.player.containerMenu instanceof AbstractFurnaceMenu) {
            this.isFurnaceMenu = true;
        }

        boolean bl = minecraft.player.getRecipeBook().isFiltering((RecipeBookMenu<?>)minecraft.player.containerMenu);
        List<Recipe<?>> list = collection.getDisplayRecipes(true);
        List<Recipe<?>> list2 = bl ? Collections.emptyList() : collection.getDisplayRecipes(false);
        int k = list.size();
        int l = k + list2.size();
        int m = l <= 16 ? 4 : 5;
        int n = (int)Math.ceil((float)l / m);
        this.x = x;
        this.y = y;
        int o = 25;
        float g = this.x + Math.min(l, m) * 25;
        float h = i + 50;
        if (g > h) {
            this.x = (int)(this.x - f * (int)((g - h) / f));
        }

        float p = this.y + n * 25;
        float q = j + 50;
        if (p > q) {
            this.y = (int)(this.y - f * Mth.ceil((p - q) / f));
        }

        float r = this.y;
        float s = j - 100;
        if (r < s) {
            this.y = (int)(this.y - f * Mth.ceil((r - s) / f));
        }

        this.isVisible = true;
        this.recipeButtons.clear();

        for (int t = 0; t < l; t++) {
            boolean bl2 = t < k;
            Recipe<?> recipe = bl2 ? list.get(t) : list2.get(t - k);
            int u = this.x + 4 + 25 * (t % m);
            int v = this.y + 5 + 25 * (t / m);
            if (this.isFurnaceMenu) {
                this.recipeButtons.add(new OverlayRecipeComponent.OverlaySmeltingRecipeButton(u, v, recipe, bl2));
            } else {
                this.recipeButtons.add(new OverlayRecipeComponent.OverlayRecipeButton(u, v, recipe, bl2));
            }
        }

        this.lastRecipeClicked = null;
    }

    @Override
    public boolean changeFocus(boolean focus) {
        return false;
    }

    public RecipeCollection getRecipeCollection() {
        return this.collection;
    }

    @Nullable
    public Recipe<?> getLastRecipeClicked() {
        return this.lastRecipeClicked;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return false;
        }

        for (OverlayRecipeComponent.OverlayRecipeButton overlayRecipeButton : this.recipeButtons) {
            if (overlayRecipeButton.mouseClicked(mouseX, mouseY, button)) {
                this.lastRecipeClicked = overlayRecipeButton.recipe;
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return false;
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        if (this.isVisible) {
            this.time += partialTick;
            RenderSystem.enableBlend();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.setShaderTexture(0, RECIPE_BOOK_LOCATION);
            poseStack.pushPose();
            poseStack.translate(0.0F, 0.0F, 170.0F);
            int i = this.recipeButtons.size() <= 16 ? 4 : 5;
            int j = Math.min(this.recipeButtons.size(), i);
            int k = Mth.ceil((float)this.recipeButtons.size() / i);
            int l = 24;
            int m = 4;
            int n = 82;
            int o = 208;
            this.nineInchSprite(poseStack, j, k, 24, 4, 82, 208);
            RenderSystem.disableBlend();

            for (OverlayRecipeComponent.OverlayRecipeButton overlayRecipeButton : this.recipeButtons) {
                overlayRecipeButton.render(poseStack, mouseX, mouseY, partialTick);
            }

            poseStack.popPose();
        }
    }

    private void nineInchSprite(PoseStack poseStack, int i, int j, int k, int l, int m, int n) {
        this.blit(poseStack, this.x, this.y, m, n, l, l);
        this.blit(poseStack, this.x + l * 2 + i * k, this.y, m + k + l, n, l, l);
        this.blit(poseStack, this.x, this.y + l * 2 + j * k, m, n + k + l, l, l);
        this.blit(poseStack, this.x + l * 2 + i * k, this.y + l * 2 + j * k, m + k + l, n + k + l, l, l);

        for (int o = 0; o < i; o++) {
            this.blit(poseStack, this.x + l + o * k, this.y, m + l, n, k, l);
            this.blit(poseStack, this.x + l + (o + 1) * k, this.y, m + l, n, l, l);

            for (int p = 0; p < j; p++) {
                if (o == 0) {
                    this.blit(poseStack, this.x, this.y + l + p * k, m, n + l, l, k);
                    this.blit(poseStack, this.x, this.y + l + (p + 1) * k, m, n + l, l, l);
                }

                this.blit(poseStack, this.x + l + o * k, this.y + l + p * k, m + l, n + l, k, k);
                this.blit(poseStack, this.x + l + (o + 1) * k, this.y + l + p * k, m + l, n + l, l, k);
                this.blit(poseStack, this.x + l + o * k, this.y + l + (p + 1) * k, m + l, n + l, k, l);
                this.blit(poseStack, this.x + l + (o + 1) * k - 1, this.y + l + (p + 1) * k - 1, m + l, n + l, l + 1, l + 1);
                if (o == i - 1) {
                    this.blit(poseStack, this.x + l * 2 + i * k, this.y + l + p * k, m + k + l, n + l, l, k);
                    this.blit(poseStack, this.x + l * 2 + i * k, this.y + l + (p + 1) * k, m + k + l, n + l, l, l);
                }
            }

            this.blit(poseStack, this.x + l + o * k, this.y + l * 2 + j * k, m + l, n + k + l, k, l);
            this.blit(poseStack, this.x + l + (o + 1) * k, this.y + l * 2 + j * k, m + l, n + k + l, l, l);
        }
    }

    public void setVisible(boolean isVisible) {
        this.isVisible = isVisible;
    }

    public boolean isVisible() {
        return this.isVisible;
    }

    @Environment(EnvType.CLIENT)
    class OverlayRecipeButton extends AbstractWidget implements PlaceRecipe<Ingredient> {
        final Recipe<?> recipe;
        private final boolean isCraftable;
        protected final List<OverlayRecipeComponent.OverlayRecipeButton.Pos> ingredientPos = Lists.newArrayList();

        public OverlayRecipeButton(int x, int y, Recipe<?> recipe, boolean isCraftable) {
            super(x, y, 200, 20, CommonComponents.EMPTY);
            this.width = 24;
            this.height = 24;
            this.recipe = recipe;
            this.isCraftable = isCraftable;
            this.calculateIngredientsPositions(recipe);
        }

        protected void calculateIngredientsPositions(Recipe<?> recipe) {
            this.placeRecipe(3, 3, -1, recipe, recipe.getIngredients().iterator(), 0);
        }

        @Override
        public void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
            this.defaultButtonNarrationText(narrationElementOutput);
        }

        @Override
        public void addItemToSlot(Iterator<Ingredient> ingredients, int slot, int maxAmount, int y, int x) {
            ItemStack[] itemStacks = ingredients.next().getItems();
            if (itemStacks.length != 0) {
                this.ingredientPos.add(new OverlayRecipeComponent.OverlayRecipeButton.Pos(3 + x * 7, 3 + y * 7, itemStacks));
            }
        }

        @Override
        public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
            RenderSystem.setShaderTexture(0, OverlayRecipeComponent.RECIPE_BOOK_LOCATION);
            int i = 152;
            if (!this.isCraftable) {
                i += 26;
            }

            int j = OverlayRecipeComponent.this.isFurnaceMenu ? 130 : 78;
            if (this.isHoveredOrFocused()) {
                j += 26;
            }

            this.blit(poseStack, this.getX(), this.getY(), i, j, this.width, this.height);
            PoseStack poseStack2 = RenderSystem.getModelViewStack();
            poseStack2.pushPose();
            poseStack2.translate(this.getX() + 2, this.getY() + 2, 150.0);

            for (OverlayRecipeComponent.OverlayRecipeButton.Pos pos : this.ingredientPos) {
                poseStack2.pushPose();
                poseStack2.translate(pos.x, pos.y, 0.0);
                poseStack2.scale(0.375F, 0.375F, 1.0F);
                poseStack2.translate(-8.0, -8.0, 0.0);
                RenderSystem.applyModelViewMatrix();
                OverlayRecipeComponent.this.minecraft
                    .getItemRenderer()
                    .renderAndDecorateItem(pos.ingredients[Mth.floor(OverlayRecipeComponent.this.time / 30.0F) % pos.ingredients.length], 0, 0);
                poseStack2.popPose();
            }

            poseStack2.popPose();
            RenderSystem.applyModelViewMatrix();
        }

        @Environment(EnvType.CLIENT)
        protected class Pos {
            public final ItemStack[] ingredients;
            public final int x;
            public final int y;

            public Pos(int x, int y, ItemStack[] ingredients) {
                this.x = x;
                this.y = y;
                this.ingredients = ingredients;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class OverlaySmeltingRecipeButton extends OverlayRecipeComponent.OverlayRecipeButton {
        public OverlaySmeltingRecipeButton(int i, int j, Recipe<?> recipe, boolean bl) {
            super(i, j, recipe, bl);
        }

        @Override
        protected void calculateIngredientsPositions(Recipe<?> recipe) {
            ItemStack[] itemStacks = recipe.getIngredients().get(0).getItems();
            this.ingredientPos.add(new OverlayRecipeComponent.OverlayRecipeButton.Pos(10, 10, itemStacks));
        }
    }
}

