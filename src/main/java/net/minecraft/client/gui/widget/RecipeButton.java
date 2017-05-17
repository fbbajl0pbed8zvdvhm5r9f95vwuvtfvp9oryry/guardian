package net.minecraft.client.gui.widget;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nonnull;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.RecipeCollection;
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

    public RecipeButton(int i) {
        super(i, 0, 0, 25, 25, "");
    }

    public void init(RecipeCollection recipeCollection, boolean bl) {
        this.recipes = recipeCollection;
        this.f_11671125 = bl;
        this.f_54862280 = recipeCollection.m_64858846();
        if (!recipeCollection.m_28401639().isEmpty()) {
            this.time = 15.0F;
        }

        this.animationTime = 0.0F;
    }

    public RecipeCollection getRecipes() {
        return this.recipes;
    }

    public Recipe getRecipe() {
        List<Recipe> list = this.recipes.m_95202350();
        if (this.recipes.m_10611987()) {
            return this.recipes.m_68639197().get(0);
        }

        if (this.recipes.m_49283097().size() != 1) {
            for (Recipe recipe : list) {
                if (CraftingManager.m_79338785(this.f_54862280, recipe.getResult())) {
                    return recipe;
                }
            }
        }

        return list.iterator().next();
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
            int k = 29;
            int l = 206;
            if (!this.f_11671125) {
                k += 25;
            }

            if (this.recipes.m_20601995() > 1) {
                l += 25;
            }

            if (this.time > 0.0F) {
                float g = 1.0F + (float)Math.sin(this.time / 15.0F / 3.0F);
                GlStateManager.pushMatrix();
                GlStateManager.translatef(this.x + 8, this.y + 12, 0.0F);
                GlStateManager.scalef(1.25F / g, 1.25F / g, 1.0F);
                GlStateManager.translatef(-(this.x + 8), -(this.y + 12), 0.0F);
            }

            this.drawTexture(this.x, this.y, k, l, this.width, this.height);
            if (this.animationTime > 30.0F) {
                this.f_54862280 = this.recipes.m_64858846();
                this.animationTime = 0.0F;
            }

            this.animationTime += f;
            int m = 4;
            if (this.recipes.m_20601995() > 1 && this.recipes.m_49283097().size() == 1) {
                minecraft.getItemRenderer().renderGuiItem(this.f_54862280, this.x + m + 1, this.y + m + 1);
                m--;
            }

            minecraft.getItemRenderer().renderGuiItem(this.f_54862280, this.x + m, this.y + m);
            if (this.time > 0.0F) {
                GlStateManager.popMatrix();
                this.time -= f;
            }

            GlStateManager.enableLighting();
            Lighting.turnOff();
        }
    }

    public List<String> getTooltip(Minecraft minecraft) {
        if (minecraft.screen == null) {
            return Collections.emptyList();
        }

        List<String> list = minecraft.screen.getTooltip(this.f_54862280);
        if (this.recipes.m_20601995() > 1) {
            list.add(I18n.translate("gui.hold.moreRecipes"));
        }

        return list;
    }
}

