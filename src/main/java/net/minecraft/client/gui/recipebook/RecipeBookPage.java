package net.minecraft.client.gui.recipebook;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.RecipeCollection;
import net.minecraft.client.gui.overlay.RecipeOverlay;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.RecipeButton;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.unmapped.C_2731603;

@Environment(EnvType.CLIENT)
public class RecipeBookPage implements C_2731603 {
    private List<RecipeButton> buttons = Lists.newArrayList();
    private RecipeButton f_4615000;
    private RecipeButton hoveredButton;
    private RecipeOverlay overlay = new RecipeOverlay();
    private boolean f_6007226;
    private float f_1388242;
    private Minecraft minecraft;
    private List<C_2731603> f_6897864 = Lists.newArrayList();
    private List<RecipeShownListener> listeners = Lists.newArrayList();

    public void init(Minecraft minecraft) {
        this.minecraft = minecraft;
        this.overlay.m_2127482(this);
        this.overlay.m_9601453(this);
        this.buttons.clear();

        for (int i = 0; i < 20; i++) {
            RecipeButton recipeButton = new RecipeButton(0);
            this.buttons.add(recipeButton);
        }
    }

    public void addListener(RecipeBookGui recipeBookGui) {
        this.f_6897864.remove(recipeBookGui);
        this.f_6897864.add(recipeBookGui);
        this.listeners.remove(recipeBookGui);
        this.listeners.add(recipeBookGui);
    }

    public void m_5566077(List<RecipeCollection> list) {
        int i = 0;

        for (RecipeCollection recipeCollection : list) {
            RecipeButton recipeButton = this.buttons.get(i);
            recipeButton.visible = true;
            recipeButton.init(recipeCollection, recipeCollection.m_2841710());
            if (!recipeCollection.m_5219683().isEmpty()) {
                for (RecipeShownListener recipeShownListener : this.listeners) {
                    recipeShownListener.recipesShown(recipeCollection.m_5219683());
                }
            }

            i++;
        }

        for (int j = i; j < 20; j++) {
            this.buttons.get(j).visible = false;
        }
    }

    public void m_1680564(int i, int j, int k, int l, int m, int n, float f) {
        this.m_6606823(i, j);
        Lighting.turnOff();
        this.hoveredButton = null;

        for (RecipeButton recipeButton : this.buttons) {
            recipeButton.render(this.minecraft, m, n, f);
            if (recipeButton.visible && recipeButton.isHovered()) {
                this.hoveredButton = recipeButton;
            }
        }

        if (this.f_6007226) {
            this.f_1388242 += f;
            if (!this.overlay.isVisible() && this.f_1388242 > 12.0F && this.f_4615000 != null && this.f_4615000.getRecipes().m_4537944() > 1) {
                this.overlay.init(this.minecraft, this.f_4615000.getRecipes(), this.f_4615000.x, this.f_4615000.y, i + k / 2, j + 13 + l / 2);
            }
        }

        this.overlay.render(m, n, f);
    }

    private void m_6606823(int i, int j) {
        int k = i + 11;
        int l = k;
        int m = j + 31;
        int n = 0;

        for (RecipeButton recipeButton : this.buttons) {
            recipeButton.setPosition(l, m);
            l += 25;
            if (++n > 4) {
                m += 25;
                l = k;
                n = 0;
            }
        }
    }

    public void renderTooltip(int i, int j) {
        if (this.minecraft.screen != null && this.hoveredButton != null && !this.overlay.isVisible()) {
            this.minecraft.screen.renderTooltip(this.hoveredButton.getTooltip(this.minecraft), i, j);
        }
    }

    public boolean m_3370892(int i, int j, int k) {
        this.f_6007226 = true;
        this.f_4615000 = null;

        for (RecipeButton recipeButton : this.buttons) {
            if (this.m_1622321(i, j, recipeButton)) {
                this.f_4615000 = recipeButton;
                return true;
            }
        }

        return false;
    }

    private boolean m_1622321(int i, int j, ButtonWidget buttonWidget) {
        if (buttonWidget.mouseClicked(this.minecraft, i, j) && buttonWidget.active) {
            buttonWidget.playClickSound(this.minecraft.getSoundManager());
            RecipeButton recipeButton = (RecipeButton)buttonWidget;
            Recipe recipe = recipeButton.getRecipe();
            this.m_8341293(recipe, recipeButton.getRecipes().m_4537944(), recipeButton.getRecipes().m_9117256().contains(recipe));
            return true;
        } else {
            return false;
        }
    }

    public boolean m_9476541(boolean bl) {
        boolean bl2 = this.overlay.isVisible();
        this.overlay.setVisible(false);
        this.f_6007226 = false;
        this.f_1388242 = 0.0F;
        return bl2 && !bl;
    }

    @Override
    public void m_8341293(Recipe recipe, int i, boolean bl) {
        for (C_2731603 c_2731603 : this.f_6897864) {
            c_2731603.m_8341293(recipe, i, bl);
        }
    }
}

