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
    public static final int BUTTON_SIZE = 25;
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
        float g = this.x + Math.min(l, m) * 25;
        float h = i + 50;
        if (g > h) {
            this.x = (int)(this.x - f * (int)((g - h) / f));
        }

        float o = this.y + n * 25;
        float p = j + 50;
        if (o > p) {
            this.y = (int)(this.y - f * Mth.ceil((o - p) / f));
        }

        float q = this.y;
        float r = j - 100;
        if (q < r) {
            this.y = (int)(this.y - f * Mth.ceil((q - r) / f));
        }

        this.isVisible = true;
        this.recipeButtons.clear();

        for (int s = 0; s < l; s++) {
            boolean bl2 = s < k;
            Recipe<?> recipe = bl2 ? list.get(s) : list2.get(s - k);
            int t = this.x + 4 + 25 * (s % m);
            int u = this.y + 5 + 25 * (s / m);
            if (this.isFurnaceMenu) {
                this.recipeButtons.add(new OverlayRecipeComponent.OverlaySmeltingRecipeButton(t, u, recipe, bl2));
            } else {
                this.recipeButtons.add(new OverlayRecipeComponent.OverlayRecipeButton(t, u, recipe, bl2));
            }
        }

        this.lastRecipeClicked = null;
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
            RenderSystem.setShaderTexture(0, RECIPE_BOOK_LOCATION);
            poseStack.pushPose();
            poseStack.translate(0.0F, 0.0F, 170.0F);
            int i = this.recipeButtons.size() <= 16 ? 4 : 5;
            int j = Math.min(this.recipeButtons.size(), i);
            int k = Mth.ceil((float)this.recipeButtons.size() / i);
            int l = 4;
            blitNineSliced(poseStack, this.x, this.y, j * 25 + 8, k * 25 + 8, 4, 32, 32, 82, 208);
            RenderSystem.disableBlend();

            for (OverlayRecipeComponent.OverlayRecipeButton overlayRecipeButton : this.recipeButtons) {
                overlayRecipeButton.render(poseStack, mouseX, mouseY, partialTick);
            }

            poseStack.popPose();
        }
    }

    public void setVisible(boolean isVisible) {
        this.isVisible = isVisible;
    }

    public boolean isVisible() {
        return this.isVisible;
    }

    @Override
    public void setFocused(boolean focused) {
    }

    @Override
    public boolean isFocused() {
        return false;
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
        public void renderWidget(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
            RenderSystem.setShaderTexture(0, OverlayRecipeComponent.RECIPE_BOOK_LOCATION);
            int i = 152;
            if (!this.isCraftable) {
                i += 26;
            }

            int j = OverlayRecipeComponent.this.isFurnaceMenu ? 130 : 78;
            if (this.isHoveredOrFocused()) {
                j += 26;
            }

            blit(poseStack, this.getX(), this.getY(), i, j, this.width, this.height);
            poseStack.pushPose();
            poseStack.translate(this.getX() + 2, this.getY() + 2, 150.0);

            for (OverlayRecipeComponent.OverlayRecipeButton.Pos pos : this.ingredientPos) {
                poseStack.pushPose();
                poseStack.translate(pos.x, pos.y, 0.0);
                poseStack.scale(0.375F, 0.375F, 1.0F);
                poseStack.translate(-8.0, -8.0, 0.0);
                OverlayRecipeComponent.this.minecraft
                    .getItemRenderer()
                    .renderAndDecorateItem(poseStack, pos.ingredients[Mth.floor(OverlayRecipeComponent.this.time / 30.0F) % pos.ingredients.length], 0, 0);
                poseStack.popPose();
            }

            poseStack.popPose();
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

