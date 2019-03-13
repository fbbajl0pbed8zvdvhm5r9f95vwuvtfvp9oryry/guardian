package net.minecraft.client.gui.overlay;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.RecipeCollection;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.inventory.menu.AbstractRecipeMenu;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_1765696;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class RecipeOverlay extends GuiElement implements Widget, GuiEventListener {
    private static final Identifier RECIPE_BOOK_LOCATION = new Identifier("textures/gui/recipe_book.png");
    private final List<RecipeOverlay.RecipeButton> buttons = Lists.newArrayList();
    private boolean visible;
    private int x;
    private int y;
    private Minecraft minecraft;
    private RecipeCollection recipes;
    private Recipe<?> lastClickedRecipe;
    private float time;
    private boolean f_8940071;

    public void init(Minecraft minecraft, RecipeCollection recipeCollection, int i, int j, int k, int l, float f) {
        this.minecraft = minecraft;
        this.recipes = recipeCollection;
        if (minecraft.player.menu instanceof FurnaceMenu) {
            this.f_8940071 = true;
        }

        boolean bl = minecraft.player.getRecipeBook().isFilteringCraftable((AbstractRecipeMenu<?>)minecraft.player.menu);
        List<Recipe<?>> list = recipeCollection.getDisplayRecipes(true);
        List<Recipe<?>> list2 = bl ? Collections.emptyList() : recipeCollection.getDisplayRecipes(false);
        int m = list.size();
        int n = m + list2.size();
        int o = n <= 16 ? 4 : 5;
        int p = (int)Math.ceil((float)n / o);
        this.x = i;
        this.y = j;
        int q = 25;
        float g = this.x + Math.min(n, o) * 25;
        float h = k + 50;
        if (g > h) {
            this.x = (int)(this.x - f * (int)((g - h) / f));
        }

        float r = this.y + p * 25;
        float s = l + 50;
        if (r > s) {
            this.y = (int)(this.y - f * MathHelper.ceil((r - s) / f));
        }

        float t = this.y;
        float u = l - 100;
        if (t < u) {
            this.y = (int)(this.y - f * MathHelper.ceil((t - u) / f));
        }

        this.visible = true;
        this.buttons.clear();

        for (int v = 0; v < n; v++) {
            boolean bl2 = v < m;
            Recipe<?> recipe = bl2 ? list.get(v) : list2.get(v - m);
            int w = this.x + 4 + 25 * (v % o);
            int x = this.y + 5 + 25 * (v / o);
            if (this.f_8940071) {
                this.buttons.add(new RecipeOverlay.C_0192506(w, x, recipe, bl2));
            } else {
                this.buttons.add(new RecipeOverlay.RecipeButton(w, x, recipe, bl2));
            }
        }

        this.lastClickedRecipe = null;
    }

    public RecipeCollection getRecipes() {
        return this.recipes;
    }

    public Recipe<?> getLastClickedRecipe() {
        return this.lastClickedRecipe;
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (i != 0) {
            return false;
        }

        for (RecipeOverlay.RecipeButton recipeButton : this.buttons) {
            if (recipeButton.mouseClicked(d, e, i)) {
                this.lastClickedRecipe = recipeButton.recipe;
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean m_7947581(double d, double e) {
        return false;
    }

    @Override
    public void render(int i, int j, float f) {
        if (this.visible) {
            this.time += f;
            Lighting.turnOnGui();
            GlStateManager.enableBlend();
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.minecraft.getTextureManager().bind(RECIPE_BOOK_LOCATION);
            GlStateManager.pushMatrix();
            GlStateManager.translatef(0.0F, 0.0F, 170.0F);
            int k = this.buttons.size() <= 16 ? 4 : 5;
            int l = Math.min(this.buttons.size(), k);
            int m = MathHelper.ceil((float)this.buttons.size() / k);
            int n = 24;
            int o = 4;
            int p = 82;
            int q = 208;
            this.drawOverlay(l, m, 24, 4, 82, 208);
            GlStateManager.disableBlend();
            Lighting.turnOff();

            for (RecipeOverlay.RecipeButton recipeButton : this.buttons) {
                recipeButton.render(i, j, f);
            }

            GlStateManager.popMatrix();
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

    public void setVisible(boolean bl) {
        this.visible = bl;
    }

    public boolean isVisible() {
        return this.visible;
    }

    @Environment(EnvType.CLIENT)
    class C_0192506 extends RecipeOverlay.RecipeButton {
        public C_0192506(int i, int j, Recipe<?> recipe, boolean bl) {
            super(i, j, recipe, bl);
        }

        @Override
        protected void m_2648268(Recipe<?> recipe) {
            ItemStack[] itemStacks = recipe.getIngredients().get(0).getItems();
            this.f_4804666.add(new RecipeOverlay.RecipeButton.C_2850806(10, 10, itemStacks));
        }
    }

    @Environment(EnvType.CLIENT)
    class RecipeButton extends ButtonWidget implements C_1765696<Ingredient> {
        private final Recipe<?> recipe;
        private final boolean craftable;
        protected final List<RecipeOverlay.RecipeButton.C_2850806> f_4804666 = Lists.newArrayList();

        public RecipeButton(int i, int j, Recipe<?> recipe, boolean bl) {
            super(i, j, "");
            this.width = 24;
            this.height = 24;
            this.recipe = recipe;
            this.craftable = bl;
            this.m_2648268(recipe);
        }

        protected void m_2648268(Recipe<?> recipe) {
            this.m_6640065(3, 3, -1, recipe, recipe.getIngredients().iterator(), 0);
        }

        @Override
        public void m_6235940(Iterator<Ingredient> iterator, int i, int j, int k, int l) {
            ItemStack[] itemStacks = iterator.next().getItems();
            if (itemStacks.length != 0) {
                this.f_4804666.add(new RecipeOverlay.RecipeButton.C_2850806(3 + l * 7, 3 + k * 7, itemStacks));
            }
        }

        @Override
        public void renderButton(int i, int j, float f) {
            Lighting.turnOnGui();
            GlStateManager.enableAlphaTest();
            RecipeOverlay.this.minecraft.getTextureManager().bind(RecipeOverlay.RECIPE_BOOK_LOCATION);
            int k = 152;
            if (!this.craftable) {
                k += 26;
            }

            int l = RecipeOverlay.this.f_8940071 ? 130 : 78;
            if (this.isHovered()) {
                l += 26;
            }

            this.drawTexture(this.x, this.y, k, l, this.width, this.height);

            for (RecipeOverlay.RecipeButton.C_2850806 c_2850806 : this.f_4804666) {
                GlStateManager.pushMatrix();
                float g = 0.42F;
                int m = (int)((this.x + c_2850806.f_4234612) / 0.42F - 3.0F);
                int n = (int)((this.y + c_2850806.f_6070111) / 0.42F - 3.0F);
                GlStateManager.scalef(0.42F, 0.42F, 1.0F);
                GlStateManager.enableLighting();
                RecipeOverlay.this.minecraft
                    .getItemRenderer()
                    .renderGuiItem(c_2850806.f_8180673[MathHelper.floor(RecipeOverlay.this.time / 30.0F) % c_2850806.f_8180673.length], m, n);
                GlStateManager.disableLighting();
                GlStateManager.popMatrix();
            }

            GlStateManager.disableAlphaTest();
            Lighting.turnOff();
        }

        @Environment(EnvType.CLIENT)
        public class C_2850806 {
            public final ItemStack[] f_8180673;
            public final int f_4234612;
            public final int f_6070111;

            public C_2850806(int i, int j, ItemStack[] itemStacks) {
                this.f_4234612 = i;
                this.f_6070111 = j;
                this.f_8180673 = itemStacks;
            }
        }
    }
}

