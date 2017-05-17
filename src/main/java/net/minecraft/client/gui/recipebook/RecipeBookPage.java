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
import net.minecraft.unmapped.C_81894418;

@Environment(EnvType.CLIENT)
public class RecipeBookPage implements C_81894418 {
    private List<RecipeButton> buttons = Lists.newArrayList();
    private RecipeButton f_56136958;
    private RecipeButton hoveredButton;
    private RecipeOverlay overlay = new RecipeOverlay();
    private boolean f_53669821;
    private float f_63364634;
    private Minecraft minecraft;
    private List<C_81894418> f_09197643 = Lists.newArrayList();
    private List<RecipeShownListener> listeners = Lists.newArrayList();

    public void init(Minecraft minecraft) {
        this.minecraft = minecraft;
        this.overlay.m_86820194(this);
        this.overlay.m_79749286(this);
        this.buttons.clear();

        for (int i = 0; i < 20; i++) {
            RecipeButton recipeButton = new RecipeButton(0);
            this.buttons.add(recipeButton);
        }
    }

    public void addListener(RecipeBookGui recipeBookGui) {
        this.f_09197643.remove(recipeBookGui);
        this.f_09197643.add(recipeBookGui);
        this.listeners.remove(recipeBookGui);
        this.listeners.add(recipeBookGui);
    }

    public void m_73260985(List<RecipeCollection> list) {
        int i = 0;

        for (RecipeCollection recipeCollection : list) {
            RecipeButton recipeButton = this.buttons.get(i);
            recipeButton.visible = true;
            recipeButton.init(recipeCollection, recipeCollection.m_10611987());
            if (!recipeCollection.m_28401639().isEmpty()) {
                for (RecipeShownListener recipeShownListener : this.listeners) {
                    recipeShownListener.recipesShown(recipeCollection.m_28401639());
                }
            }

            i++;
        }

        for (int j = i; j < 20; j++) {
            this.buttons.get(j).visible = false;
        }
    }

    public void m_08821286(int i, int j, int k, int l, int m, int n, float f) {
        this.m_60806014(i, j);
        Lighting.turnOff();
        this.hoveredButton = null;

        for (RecipeButton recipeButton : this.buttons) {
            recipeButton.render(this.minecraft, m, n, f);
            if (recipeButton.visible && recipeButton.isHovered()) {
                this.hoveredButton = recipeButton;
            }
        }

        if (this.f_53669821) {
            this.f_63364634 += f;
            if (!this.overlay.isVisible() && this.f_63364634 > 12.0F && this.f_56136958 != null && this.f_56136958.getRecipes().m_20601995() > 1) {
                this.overlay.init(this.minecraft, this.f_56136958.getRecipes(), this.f_56136958.x, this.f_56136958.y, i + k / 2, j + 13 + l / 2);
            }
        }

        this.overlay.render(m, n, f);
    }

    private void m_60806014(int i, int j) {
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

    public boolean m_32327283(int i, int j, int k) {
        this.f_53669821 = true;
        this.f_56136958 = null;

        for (RecipeButton recipeButton : this.buttons) {
            if (this.m_88688062(i, j, recipeButton)) {
                this.f_56136958 = recipeButton;
                return true;
            }
        }

        return false;
    }

    private boolean m_88688062(int i, int j, ButtonWidget buttonWidget) {
        if (buttonWidget.mouseClicked(this.minecraft, i, j) && buttonWidget.active) {
            buttonWidget.playClickSound(this.minecraft.getSoundManager());
            RecipeButton recipeButton = (RecipeButton)buttonWidget;
            Recipe recipe = recipeButton.getRecipe();
            this.m_11899004(recipe, recipeButton.getRecipes().m_20601995(), recipeButton.getRecipes().m_68639197().contains(recipe));
            return true;
        } else {
            return false;
        }
    }

    public boolean m_46302565(boolean bl) {
        boolean bl2 = this.overlay.isVisible();
        this.overlay.setVisible(false);
        this.f_53669821 = false;
        this.f_63364634 = 0.0F;
        return bl2 && !bl;
    }

    @Override
    public void m_11899004(Recipe recipe, int i, boolean bl) {
        for (C_81894418 c_81894418 : this.f_09197643) {
            c_81894418.m_11899004(recipe, i, bl);
        }
    }
}

