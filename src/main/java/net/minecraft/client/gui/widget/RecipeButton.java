package net.minecraft.client.gui.widget;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nonnull;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.RecipeCollection;
import net.minecraft.client.gui.recipebook.RecipeShownListener;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class RecipeButton extends ButtonWidget {
    private static final Identifier RECIPE_BOOK_LOCATION = new Identifier("textures/gui/recipe_book.png");
    private RecipeCollection recipes;
    private boolean f_11671125;
    private ItemStack f_54862280;
    private float animationTime;
    private float time;
    private List<RecipeShownListener> f_76172479 = Lists.newArrayList();

    public RecipeButton(int i, RecipeCollection recipeCollection, boolean bl) {
        super(i, 0, 0, 25, 25, "");
        this.recipes = recipeCollection;
        this.f_11671125 = bl;
        this.f_54862280 = recipeCollection.m_64858846();
        if (recipeCollection.m_28401639().size() > 0) {
            this.time = 15.0F;
        }
    }

    public void m_43050929(RecipeShownListener recipeShownListener) {
        this.f_76172479.add(recipeShownListener);
    }

    public RecipeCollection getRecipes() {
        return this.recipes;
    }

    public Recipe getRecipe() {
        return this.recipes.m_49283097().size() == 1
            ? this.recipes.m_25069341().entrySet().iterator().next().getKey()
            : CraftingManager.getInstance().m_10664309(this.f_54862280).get(0);
    }

    public void setPosition(int i, int j) {
        this.x = i;
        this.y = j;
    }

    @Override
    public void render(@Nonnull Minecraft minecraft, int i, int j, float f) {
        if (this.visible) {
            this.hovered = i >= this.x && j >= this.y && i < this.x + this.width && j < this.y + this.height;
            Lighting.turnOnGui();
            minecraft.getTextureManager().bind(RECIPE_BOOK_LOCATION);
            GlStateManager.disableLighting();
            GlStateManager.disableDepthTest();
            int k = 29;
            int l = 206;
            if (!this.f_11671125) {
                k += 25;
            }

            if (this.recipes.m_25069341().size() > 1) {
                l += 25;
            }

            this.m_80540055();
            this.drawTexture(this.x, this.y, k, l, this.width, this.height);
            if (this.animationTime > 30.0F) {
                this.f_54862280 = this.recipes.m_64858846();
                this.animationTime = 0.0F;
            }

            this.animationTime += f;
            GlStateManager.enableDepthTest();
            int m = 4;
            if (this.recipes.m_25069341().size() > 1 && this.recipes.m_49283097().size() == 1) {
                GlStateManager.disableLighting();
                minecraft.getItemRenderer().renderGuiItem(this.f_54862280, this.x + m + 1, this.y + m + 1);
                m--;
                GlStateManager.enableLighting();
            }

            GlStateManager.disableLighting();
            minecraft.getItemRenderer().renderGuiItem(this.f_54862280, this.x + m, this.y + m);
            this.m_94136392(f);
            GlStateManager.enableLighting();
            Lighting.turnOff();
        }
    }

    public void m_49028703(TextRenderer textRenderer) {
        Lighting.turnOnGui();
        GlStateManager.disableDepthTest();
        GlStateManager.depthFunc(515);
        String string = this.f_54862280.getHoverName();
        int i = textRenderer.getWidth(string);
        int j = this.x;
        int k = this.y;
        if (this.recipes.m_25069341().size() > 1) {
            String string2 = I18n.translate("gui.hold.moreRecipes");
            int l = textRenderer.splitAndGetHeight(string2, i);
            this.fillGradient(j - 3, k - 3, j + i + 3, k + l + 3 + 12, -1073741824, -1073741824);
            textRenderer.splitAndDraw(string2, j, k + 12, i, -6250336);
        } else {
            this.fillGradient(j - 3, k - 3, j + i + 3, k + 10, -1073741824, -1073741824);
        }

        textRenderer.drawWithShadow(string, j, k, -1);
        Lighting.turnOff();
        GlStateManager.enableDepthTest();
    }

    private void m_94136392(float f) {
        if (this.time > 0.0F) {
            GlStateManager.popMatrix();
            this.time -= f;
        } else if (this.time <= 0.0F && this.time > -100.0F) {
            this.time = -100.0F;
        }
    }

    private void m_80540055() {
        if (this.time > 0.0F) {
            float f = 1.0F + (float)Math.sin(this.time / 15.0F / 3.0F);
            GlStateManager.pushMatrix();
            GlStateManager.translatef(this.x + 8, this.y + 12, 0.0F);
            GlStateManager.scalef(1.25F / f, 1.25F / f, 1.0F);
            GlStateManager.translatef(-(this.x + 8), -(this.y + 12), 0.0F);

            for (RecipeShownListener recipeShownListener : this.f_76172479) {
                for (Identifier identifier : this.recipes.m_28401639()) {
                    recipeShownListener.recipesShown(identifier);
                }
            }
        }
    }
}

