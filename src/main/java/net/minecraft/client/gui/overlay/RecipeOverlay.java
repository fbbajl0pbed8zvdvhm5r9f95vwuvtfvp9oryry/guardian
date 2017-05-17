package net.minecraft.client.gui.overlay;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.RecipeCollection;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.ShapedRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_81894418;

@Environment(EnvType.CLIENT)
public class RecipeOverlay extends GuiElement {
    private static final Identifier RECIPE_BOOK_LOCATION = new Identifier("textures/gui/recipe_book.png");
    private final List<RecipeOverlay.RecipeButton> buttons = Lists.newArrayList();
    private final List<C_81894418> f_73041589 = Lists.newArrayList();
    private RecipeOverlay.RecipeButton lastClickedRecipe;
    private boolean visible;
    private int x;
    private int y;
    private Minecraft minecraft;
    private RecipeCollection recipes;

    public void init(Minecraft minecraft, RecipeCollection recipeCollection, int i, int j, int k, int l) {
        this.minecraft = minecraft;
        this.recipes = recipeCollection;
        int m = recipeCollection.m_20601995() <= 16 ? 4 : 5;
        int n = recipeCollection.m_20601995();
        int o = (int)Math.ceil((float)n / m);
        this.x = i;
        this.y = j;

        while (this.x < k - 56 - 14) {
            this.x += 14;
        }

        while (this.x + Math.min(n, m) * 28 > k + 56) {
            this.x -= 14;
        }

        while (this.y < l - 84 - 14) {
            this.y += 14;
        }

        while (this.y + o * 28 > l + 28) {
            this.y -= 14;
        }

        this.visible = true;
        this.buttons.clear();
        int p = 5;
        int q = 0;
        List<Recipe> list = recipeCollection.m_68639197();
        List<Recipe> list2 = Lists.newArrayList();
        list2.addAll(list);

        for (Recipe recipe : recipeCollection.m_95202350()) {
            if (!list2.contains(recipe)) {
                list2.add(recipe);
            }
        }

        for (Recipe recipe2 : list2) {
            boolean bl = list.contains(recipe2);
            this.buttons.add(new RecipeOverlay.RecipeButton(this.x + 4 + q * 25, this.y + p, recipe2, bl));
            if (++q == m) {
                p += 25;
                q = 0;
            }
        }

        if (!this.buttons.isEmpty()) {
            this.lastClickedRecipe = this.buttons.get(0);
        }
    }

    public void m_79749286(C_81894418 c_81894418) {
        this.f_73041589.add(c_81894418);
    }

    public void m_86820194(C_81894418 c_81894418) {
        this.f_73041589.remove(c_81894418);
    }

    public void render(int i, int j, float f) {
        if (this.visible) {
            Lighting.turnOnGui();
            GlStateManager.enableBlend();
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.minecraft.getTextureManager().bind(RECIPE_BOOK_LOCATION);
            GlStateManager.pushMatrix();
            GlStateManager.translatef(0.0F, 0.0F, 170.0F);
            int k = this.buttons.size() <= 16 ? 4 : 5;
            int l = Math.min(this.buttons.size(), k);
            int m = (int)Math.ceil((float)this.buttons.size() / k);
            int n = 24;
            int o = 4;
            int p = 82;
            int q = 208;
            this.drawOverlay(l, m, 24, 4, 82, 208);
            GlStateManager.disableBlend();
            Lighting.turnOff();
            boolean bl = false;

            for (RecipeOverlay.RecipeButton recipeButton : this.buttons) {
                recipeButton.m_32102188(this.minecraft, i, j, f);
                if (recipeButton.f_73419249) {
                    this.m_68965344(recipeButton);
                    bl = true;
                }
            }

            GlStateManager.popMatrix();
            this.lastClickedRecipe = bl ? this.lastClickedRecipe : null;
        }
    }

    private void drawOverlay(int i, int j, int k, int l, int m, int n) {
        this.drawTexture(this.x, this.y, m, n, l, l);
        this.drawTexture(this.x + l * 2 + i * k, this.y, m + k + l, n, l, l);
        this.drawTexture(this.x, this.y + l * 2 + j * k, m, n + k + l, l, l);
        this.drawTexture(this.x + l * 2 + i * k, this.y + l * 2 + j * k, m + k + l, n + k + l, l, l);

        for (int o = 0; o < i; o++) {
            this.drawTexture(this.x + l + o * k, this.y, m + l, n, k, l);
            this.drawTexture(this.x + l + (o + 1) * k, this.y, m + l, n, l, l);

            for (int p = 0; p < j; p++) {
                if (o == 0) {
                    this.drawTexture(this.x, this.y + l + p * k, m, n + l, l, k);
                    this.drawTexture(this.x, this.y + l + (p + 1) * k, m, n + l, l, l);
                }

                this.drawTexture(this.x + l + o * k, this.y + l + p * k, m + l, n + l, k, k);
                this.drawTexture(this.x + l + (o + 1) * k, this.y + l + p * k, m + l, n + l, l, k);
                this.drawTexture(this.x + l + o * k, this.y + l + (p + 1) * k, m + l, n + l, k, l);
                this.drawTexture(this.x + l + (o + 1) * k - 1, this.y + l + (p + 1) * k - 1, m + l, n + l, l + 1, l + 1);
                if (o == i - 1) {
                    this.drawTexture(this.x + l * 2 + i * k, this.y + l + p * k, m + k + l, n + l, l, k);
                    this.drawTexture(this.x + l * 2 + i * k, this.y + l + (p + 1) * k, m + k + l, n + l, l, l);
                }
            }

            this.drawTexture(this.x + l + o * k, this.y + l * 2 + j * k, m + l, n + k + l, k, l);
            this.drawTexture(this.x + l + (o + 1) * k, this.y + l * 2 + j * k, m + l, n + k + l, l, l);
        }
    }

    private void m_68965344(RecipeOverlay.RecipeButton recipeButton) {
        if (this.lastClickedRecipe == null || this.lastClickedRecipe.recipe != recipeButton.recipe) {
            this.lastClickedRecipe = recipeButton;
            boolean bl = this.recipes.m_68639197().contains(recipeButton.recipe);

            for (C_81894418 c_81894418 : this.f_73041589) {
                c_81894418.m_11899004(recipeButton.recipe, this.buttons.size(), bl);
            }
        }
    }

    public void setVisible(boolean bl) {
        this.visible = bl;
    }

    public boolean isVisible() {
        return this.visible;
    }

    @Environment(EnvType.CLIENT)
    class RecipeButton {
        private final Recipe recipe;
        private final boolean craftable;
        private final int f_92489182 = 24;
        private final int f_03876290 = 24;
        private final int f_86734128;
        private final int f_50760092;
        private boolean f_73419249;
        private float f_37942109;

        public RecipeButton(int i, int j, Recipe recipe, boolean bl) {
            this.recipe = recipe;
            this.f_86734128 = i;
            this.f_50760092 = j;
            this.craftable = bl;
        }

        public void m_32102188(Minecraft minecraft, int i, int j, float f) {
            Lighting.turnOnGui();
            GlStateManager.enableAlphaTest();
            minecraft.getTextureManager().bind(RecipeOverlay.RECIPE_BOOK_LOCATION);
            this.f_73419249 = i >= this.f_86734128 && j >= this.f_50760092 && i < this.f_86734128 + this.f_92489182 && j < this.f_50760092 + this.f_03876290;
            int k = 152;
            int l = 78;
            if (!this.craftable) {
                k += 26;
            }

            if (this.f_73419249) {
                l += 26;
            }

            RecipeOverlay.this.drawTexture(this.f_86734128, this.f_50760092, k, l, this.f_92489182, this.f_03876290);
            int m = 3;
            int n = 3;
            if (this.recipe instanceof ShapedRecipe) {
                ShapedRecipe shapedRecipe = (ShapedRecipe)this.recipe;
                m = shapedRecipe.getWidth();
                n = shapedRecipe.getHeight();
            }

            this.f_37942109 += f;
            Iterator<Ingredient> iterator = this.recipe.getIngredients().iterator();

            for (int o = 0; o < n; o++) {
                int p = 3 + o * 7;

                for (int q = 0; q < m; q++) {
                    if (iterator.hasNext()) {
                        ItemStack[] itemStacks = iterator.next().getItems();
                        if (itemStacks.length != 0) {
                            int r = 3 + q * 7;
                            GlStateManager.pushMatrix();
                            float g = 0.42F;
                            int s = (int)((this.f_86734128 + r) / 0.42F - 3.0F);
                            int t = (int)((this.f_50760092 + p) / 0.42F - 3.0F);
                            GlStateManager.scalef(0.42F, 0.42F, 1.0F);
                            GlStateManager.enableLighting();
                            minecraft.getItemRenderer().renderGuiItem(itemStacks[(int)(this.f_37942109 / 40.0F) % itemStacks.length], s, t);
                            GlStateManager.disableLighting();
                            GlStateManager.popMatrix();
                        }
                    }
                }
            }

            GlStateManager.disableAlphaTest();
            Lighting.turnOff();
        }
    }
}

