package net.minecraft.client.gui.widget;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.RecipeCollection;
import net.minecraft.client.crafting.ClientRecipeBook;
import net.minecraft.client.gui.recipebook.RecipeBookGui;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class RecipeBookTabButton extends ToggleButton {
    private final CreativeModeTab tab;
    private float animationTime;

    public RecipeBookTabButton(int i, CreativeModeTab creativeModeTab) {
        super(i, 0, 0, 35, 27, false);
        this.tab = creativeModeTab;
        this.setTexture(153, 2, 35, 0, RecipeBookGui.RECIPE_BOOK_LOCATION);
    }

    public void startAnimation(Minecraft minecraft) {
        ClientRecipeBook clientRecipeBook = minecraft.player.getRecipeBook();
        List<RecipeCollection> list = clientRecipeBook.getResultsForGroup(this.tab);
        if (list != null) {
            for (RecipeCollection recipeCollection : list) {
                for (Recipe recipe : recipeCollection.getRecipes(clientRecipeBook.isFilteringCraftable())) {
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
                GlStateManager.pushMatrix();
                GlStateManager.translatef(this.x + 8, this.y + 12, 0.0F);
                GlStateManager.scalef(1.0F, g, 1.0F);
                GlStateManager.translatef(-(this.x + 8), -(this.y + 12), 0.0F);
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

            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawTexture(m, this.y, k, l, this.width, this.height);
            GlStateManager.enableDepthTest();
            Lighting.turnOnGui();
            GlStateManager.disableLighting();
            this.renderIcon(minecraft.getItemRenderer());
            GlStateManager.enableLighting();
            Lighting.turnOff();
            if (this.animationTime > 0.0F) {
                GlStateManager.popMatrix();
                this.animationTime -= f;
            }
        }
    }

    private void renderIcon(ItemRenderer itemRenderer) {
        ItemStack itemStack = this.tab.getIcon();
        if (this.tab == CreativeModeTab.TOOLS) {
            itemRenderer.renderGuiItem(itemStack, this.x + 3, this.y + 5);
            itemRenderer.renderGuiItem(CreativeModeTab.COMBAT.getIcon(), this.x + 14, this.y + 5);
        } else if (this.tab == CreativeModeTab.MISC) {
            itemRenderer.renderGuiItem(itemStack, this.x + 3, this.y + 5);
            itemRenderer.renderGuiItem(CreativeModeTab.FOOD.getIcon(), this.x + 14, this.y + 5);
        } else {
            itemRenderer.renderGuiItem(itemStack, this.x + 9, this.y + 5);
        }
    }

    public CreativeModeTab getTab() {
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

