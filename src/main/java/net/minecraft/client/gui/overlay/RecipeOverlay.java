package net.minecraft.client.gui.overlay;

import com.google.common.collect.Lists;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nonnull;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.RecipeCollection;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_81894418;

@Environment(EnvType.CLIENT)
public class RecipeOverlay extends GuiElement {
    private static final Identifier RECIPE_BOOK_LOCATION = new Identifier("textures/gui/recipe_book.png");
    private List<RecipeOverlay.RecipeButton> buttons = Lists.newArrayList();
    private List<C_81894418> f_73041589 = Lists.newArrayList();
    private RecipeOverlay.RecipeButton lastClickedRecipe;
    private boolean visible;
    private int x;
    private int y;
    private Minecraft minecraft;

    public void init(Minecraft minecraft, RecipeCollection recipeCollection, int i, int j, int k, int l) {
        this.minecraft = minecraft;
        int m = recipeCollection.m_20601995();
        int n = (int)Math.ceil(m / 4.0F);
        this.x = i;
        this.y = j;

        while (this.x < k - 56 - 14) {
            this.x += 14;
        }

        while (this.x + Math.min(m, 4) * 28 > k + 56 + 14) {
            this.x -= 14;
        }

        while (this.y < l - 84 - 14) {
            this.y += 14;
        }

        while (this.y + n * 28 > l + 84) {
            this.y -= 14;
        }

        this.visible = true;
        this.buttons.clear();
        int o = 6;
        int p = 0;

        for (Entry<Recipe, Boolean> entry : this.m_21805919(recipeCollection.m_25069341())) {
            this.buttons.add(new RecipeOverlay.RecipeButton(this.x + 5 + p * 27, this.y + o, entry.getKey(), entry.getValue()));
            if (++p == 4) {
                o += 27;
                p = 0;
            }
        }

        if (!this.buttons.isEmpty()) {
            this.lastClickedRecipe = this.buttons.get(0);
        }
    }

    @Nonnull
    public List<Entry<Recipe, Boolean>> m_21805919(Map<Recipe, Boolean> map) {
        List<Entry<Recipe, Boolean>> list = Lists.newArrayList(map.entrySet());
        list.sort(new Comparator<Entry<Recipe, Boolean>>() {
            public int compare(Entry<Recipe, Boolean> entry, Entry<Recipe, Boolean> entry2) {
                return -entry.getValue().compareTo(entry2.getValue());
            }
        });
        return list;
    }

    public void m_79749286(C_81894418 c_81894418) {
        this.f_73041589.add(c_81894418);
    }

    public void m_86820194(C_81894418 c_81894418) {
        this.f_73041589.remove(c_81894418);
    }

    public void render(int i, int j) {
        if (this.visible) {
            Lighting.turnOnGui();
            GlStateManager.disableDepthTest();
            GlStateManager.enableBlend();
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.minecraft.getTextureManager().bind(RECIPE_BOOK_LOCATION);
            int k = Math.min(this.buttons.size(), 4);
            int l = (int)Math.ceil(this.buttons.size() / 4.0F);
            int m = 27;
            int n = 4;
            int o = 82;
            int p = 208;
            this.drawOverlay(k, l, 27, 4, 82, 208);
            GlStateManager.disableBlend();
            GlStateManager.enableDepthTest();
            Lighting.turnOff();
            boolean bl = false;

            for (RecipeOverlay.RecipeButton recipeButton : this.buttons) {
                recipeButton.m_32102188(this.minecraft, i, j);
                if (recipeButton.f_73419249) {
                    this.m_68965344(recipeButton);
                    bl = true;
                }
            }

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

    public void m_73575187(int i, int j, int k) {
        if (this.visible) {
            this.visible = false;
        }
    }

    private void m_68965344(RecipeOverlay.RecipeButton recipeButton) {
        if (recipeButton.f_70561173) {
            if (this.lastClickedRecipe == null || this.lastClickedRecipe.recipe != recipeButton.recipe) {
                this.lastClickedRecipe = recipeButton;

                for (C_81894418 c_81894418 : this.f_73041589) {
                    c_81894418.m_11899004(recipeButton.recipe);
                }
            }
        }
    }

    public boolean isVisible() {
        return this.visible;
    }

    @Environment(EnvType.CLIENT)
    class RecipeButton {
        private Recipe recipe;
        private boolean craftable;
        private int f_92489182;
        private int f_03876290;
        private int f_86734128;
        private int f_50760092;
        private boolean f_70561173 = true;
        private boolean f_73419249;

        public RecipeButton(int i, int j, Recipe recipe, boolean bl) {
            this.f_92489182 = 26;
            this.f_03876290 = 26;
            this.recipe = recipe;
            this.f_86734128 = i;
            this.f_50760092 = j;
            this.craftable = bl;
        }

        public void m_32102188(@Nonnull Minecraft minecraft, int i, int j) {
            if (this.f_70561173) {
                Lighting.turnOnGui();
                GlStateManager.disableDepthTest();
                GlStateManager.enableAlphaTest();
                minecraft.getTextureManager().bind(RecipeOverlay.RECIPE_BOOK_LOCATION);
                this.f_73419249 = i >= this.f_86734128
                    && j >= this.f_50760092
                    && i < this.f_86734128 + this.f_92489182
                    && j < this.f_50760092 + this.f_03876290;
                int k = 152;
                int l = 77;
                if (!this.craftable) {
                    k += 29;
                }

                if (this.f_73419249) {
                    l += 29;
                }

                RecipeOverlay.this.drawTexture(this.f_86734128, this.f_50760092, k, l, 26, 26);
                int m = 4;
                int n = -1;
                int o = 0;

                for (ItemStack itemStack : this.recipe.getIngredients()) {
                    if (++n > 2) {
                        n = 0;
                        m = 4 + ++o * 7;
                    }

                    if (!itemStack.isEmpty()) {
                        ItemStack itemStack2 = itemStack.copy();
                        if (itemStack2.getMetadata() == 32767) {
                            itemStack2.setDamage(0);
                        }

                        int p = 4 + n * 7;
                        GlStateManager.pushMatrix();
                        float f = 0.42F;
                        int q = (int)((this.f_86734128 + p) / 0.42F - 3.0F);
                        int r = (int)((this.f_50760092 + m) / 0.42F - 3.0F);
                        GlStateManager.scalef(0.42F, 0.42F, 1.0F);
                        GlStateManager.enableLighting();
                        minecraft.getItemRenderer().renderGuiItem(itemStack2, q, r);
                        GlStateManager.disableLighting();
                        GlStateManager.popMatrix();
                    }
                }

                GlStateManager.enableDepthTest();
                GlStateManager.disableAlphaTest();
                Lighting.turnOff();
            }
        }
    }
}

