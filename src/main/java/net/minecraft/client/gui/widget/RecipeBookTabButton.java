package net.minecraft.client.gui.widget;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.RecipeCollection;
import net.minecraft.client.crafting.ClientRecipeBook;
import net.minecraft.client.crafting.RecipeBookGroup;
import net.minecraft.client.gui.recipebook.RecipeBookGui;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.inventory.menu.AbstractRecipeMenu;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class RecipeBookTabButton extends ToggleButton {
    private final RecipeBookGroup tab;
    private float animationTime;

    public RecipeBookTabButton(int i, RecipeBookGroup recipeBookGroup) {
        super(i, 0, 0, 35, 27, false);
        this.tab = recipeBookGroup;
        this.setTexture(153, 2, 35, 0, RecipeBookGui.RECIPE_BOOK_LOCATION);
    }

    public void startAnimation(Minecraft minecraft) {
        ClientRecipeBook clientRecipeBook = minecraft.player.getRecipeBook();
        List<RecipeCollection> list = clientRecipeBook.getResultsForGroup(this.tab);
        if (minecraft.player.menu instanceof AbstractRecipeMenu) {
            for (RecipeCollection recipeCollection : list) {
                for (Recipe recipe : recipeCollection.getRecipes(clientRecipeBook.isFilteringCraftable((AbstractRecipeMenu)minecraft.player.menu))) {
                    if (clientRecipeBook.willHighlight(recipe)) {
                        this.animationTime = 15.0F;
                        return;
                    }
                }
            }
        }
    }

    @Override
    public void render(int i, int j, float f) {
        if (this.visible) {
            if (this.animationTime > 0.0F) {
                float g = 1.0F + 0.1F * (float)Math.sin(this.animationTime / 15.0F * (float) Math.PI);
                GlStateManager.m_55305366();
                GlStateManager.m_36201038(this.x + 8, this.y + 12, 0.0F);
                GlStateManager.m_77345436(1.0F, g, 1.0F);
                GlStateManager.m_36201038(-(this.x + 8), -(this.y + 12), 0.0F);
            }

            this.hovered = i >= this.x && j >= this.y && i < this.x + this.width && j < this.y + this.height;
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.getTextureManager().bind(this.textureLocation);
            GlStateManager.disableDepthTest();
            int k = this.x;
            int l = this.y;
            if (this.on) {
                k += this.width;
            }

            if (this.hovered) {
                l += this.height;
            }

            int m = this.x;
            if (this.on) {
                m -= 2;
            }

            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawTexture(m, this.y, k, l, this.width, this.height);
            GlStateManager.enableDepthTest();
            Lighting.turnOnGui();
            GlStateManager.disableLighting();
            this.renderIcon(minecraft.getItemRenderer());
            GlStateManager.enableLighting();
            Lighting.turnOff();
            if (this.animationTime > 0.0F) {
                GlStateManager.m_23590488();
                this.animationTime -= f;
            }
        }
    }

    private void renderIcon(ItemRenderer itemRenderer) {
        List<ItemStack> list = this.tab.getIcons();
        int i = this.on ? -2 : 0;
        if (list.size() == 1) {
            itemRenderer.renderGuiItem(list.get(0), this.x + 9 + i, this.y + 5);
        } else if (list.size() == 2) {
            itemRenderer.renderGuiItem(list.get(0), this.x + 3 + i, this.y + 5);
            itemRenderer.renderGuiItem(list.get(1), this.x + 14 + i, this.y + 5);
        }
    }

    public RecipeBookGroup getTab() {
        return this.tab;
    }

    public boolean updateVisibility(ClientRecipeBook clientRecipeBook) {
        List<RecipeCollection> list = clientRecipeBook.getResultsForGroup(this.tab);
        this.visible = false;
        if (list != null) {
            for (RecipeCollection recipeCollection : list) {
                if (recipeCollection.hasKnownRecipes() && recipeCollection.hasFittingRecipes()) {
                    this.visible = true;
                    break;
                }
            }
        }

        return this.visible;
    }
}

