package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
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
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.language.Language;
import net.minecraft.client.resource.language.LanguageManager;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.network.packet.c2s.play.RecipeBookUpdateC2SPacket;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_20912137 {
    private static final Identifier f_16655594 = new Identifier("textures/gui/recipe_book.png");
    private int f_70437117;
    private int f_33142219;
    private boolean f_67646745;
    private ToggleButton f_80683195;
    private ToggleButton f_13722468;
    private ToggleButton f_99499521;
    private List<ButtonWidget> f_66594192 = Lists.newArrayList();
    private List<RecipeButton> f_67371668 = Lists.newArrayList();
    private int f_98992105;
    private CraftingInventory f_98077434;
    private RecipeButton f_55023972;
    private RecipeButton f_77792284;
    private TextFieldWidget f_80636731;
    private String f_31978231 = "";
    private String f_48896762 = "";
    private RecipeOverlay f_71075126 = new RecipeOverlay();
    private int f_46133286;
    private Minecraft f_17749554;
    private TextRenderer f_40908795;
    private Map<String, Integer> f_59116126 = Maps.newHashMap();
    private List<C_81894418> f_93378816 = Lists.newArrayList();

    public void m_79681952(C_04160649 c_04160649, Minecraft minecraft, TextRenderer textRenderer, CraftingInventory craftingInventory, int i, int j) {
        this.f_17749554 = minecraft;
        this.f_40908795 = textRenderer;
        this.f_98077434 = craftingInventory;
        this.f_67371668.clear();
        this.f_66594192.clear();
        this.f_71075126.m_86820194(c_04160649);
        this.f_71075126.m_79749286(c_04160649);
        this.f_80683195 = new ToggleButton(0, i + 93, j + 137, 12, 17, false);
        this.f_80683195.setTexture(1, 208, 13, 18, f_16655594);
        this.f_66594192.add(this.f_80683195);
        this.f_13722468 = new ToggleButton(1, i + 38, j + 137, 12, 17, true);
        this.f_13722468.setTexture(1, 208, 13, 18, f_16655594);
        this.f_66594192.add(this.f_13722468);
        this.f_99499521 = new ToggleButton(3, i + 110, j + 12, 26, 16, minecraft.player.getRecipeBook().isFilteringCraftable());
        this.f_99499521.setTexture(152, 41, 28, 18, f_16655594);
        this.f_66594192.add(this.f_99499521);
        this.f_80636731 = new TextFieldWidget(2, textRenderer, i + 25, j + 14, 89, textRenderer.fontHeight + 5);
        this.f_80636731.setMaxLength(15);
        this.f_80636731.setHasBorder(false);
        this.f_80636731.setVisible(true);
        this.f_80636731.setEditableColor(16777215);

        for (int k = 0; k < 20; k++) {
            RecipeButton recipeButton = new RecipeButton(5);
            recipeButton.m_43050929(c_04160649);
            this.f_67371668.add(recipeButton);
        }
    }

    public void m_09194759(C_81894418 c_81894418) {
        this.f_93378816.add(c_81894418);
    }

    public void m_28415611(C_81894418 c_81894418) {
        this.f_93378816.remove(c_81894418);
    }

    public void m_14984437() {
        this.f_33142219 = 0;
    }

    public void m_85790527(CreativeModeTab creativeModeTab, List<RecipeCollection> list, Map<CreativeModeTab, Map<String, Integer>> map) {
        this.m_88084310(map, creativeModeTab, true);
        this.m_10861144(true, list);
    }

    private void m_10861144(boolean bl, List<RecipeCollection> list) {
        int i = this.m_44416721(list, bl);
        if (this.f_98992105 != i) {
            this.m_12182777(i);
            if (this.f_70437117 < this.f_33142219 + 1) {
                this.f_33142219 = this.f_70437117 - 1;
                this.m_12182777(this.m_44416721(list, false));
            }
        }

        this.f_80683195.visible = this.f_33142219 < this.f_70437117 - 1;
        this.f_13722468.visible = this.f_33142219 > 0;
    }

    private int m_44416721(List<RecipeCollection> list, boolean bl) {
        int i = this.f_33142219 * 20;
        int j = 0;
        int k = 0;
        int l = 0;

        for (RecipeCollection recipeCollection : list) {
            boolean bl2 = false;

            for (Recipe recipe : recipeCollection.m_95202350()) {
                if (this.f_59116126.values().contains(CraftingManager.getId(recipe))) {
                    bl2 = true;
                    break;
                }
            }

            if (bl2) {
                if (bl) {
                    this.m_30731982(recipeCollection);
                }

                if (!this.f_17749554.player.getRecipeBook().isFilteringCraftable() || recipeCollection.m_10611987()) {
                    k++;
                    if (j < i) {
                        j++;
                    } else if (k - i <= 20) {
                        RecipeButton recipeButton = this.f_67371668.get(l);
                        recipeButton.visible = true;
                        recipeButton.init(recipeCollection, recipeCollection.m_10611987());
                        l++;
                    }
                }
            }
        }

        for (int m = l; m < 20; m++) {
            this.f_67371668.get(m).visible = false;
        }

        return k;
    }

    private void m_88084310(Map<CreativeModeTab, Map<String, Integer>> map, CreativeModeTab creativeModeTab, boolean bl) {
        if (bl || this.f_31978231.isEmpty() && this.f_59116126.size() != map.size()) {
            this.f_59116126.clear();
            this.f_59116126.putAll(map.get(creativeModeTab));
        }

        if (!this.f_31978231.isEmpty()) {
            if (this.f_31978231.contains(this.f_48896762)) {
                Iterator<Entry<String, Integer>> iterator = this.f_59116126.entrySet().iterator();

                while (iterator.hasNext()) {
                    Entry<String, Integer> entry = iterator.next();
                    String string = entry.getKey();
                    if (!string.contains(this.f_31978231)) {
                        iterator.remove();
                    }
                }
            } else if (!this.f_31978231.contains(this.f_48896762)) {
                this.f_59116126.clear();
                Map<String, Integer> map2 = map.get(creativeModeTab);

                for (String string2 : map2.keySet()) {
                    if (string2.contains(this.f_31978231)) {
                        this.f_59116126.put(string2, map2.get(string2));
                    }
                }
            }
        }
    }

    private void m_12182777(int i) {
        this.f_98992105 = i;
        this.f_70437117 = i < 20 ? 1 : (int)Math.ceil(i / 20.0);
    }

    private void m_62530133(String string) {
        if ("excitedze".equals(string)) {
            LanguageManager languageManager = this.f_17749554.getLanguageManager();
            Language language = languageManager.getLanguage("en_pt");
            languageManager.setLanguage(language);
            this.f_17749554.options.language = language.getCode();
            this.f_17749554.reloadResources();
            this.f_40908795.setUnicode(this.f_17749554.getLanguageManager().isUnicode() || this.f_17749554.options.forceUnicodeFont);
            this.f_40908795.setBidirectional(languageManager.isBidirectional());
            this.f_17749554.options.save();
        }
    }

    private void m_30731982(RecipeCollection recipeCollection) {
        recipeCollection.m_68639197().clear();

        for (Recipe recipe : recipeCollection.m_95202350()) {
            if (CraftingManager.m_89958009(this.f_17749554.player.inventory, this.f_98077434, recipe)) {
                recipeCollection.m_85772385(recipe);
            }
        }
    }

    public void m_61104471(int i, int j, int k, int l, int m, int n, float f) {
        String string = this.f_33142219 + 1 + "/" + Math.max(this.f_70437117, 1);
        int o = this.f_40908795.getWidth(string);
        this.f_40908795.draw(string, i - o / 2 + k / 2, j + 141, -1);
        this.m_04821328(i, j);
        Lighting.turnOff();
        this.f_77792284 = null;

        for (ButtonWidget buttonWidget : this.f_66594192) {
            buttonWidget.render(this.f_17749554, m, n, f);
        }

        for (RecipeButton recipeButton : this.f_67371668) {
            recipeButton.render(this.f_17749554, m, n, f);
            if (recipeButton.isHovered()) {
                this.f_77792284 = recipeButton;
            }
        }

        this.f_80636731.render();
        if (this.f_67646745) {
            this.f_46133286++;
            if (!this.f_71075126.isVisible() && this.f_46133286 > 10 && this.f_55023972 != null && this.f_55023972.getRecipes().m_20601995() > 1) {
                this.f_71075126.init(this.f_17749554, this.f_55023972.getRecipes(), this.f_55023972.x, this.f_55023972.y, i + k / 2, j + 13 + l / 2);
            }
        }

        this.f_71075126.render(m, n);
    }

    private void m_04821328(int i, int j) {
        int k = i + 11;
        int l = k;
        int m = j + 31;
        int n = 0;

        for (RecipeButton recipeButton : this.f_67371668) {
            recipeButton.setPosition(l, m);
            l += 25;
            if (++n > 4) {
                m += 25;
                l = k;
                n = 0;
            }
        }
    }

    public void m_86300901(int i, int j) {
        if (this.f_17749554.screen != null && this.f_77792284 != null && !this.f_71075126.isVisible()) {
            this.f_17749554.screen.renderTooltip(this.f_77792284.getTooltip(this.f_17749554), i, j);
        }

        if (this.f_99499521.isHovered()) {
            String string = I18n.translate(this.f_99499521.isToggled() ? "gui.toggleRecipes.craftable" : "gui.toggleRecipes.all");
            this.f_17749554.screen.renderTooltip(string, i, j);
        }
    }

    public void m_46615771(int i, int j, int k, List<RecipeCollection> list) {
        this.f_67646745 = true;
        this.f_55023972 = null;
        this.f_80636731.mouseClicked(i, j, k);
        if (k == 0) {
            for (ButtonWidget buttonWidget : this.f_66594192) {
                if (this.m_85848366(i, j, buttonWidget, list)) {
                    return;
                }
            }

            for (RecipeButton recipeButton : this.f_67371668) {
                if (this.m_85848366(i, j, recipeButton, list)) {
                    this.f_55023972 = recipeButton;
                    return;
                }
            }
        }
    }

    private boolean m_85848366(int i, int j, ButtonWidget buttonWidget, List<RecipeCollection> list) {
        if (buttonWidget.mouseClicked(this.f_17749554, i, j)) {
            buttonWidget.playClickSound(this.f_17749554.getSoundManager());
            this.m_31466412(buttonWidget, list);
            return true;
        } else {
            return false;
        }
    }

    public boolean m_89143804(boolean bl) {
        boolean bl2 = this.f_71075126.isVisible();
        this.f_71075126.setVisible(false);
        this.f_67646745 = false;
        this.f_46133286 = 0;
        return bl2 && !bl;
    }

    public boolean m_55331499(char c, int i, CreativeModeTab creativeModeTab, List<RecipeCollection> list, Map<CreativeModeTab, Map<String, Integer>> map) {
        if (i == 1 && this.f_80636731.isFocused()) {
            this.f_80636731.setFocused(false);
            return true;
        }

        if (this.f_80636731.keyPressed(c, i)) {
            this.f_31978231 = this.f_80636731.getText().toLowerCase(Locale.ROOT);
            this.m_62530133(this.f_31978231);
            if (!this.f_31978231.equals(this.f_48896762)) {
                this.f_33142219 = 0;
            }

            this.m_88084310(map, creativeModeTab, false);
            this.m_10861144(false, list);
            this.f_48896762 = this.f_80636731.getText().toLowerCase(Locale.ROOT);
            return true;
        } else {
            return false;
        }
    }

    private void m_31466412(ButtonWidget buttonWidget, List<RecipeCollection> list) {
        if (buttonWidget.active) {
            if (buttonWidget.id == 0) {
                this.f_33142219++;
            } else if (buttonWidget.id == 1) {
                this.f_33142219--;
            } else {
                if (buttonWidget.id == 5) {
                    RecipeButton recipeButton = (RecipeButton)buttonWidget;

                    for (C_81894418 c_81894418 : this.f_93378816) {
                        c_81894418.m_11899004(recipeButton.getRecipe(this.f_17749554.player.inventory, this.f_98077434), recipeButton.getRecipes().m_20601995());
                    }

                    return;
                }

                if (buttonWidget.id == 3) {
                    this.f_17749554.player.getRecipeBook().setFilteringCraftable(!this.f_17749554.player.getRecipeBook().isFilteringCraftable());
                    this.f_99499521.setToggled(this.f_17749554.player.getRecipeBook().isFilteringCraftable());
                    this.m_09075219(this.f_17749554);
                }
            }

            this.m_10861144(false, list);
        }
    }

    public void m_09075219(@Nullable Minecraft minecraft) {
        if (minecraft != null && minecraft.getNetworkHandler() != null) {
            minecraft.getNetworkHandler()
                .sendPacket(
                    new RecipeBookUpdateC2SPacket(minecraft.player.getRecipeBook().isGuiOpen(), minecraft.player.getRecipeBook().isFilteringCraftable())
                );
        }
    }
}

