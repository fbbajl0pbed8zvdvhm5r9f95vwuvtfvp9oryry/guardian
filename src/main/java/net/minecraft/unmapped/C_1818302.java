package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.RecipeCollection;
import net.minecraft.client.gui.overlay.RecipeOverlay;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.RecipeButton;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.ToggleButton;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.language.Language;
import net.minecraft.client.resource.language.LanguageManager;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;

@Environment(EnvType.CLIENT)
public class C_1818302 {
    private static final Identifier f_2223958 = new Identifier("textures/gui/recipe_book.png");
    private int f_9031936;
    private int f_5940924;
    private boolean f_3963856;
    private ToggleButton f_2410203;
    private ToggleButton f_8064846;
    private ToggleButton f_6931933;
    private List<ButtonWidget> f_7481374 = Lists.newArrayList();
    private List<RecipeButton> f_8498100 = Lists.newArrayList();
    private int f_1754676;
    private CraftingInventory f_4874165;
    private RecipeButton f_8007743;
    private RecipeButton f_7003486;
    private TextFieldWidget f_1552859;
    private String f_6387545 = "";
    private String f_3751951 = "";
    private RecipeOverlay f_7030661 = new RecipeOverlay();
    private int f_5876989;
    private Minecraft f_2490610;
    private TextRenderer f_7549667;
    private LinkedList<RecipeCollection> f_8900461 = Lists.newLinkedList();
    private List<C_2731603> f_7965297 = Lists.newArrayList();

    public void m_4821786(C_5487241 c_5487241, Minecraft minecraft, TextRenderer textRenderer, CraftingInventory craftingInventory, int i, int j) {
        this.f_2490610 = minecraft;
        this.f_7549667 = textRenderer;
        this.f_4874165 = craftingInventory;
        this.f_8498100.clear();
        this.f_7481374.clear();
        this.f_7030661.m_2127482(c_5487241);
        this.f_7030661.m_9601453(c_5487241);
        this.f_2410203 = new ToggleButton(0, i + 93, j + 137, 12, 17, false);
        this.f_2410203.setTexture(1, 208, 13, 18, f_2223958);
        this.f_7481374.add(this.f_2410203);
        this.f_8064846 = new ToggleButton(1, i + 38, j + 137, 12, 17, true);
        this.f_8064846.setTexture(1, 208, 13, 18, f_2223958);
        this.f_7481374.add(this.f_8064846);
        this.f_6931933 = new ToggleButton(3, i + 110, j + 12, 26, 16, minecraft.player.getRecipeBook().isFilteringCraftable());
        this.f_6931933.setTexture(152, 41, 28, 18, f_2223958);
        this.f_7481374.add(this.f_6931933);
        this.f_1552859 = new TextFieldWidget(2, textRenderer, i + 25, j + 14, 89, textRenderer.fontHeight + 5);
        this.f_1552859.setMaxLength(15);
        this.f_1552859.setHasBorder(false);
        this.f_1552859.setVisible(true);
        this.f_1552859.setEditableColor(16777215);

        for (int k = 0; k < 20; k++) {
            RecipeButton recipeButton = new RecipeButton(5);
            recipeButton.m_6547463(c_5487241);
            this.f_8498100.add(recipeButton);
        }
    }

    public void m_5067540(C_2731603 c_2731603) {
        this.f_7965297.add(c_2731603);
    }

    public void m_2296125(C_2731603 c_2731603) {
        this.f_7965297.remove(c_2731603);
    }

    public void m_4037640() {
        this.f_5940924 = 0;
    }

    public void m_0799468(List<RecipeCollection> list) {
        this.m_4814668(list, true);
        this.m_5167023(true);
    }

    private void m_5167023(boolean bl) {
        int i = this.m_5627093(bl);
        if (this.f_1754676 != i) {
            this.m_4971037(i);
            if (this.f_9031936 < this.f_5940924 + 1) {
                this.f_5940924 = this.f_9031936 - 1;
                this.m_4971037(this.m_5627093(false));
            }
        }

        this.m_5901440();
    }

    private int m_5627093(boolean bl) {
        List<RecipeCollection> list = Lists.newArrayList();
        int i = this.f_5940924 * 20;
        int j = 0;
        int k = 0;

        for (RecipeCollection recipeCollection : this.f_8900461) {
            if (bl) {
                this.m_7698524(recipeCollection);
            }

            if (!this.f_2490610.player.getRecipeBook().isFilteringCraftable() || recipeCollection.m_2841710()) {
                k++;
                if (j < i) {
                    j++;
                } else if (k - i <= 20) {
                    list.add(recipeCollection);
                }
            }
        }

        for (int l = 0; l < 20; l++) {
            if (l < list.size()) {
                RecipeCollection recipeCollection2 = list.get(l);
                RecipeButton recipeButton = this.f_8498100.get(l);
                recipeButton.visible = true;
                recipeButton.init(recipeCollection2, recipeCollection2.m_2841710());
            } else {
                this.f_8498100.get(l).visible = false;
            }
        }

        return k;
    }

    private void m_4814668(List<RecipeCollection> list, boolean bl) {
        if (this.f_6387545.equals("") || !this.f_6387545.contains(this.f_3751951) || bl) {
            this.f_8900461.clear();
            this.f_8900461.addAll(list);
        }

        Iterator<RecipeCollection> iterator = this.f_8900461.iterator();

        while (iterator.hasNext()) {
            RecipeCollection recipeCollection = iterator.next();
            if (!this.m_4617642(recipeCollection.m_8524898(), this.f_6387545)) {
                iterator.remove();
            }
        }
    }

    private void m_4971037(int i) {
        this.f_1754676 = i;
        this.f_9031936 = i < 20 ? 1 : (int)Math.ceil(i / 20.0);
    }

    private void m_5283435() {
        this.f_6387545 = this.f_1552859.getText().toLowerCase(Locale.ROOT);
        this.m_7699280(this.f_6387545);
        if (!this.f_6387545.equals(this.f_3751951)) {
            this.f_5940924 = 0;
        }
    }

    private void m_7699280(String string) {
        if ("excitedze".equals(string)) {
            LanguageManager languageManager = this.f_2490610.getLanguageManager();
            Language language = languageManager.getLanguage("en_pt");
            languageManager.setLanguage(language);
            this.f_2490610.options.language = language.getCode();
            this.f_2490610.reloadResources();
            this.f_7549667.setUnicode(this.f_2490610.getLanguageManager().isUnicode() || this.f_2490610.options.forceUnicodeFont);
            this.f_7549667.setBidirectional(languageManager.isBidirectional());
            this.f_2490610.options.save();
        }
    }

    private boolean m_4617642(ItemStack itemStack, String string) {
        boolean bl = false;

        for (String string2 : itemStack.getTooltip(this.f_2490610.player, this.f_2490610.options.advancedItemTooltips)) {
            String string3 = Formatting.strip(string2);
            if (string3 != null && string3.toLowerCase(Locale.ROOT).contains(string)) {
                bl = true;
                break;
            }
        }

        return bl;
    }

    private void m_7698524(RecipeCollection recipeCollection) {
        recipeCollection.m_9117256().clear();

        for (Recipe recipe : recipeCollection.m_9458892()) {
            if (CraftingManager.m_5595858(this.f_2490610.player.inventory, this.f_4874165, recipe)) {
                recipeCollection.m_8245161(recipe);
            }
        }
    }

    public void m_7314872(int i, int j, int k, int l, int m, int n, float f) {
        String string = this.f_5940924 + 1 + "/" + Math.max(this.f_9031936, 1);
        int o = this.f_7549667.getWidth(string);
        this.f_7549667.draw(string, i - o / 2 + k / 2, j + 141, -1);
        this.m_3337166(i, j);
        Lighting.turnOff();
        GlStateManager.enableDepthTest();
        this.f_7003486 = null;

        for (ButtonWidget buttonWidget : this.f_7481374) {
            buttonWidget.render(this.f_2490610, m, n, f);
        }

        for (RecipeButton recipeButton : this.f_8498100) {
            recipeButton.render(this.f_2490610, m, n, f);
            if (recipeButton.isHovered()) {
                this.f_7003486 = recipeButton;
            }
        }

        this.f_1552859.render();
        if (this.f_3963856) {
            this.f_5876989++;
            if (!this.f_7030661.isVisible() && this.f_5876989 > 10 && this.f_8007743 != null && this.f_8007743.getRecipes().m_4537944() > 1) {
                this.f_7030661.init(this.f_2490610, this.f_8007743.getRecipes(), this.f_8007743.x, this.f_8007743.y, i + k / 2, j + 13 + l / 2);
            }
        }

        this.f_7030661.render(m, n);
    }

    private void m_3337166(int i, int j) {
        int k = i + 11;
        int l = k;
        int m = j + 31;
        int n = 0;

        for (RecipeButton recipeButton : this.f_8498100) {
            recipeButton.setPosition(l, m);
            l += 25;
            if (++n > 4) {
                m += 25;
                l = k;
                n = 0;
            }
        }
    }

    public void m_6091207(int i, int j) {
        if (this.f_2490610.screen != null && this.f_7003486 != null && !this.f_7030661.isVisible()) {
            this.f_2490610.screen.renderTooltip(this.f_7003486.getTooltip(this.f_2490610), i, j);
        }

        if (this.f_6931933.isHovered()) {
            String string = I18n.translate(this.f_6931933.isToggled() ? "gui.toggleRecipes.craftable" : "gui.toggleRecipes.all");
            this.f_2490610.screen.renderTooltip(string, i, j);
        }
    }

    public void m_1750104(int i, int j, int k) {
        this.f_3963856 = true;
        this.f_8007743 = null;
        this.f_1552859.mouseClicked(i, j, k);
        if (k == 0) {
            for (ButtonWidget buttonWidget : this.f_7481374) {
                if (this.m_1235123(i, j, buttonWidget)) {
                    return;
                }
            }

            for (RecipeButton recipeButton : this.f_8498100) {
                if (this.m_1235123(i, j, recipeButton)) {
                    this.f_8007743 = recipeButton;
                    return;
                }
            }
        }
    }

    private boolean m_1235123(int i, int j, ButtonWidget buttonWidget) {
        if (buttonWidget.mouseClicked(this.f_2490610, i, j)) {
            buttonWidget.playClickSound(this.f_2490610.getSoundManager());
            this.m_4214974(buttonWidget);
            return true;
        } else {
            return false;
        }
    }

    public boolean m_6113543(boolean bl) {
        boolean bl2 = this.f_7030661.isVisible();
        this.f_7030661.setVisible(false);
        this.f_3963856 = false;
        this.f_5876989 = 0;
        return bl2 && !bl;
    }

    public boolean m_1150703(char c, int i, List<RecipeCollection> list) {
        if (i == 1 && this.f_1552859.isFocused()) {
            this.f_1552859.setFocused(false);
            return true;
        } else if (this.f_1552859.keyPressed(c, i)) {
            this.m_5283435();
            this.m_4814668(list, false);
            this.m_5167023(false);
            this.f_3751951 = this.f_1552859.getText().toLowerCase(Locale.ROOT);
            return true;
        } else {
            return false;
        }
    }

    private void m_5901440() {
        this.f_2410203.visible = this.f_5940924 < this.f_9031936 - 1;
        this.f_8064846.visible = this.f_5940924 > 0;
    }

    private void m_4214974(ButtonWidget buttonWidget) {
        if (buttonWidget.active) {
            if (buttonWidget.id == 0) {
                this.f_5940924++;
            } else if (buttonWidget.id == 1) {
                this.f_5940924--;
            } else {
                if (buttonWidget.id == 5) {
                    RecipeButton recipeButton = (RecipeButton)buttonWidget;

                    for (C_2731603 c_2731603 : this.f_7965297) {
                        c_2731603.m_8341293(recipeButton.getRecipe(this.f_2490610.player.inventory, this.f_4874165), recipeButton.getRecipes().m_4537944());
                    }

                    return;
                }

                if (buttonWidget.id == 3) {
                    this.f_2490610.player.getRecipeBook().setFilteringCraftable(!this.f_2490610.player.getRecipeBook().isFilteringCraftable());
                    this.f_6931933.setToggled(this.f_2490610.player.getRecipeBook().isFilteringCraftable());
                    C_5487241.m_1354677(this.f_2490610);
                }
            }

            this.m_5167023(false);
        }
    }
}

