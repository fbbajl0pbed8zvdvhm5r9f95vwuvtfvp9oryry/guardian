package net.minecraft.client.gui.widget;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.RecipeCollection;
import net.minecraft.client.gui.recipebook.RecipeBookPage;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.crafting.RecipeBook;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.inventory.menu.AbstractRecipeMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class RecipeButton extends ButtonWidget {
    private static final Identifier RECIPE_BOOK_LOCATION = new Identifier("textures/gui/recipe_book.png");
    private AbstractRecipeMenu<?> f_57759434;
    private RecipeBook recipeBook;
    private RecipeCollection recipes;
    private float time;
    private float animationTime;
    private int current;

    public RecipeButton() {
        super(0, 0, 0, 25, 25, "");
    }

    public void init(RecipeCollection recipeCollection, RecipeBookPage recipeBookPage) {
        this.recipes = recipeCollection;
        this.f_57759434 = (AbstractRecipeMenu<?>)recipeBookPage.m_92210204().player.menu;
        this.recipeBook = recipeBookPage.m_27158314();
        List<Recipe<?>> list = recipeCollection.getRecipes(this.recipeBook.isFilteringCraftable(this.f_57759434));

        for (Recipe<?> recipe : list) {
            if (this.recipeBook.willHighlight(recipe)) {
                recipeBookPage.recipesShown(list);
                this.animationTime = 15.0F;
                break;
            }
        }
    }

    public RecipeCollection getRecipes() {
        return this.recipes;
    }

    public void setPosition(int i, int j) {
        this.x = i;
        this.y = j;
    }

    @Override
    public void render(int i, int j, float f) {
        if (this.visible) {
            if (!Screen.isControlDown()) {
                this.time += f;
            }

            this.hovered = i >= this.x && j >= this.y && i < this.x + this.width && j < this.y + this.height;
            Lighting.turnOnGui();
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.getTextureManager().bind(RECIPE_BOOK_LOCATION);
            GlStateManager.disableLighting();
            int k = 29;
            if (!this.recipes.hasCraftableRecipes()) {
                k += 25;
            }

            int l = 206;
            if (this.recipes.getRecipes(this.recipeBook.isFilteringCraftable(this.f_57759434)).size() > 1) {
                l += 25;
            }

            boolean bl = this.animationTime > 0.0F;
            if (bl) {
                float g = 1.0F + 0.1F * (float)Math.sin(this.animationTime / 15.0F * (float) Math.PI);
                GlStateManager.pushMatrix();
                GlStateManager.translate(this.x + 8, this.y + 12, 0.0F);
                GlStateManager.scale(g, g, 1.0F);
                GlStateManager.translate(-(this.x + 8), -(this.y + 12), 0.0F);
                this.animationTime -= f;
            }

            this.drawTexture(this.x, this.y, k, l, this.width, this.height);
            List<Recipe<?>> list = this.getOrderedRecipes();
            this.current = MathHelper.floor(this.time / 30.0F) % list.size();
            ItemStack itemStack = list.get(this.current).getResult();
            int m = 4;
            if (this.recipes.hasSingleResultItem() && this.getOrderedRecipes().size() > 1) {
                minecraft.getItemRenderer().renderGuiItem(itemStack, this.x + m + 1, this.y + m + 1);
                m--;
            }

            minecraft.getItemRenderer().renderGuiItem(itemStack, this.x + m, this.y + m);
            if (bl) {
                GlStateManager.popMatrix();
            }

            GlStateManager.enableLighting();
            Lighting.turnOff();
        }
    }

    private List<Recipe<?>> getOrderedRecipes() {
        List<Recipe<?>> list = this.recipes.getDisplayRecipes(true);
        if (!this.recipeBook.isFilteringCraftable(this.f_57759434)) {
            list.addAll(this.recipes.getDisplayRecipes(false));
        }

        return list;
    }

    public boolean isOnlyOption() {
        return this.getOrderedRecipes().size() == 1;
    }

    public Recipe<?> getRecipe() {
        List<Recipe<?>> list = this.getOrderedRecipes();
        return list.get(this.current);
    }

    public List<String> getTooltip(Screen screen) {
        ItemStack itemStack = this.getOrderedRecipes().get(this.current).getResult();
        List<String> list = screen.getTooltip(itemStack);
        if (this.recipes.getRecipes(this.recipeBook.isFilteringCraftable(this.f_57759434)).size() > 1) {
            list.add(I18n.translate("gui.recipebook.moreRecipes"));
        }

        return list;
    }

    @Override
    public int getWidth() {
        return 25;
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (i == 0 || i == 1) {
            boolean bl = this.isMouseOver(d, e);
            if (bl) {
                this.playClickSound(Minecraft.getInstance().getSoundManager());
                if (i == 0) {
                    this.click(d, e);
                }

                return true;
            }
        }

        return false;
    }
}

