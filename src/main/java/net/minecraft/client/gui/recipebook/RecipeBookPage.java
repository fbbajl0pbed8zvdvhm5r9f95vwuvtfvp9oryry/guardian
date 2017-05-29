package net.minecraft.client.gui.recipebook;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.RecipeCollection;
import net.minecraft.client.gui.overlay.RecipeOverlay;
import net.minecraft.client.gui.widget.RecipeButton;
import net.minecraft.client.gui.widget.ToggleButton;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.crafting.RecipeBook;
import net.minecraft.crafting.recipe.Recipe;

@Environment(EnvType.CLIENT)
public class RecipeBookPage {
    private List<RecipeButton> buttons = Lists.newArrayListWithCapacity(20);
    private RecipeButton hoveredButton;
    private RecipeOverlay overlay = new RecipeOverlay();
    private Minecraft minecraft;
    private List<RecipeShownListener> listeners = Lists.newArrayList();
    private List<RecipeCollection> recipeCollections;
    private ToggleButton forwardButton;
    private ToggleButton backwardButton;
    private int pageCount;
    private int currentPage;
    private RecipeBook recipeBook;
    private Recipe lastClickedRecipe;
    private RecipeCollection lastClickedRecipeCollection;

    public RecipeBookPage() {
        for (int i = 0; i < 20; i++) {
            this.buttons.add(new RecipeButton());
        }
    }

    public void init(Minecraft minecraft, int i, int j) {
        this.minecraft = minecraft;
        this.recipeBook = minecraft.player.getRecipeBook();

        for (int k = 0; k < this.buttons.size(); k++) {
            this.buttons.get(k).setPosition(i + 11 + 25 * (k % 5), j + 31 + 25 * (k / 5));
        }

        this.forwardButton = new ToggleButton(0, i + 93, j + 137, 12, 17, false);
        this.forwardButton.setTexture(1, 208, 13, 18, RecipeBookGui.RECIPE_BOOK_LOCATION);
        this.backwardButton = new ToggleButton(0, i + 38, j + 137, 12, 17, true);
        this.backwardButton.setTexture(1, 208, 13, 18, RecipeBookGui.RECIPE_BOOK_LOCATION);
    }

    public void addListener(RecipeBookGui recipeBookGui) {
        this.listeners.remove(recipeBookGui);
        this.listeners.add(recipeBookGui);
    }

    public void updateCollections(List<RecipeCollection> list, boolean bl) {
        this.recipeCollections = list;
        this.pageCount = (int)Math.ceil(list.size() / 20.0);
        if (this.pageCount <= this.currentPage || bl) {
            this.currentPage = 0;
        }

        this.updateButtons();
    }

    private void updateButtons() {
        int i = 20 * this.currentPage;

        for (int j = 0; j < this.buttons.size(); j++) {
            RecipeButton recipeButton = this.buttons.get(j);
            if (i + j < this.recipeCollections.size()) {
                RecipeCollection recipeCollection = this.recipeCollections.get(i + j);
                recipeButton.init(recipeCollection, this, this.recipeBook);
                recipeButton.visible = true;
            } else {
                recipeButton.visible = false;
            }
        }

        this.updatePaginationButtons();
    }

    private void updatePaginationButtons() {
        this.forwardButton.visible = this.pageCount > 1 && this.currentPage < this.pageCount - 1;
        this.backwardButton.visible = this.pageCount > 1 && this.currentPage > 0;
    }

    public void render(int i, int j, int k, int l, float f) {
        if (this.pageCount > 1) {
            String string = this.currentPage + 1 + "/" + this.pageCount;
            int m = this.minecraft.textRenderer.getWidth(string);
            this.minecraft.textRenderer.draw(string, i - m / 2 + 73, j + 141, -1);
        }

        Lighting.turnOff();
        this.hoveredButton = null;

        for (RecipeButton recipeButton : this.buttons) {
            recipeButton.render(this.minecraft, k, l, f);
            if (recipeButton.visible && recipeButton.isHovered()) {
                this.hoveredButton = recipeButton;
            }
        }

        this.backwardButton.render(this.minecraft, k, l, f);
        this.forwardButton.render(this.minecraft, k, l, f);
        this.overlay.render(k, l, f);
    }

    public void renderTooltip(int i, int j) {
        if (this.minecraft.screen != null && this.hoveredButton != null && !this.overlay.isVisible()) {
            this.minecraft.screen.renderTooltip(this.hoveredButton.getTooltip(this.minecraft.screen), i, j);
        }
    }

    @Nullable
    public Recipe getLastClickedRecipe() {
        return this.lastClickedRecipe;
    }

    @Nullable
    public RecipeCollection getLastClickedRecipeCollection() {
        return this.lastClickedRecipeCollection;
    }

    public void setInvisible() {
        this.overlay.setVisible(false);
    }

    public boolean mouseClicked(int i, int j, int k, int l, int m, int n, int o) {
        this.lastClickedRecipe = null;
        this.lastClickedRecipeCollection = null;
        if (this.overlay.isVisible()) {
            if (this.overlay.mouseClicked(i, j, k)) {
                this.lastClickedRecipe = this.overlay.getLastClickedRecipe();
                this.lastClickedRecipeCollection = this.overlay.getRecipes();
            } else {
                this.overlay.setVisible(false);
            }

            return true;
        } else {
            if (this.forwardButton.mouseClicked(this.minecraft, i, j) && k == 0) {
                this.forwardButton.playClickSound(this.minecraft.getSoundManager());
                this.currentPage++;
                this.updateButtons();
                return true;
            }

            if (this.backwardButton.mouseClicked(this.minecraft, i, j) && k == 0) {
                this.backwardButton.playClickSound(this.minecraft.getSoundManager());
                this.currentPage--;
                this.updateButtons();
                return true;
            }

            for (RecipeButton recipeButton : this.buttons) {
                if (recipeButton.mouseClicked(this.minecraft, i, j)) {
                    recipeButton.playClickSound(this.minecraft.getSoundManager());
                    if (k == 0) {
                        this.lastClickedRecipe = recipeButton.getRecipe();
                        this.lastClickedRecipeCollection = recipeButton.getRecipes();
                    } else if (!this.overlay.isVisible() && !recipeButton.isOnlyOption()) {
                        this.overlay
                            .init(
                                this.minecraft,
                                recipeButton.getRecipes(),
                                recipeButton.x,
                                recipeButton.y,
                                l + n / 2,
                                m + 13 + o / 2,
                                recipeButton.getWidth(),
                                this.recipeBook
                            );
                    }

                    return true;
                }
            }

            return false;
        }
    }

    public void recipesShown(List<Recipe> list) {
        for (RecipeShownListener recipeShownListener : this.listeners) {
            recipeShownListener.recipesShown(list);
        }
    }
}

