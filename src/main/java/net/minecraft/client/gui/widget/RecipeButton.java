package net.minecraft.client.gui.widget;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nonnull;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.RecipeCollection;
import net.minecraft.client.gui.recipebook.RecipeShownListener;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.CraftingInventory;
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
        if (!recipeCollection.m_28401639().isEmpty()) {
            this.time = 15.0F;
        }
    }

    public void m_43050929(RecipeShownListener recipeShownListener) {
        this.f_76172479.add(recipeShownListener);
    }

    public RecipeCollection getRecipes() {
        return this.recipes;
    }

    public Recipe getRecipe(PlayerInventory playerInventory, CraftingInventory craftingInventory) {
        if (this.recipes.m_49283097().size() == 1) {
            return this.recipes.m_25069341().entrySet().iterator().next().getKey();
        }

        if (this.recipes.m_10611987()) {
            for (Recipe recipe : this.recipes.m_25069341().keySet()) {
                if (CraftingManager.m_89958009(playerInventory, craftingInventory, recipe)) {
                    return recipe;
                }
            }
        } else {
            for (Recipe recipe2 : this.recipes.m_25069341().keySet()) {
                if (CraftingManager.m_79338785(this.f_54862280, recipe2.getResult())) {
                    return recipe2;
                }
            }
        }

        return this.recipes.m_25069341().keySet().iterator().next();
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

            this.m_80540055();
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
            this.m_94136392(f);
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

