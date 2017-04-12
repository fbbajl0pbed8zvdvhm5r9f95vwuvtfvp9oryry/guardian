package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Collections;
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
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.overlay.RecipeOverlay;
import net.minecraft.client.gui.recipebook.GhostRecipe;
import net.minecraft.client.gui.recipebook.RecipeShownListener;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.RecipeBookTabButton;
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
import net.minecraft.crafting.RecipeBook;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.CraftingResultSlot;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.RecipeBookUpdateC2SPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class C_04160649 extends GuiElement implements RecipeShownListener, C_81894418 {
    private static final Identifier f_75070487 = new Identifier("textures/gui/recipe_book.png");
    private static final List<String> f_87724641 = Lists.newArrayList();
    private static final List<String> f_12846243 = Lists.newArrayList();
    private static final List<String> f_39254427 = Lists.newArrayList();
    private static final List<String> f_35464049 = Lists.newArrayList();
    private static final List<String> f_70263781 = Lists.newArrayList();
    private static final List<String> f_65487566 = Lists.newArrayList();
    private final int f_70036626 = 147;
    private final int f_46385367 = 166;
    private int f_73950306;
    private int f_82230509;
    private int f_66569484;
    private int f_46759677;
    private int f_49734128;
    private InventoryMenu f_86270493;
    private CraftingInventory f_60723835;
    private ToggleButton f_27016685;
    private ToggleButton f_44267581;
    private ToggleButton f_77524116;
    private RecipeBookTabButton f_30596589;
    private List<ButtonWidget> f_17241045 = Lists.newArrayList();
    private GhostRecipe f_67138543 = new GhostRecipe();
    private RecipeButton f_25112127;
    private RecipeButton f_11044848;
    private TextFieldWidget f_16070961;
    private String f_12678348 = "";
    private CreativeModeTab f_86399980;
    private Minecraft f_34618802;
    private TextRenderer f_09038489;
    private RecipeOverlay f_92275488 = new RecipeOverlay();
    private boolean f_89271517;
    private int f_77030692;
    private Map<CreativeModeTab, List<RecipeCollection>> f_53364476 = Maps.newHashMap();

    public void m_10536087(
        int i, int j, Minecraft minecraft, TextRenderer textRenderer, boolean bl, InventoryMenu inventoryMenu, CraftingInventory craftingInventory
    ) {
        this.f_34618802 = minecraft;
        this.f_09038489 = textRenderer;
        this.f_82230509 = i;
        this.f_66569484 = j;
        this.f_86270493 = inventoryMenu;
        this.f_60723835 = craftingInventory;
        this.f_17241045.clear();
        this.m_80282588();
        this.f_92275488.m_86820194(this);
        this.f_92275488.m_79749286(this);
        if (bl) {
            this.f_73950306 = 0;
        } else {
            this.f_73950306 = 86;
        }

        int k = (i - 147) / 2 - this.f_73950306;
        int l = (j - 166) / 2;
        this.f_27016685 = new ToggleButton(0, k + 93, l + 137, 12, 17, false);
        this.f_27016685.setTexture(1, 208, 13, 18, f_75070487);
        this.f_17241045.add(this.f_27016685);
        this.f_44267581 = new ToggleButton(1, k + 38, l + 137, 12, 17, true);
        this.f_44267581.setTexture(1, 208, 13, 18, f_75070487);
        this.f_17241045.add(this.f_44267581);
        this.f_77524116 = new ToggleButton(3, k + 110, l + 12, 26, 16, minecraft.player.getRecipeBook().isFilteringCraftable());
        this.f_77524116.setTexture(152, 41, 28, 18, f_75070487);
        this.f_17241045.add(this.f_77524116);
        Keyboard.enableRepeatEvents(true);
        this.f_16070961 = new TextFieldWidget(2, textRenderer, k + 25, l + 14, 89, textRenderer.fontHeight + 5);
        this.f_16070961.setMaxLength(15);
        this.f_16070961.setHasBorder(false);
        this.f_16070961.setVisible(true);
        this.f_16070961.setEditableColor(16777215);
        int m = k - 30;
        int n = l + 4;
        this.f_30596589 = new RecipeBookTabButton(4, m, n, CreativeModeTab.SEARCH, f_75070487);
        this.f_30596589.setToggled(true);
        this.f_17241045.add(this.f_30596589);
        int o = 26;
        this.f_17241045.add(new RecipeBookTabButton(4, m, n + 26, CreativeModeTab.TOOLS, f_75070487));
        this.f_17241045.add(new RecipeBookTabButton(4, m, n + 52, CreativeModeTab.BUILDING_BLOCKS, f_75070487));
        this.f_17241045.add(new RecipeBookTabButton(4, m, n + 78, CreativeModeTab.MISC, f_75070487));
        this.f_17241045.add(new RecipeBookTabButton(4, m, n + 104, CreativeModeTab.REDSTONE, f_75070487));
        this.f_86399980 = CreativeModeTab.SEARCH;
        this.m_26017366(i, j);
        this.m_91703882();
        this.m_85827925();
    }

    private void m_80282588() {
        for (Entry<Identifier, RecipeBook.Status> entry : this.f_34618802.player.getRecipeBook().getRecipes().entrySet()) {
            Recipe recipe = CraftingManager.getInstance().getRecipe(entry.getKey());
            if (entry.getValue().m_80629001() && recipe != null && !recipe.isSpecial() && this.m_59290545(recipe)) {
                this.m_96586576(this.m_88307575(recipe.getResult().getItem().getCreativeModeTab()), recipe, entry.getValue().m_10177786());
            }
        }

        for (Entry<CreativeModeTab, List<RecipeCollection>> entry2 : this.f_53364476.entrySet()) {
            Collections.sort(entry2.getValue(), new C_42905442());
        }
    }

    protected boolean m_59290545(Recipe recipe) {
        return true;
    }

    private void m_96586576(CreativeModeTab creativeModeTab, Recipe recipe, boolean bl) {
        List<RecipeCollection> list;
        if (this.f_53364476.containsKey(creativeModeTab)) {
            list = this.f_53364476.get(creativeModeTab);
        } else {
            list = Lists.newArrayList();
            this.f_53364476.put(creativeModeTab, list);
        }

        RecipeCollection recipeCollection = null;

        for (RecipeCollection recipeCollection2 : list) {
            boolean bl2 = this.m_88076495(recipeCollection2.m_64858846(), recipe.getResult())
                || CraftingManager.m_79338785(recipeCollection2.m_64858846(), recipe.getResult());
            if (this.m_87944892(recipeCollection2.m_25069341().keySet().iterator().next(), recipe) && bl2) {
                recipeCollection = recipeCollection2;
                break;
            }
        }

        if (recipeCollection == null) {
            recipeCollection = new RecipeCollection();
            list.add(recipeCollection);
        }

        recipeCollection.m_44543870(recipe, bl);
    }

    private boolean m_88076495(ItemStack itemStack, ItemStack itemStack2) {
        if (!itemStack.getTranslationKey().contains("banner")
            && !itemStack2.getTranslationKey().contains("banner")
            && itemStack.getTranslationKey().equals(itemStack2.getTranslationKey())) {
            return false;
        }

        String[] strings = itemStack.getTranslationKey().split("\\.");
        String[] strings2 = itemStack2.getTranslationKey().split("\\.");
        boolean bl = f_87724641.contains(strings[strings.length - 1]) && f_87724641.contains(strings2[strings2.length - 1]);
        boolean bl2 = f_12846243.contains(strings[strings.length - 1]) && f_12846243.contains(strings2[strings2.length - 1]);
        boolean bl3 = strings[strings.length - 1].contains("banner") && strings2[strings2.length - 1].contains("banner");
        boolean bl4 = f_39254427.contains(strings[strings.length - 1]) && f_39254427.contains(strings2[strings2.length - 1]);
        boolean bl5 = f_35464049.contains(strings[strings.length - 1]) && f_35464049.contains(strings2[strings2.length - 1]);
        boolean bl6 = f_70263781.contains(strings[strings.length - 1]) && f_70263781.contains(strings2[strings2.length - 1]);
        boolean bl7 = f_65487566.contains(strings[strings.length - 1]) && f_65487566.contains(strings2[strings2.length - 1]);
        if (strings.length == strings2.length && !strings[strings.length - 2].equals("dyePowder") && (bl || bl2 || bl3 || bl4 || bl5 || bl6 || bl7)) {
            for (int i = 0; i < strings.length - 1; i++) {
                String string = strings[i];
                if (!string.equals(strings2[i])) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private boolean m_87944892(Recipe recipe, Recipe recipe2) {
        return !recipe.getLocation().toString().contains("bed")
            || !recipe2.getLocation().toString().contains("bed")
            || recipe.getIngredients().size() == recipe2.getIngredients().size();
    }

    private CreativeModeTab m_88307575(@Nullable CreativeModeTab creativeModeTab) {
        if (creativeModeTab == null
            || creativeModeTab != CreativeModeTab.BUILDING_BLOCKS && creativeModeTab != CreativeModeTab.TOOLS && creativeModeTab != CreativeModeTab.REDSTONE) {
            return creativeModeTab == CreativeModeTab.COMBAT ? CreativeModeTab.TOOLS : CreativeModeTab.MISC;
        } else {
            return creativeModeTab;
        }
    }

    public void m_56363354() {
        this.f_34618802.player.getRecipeBook().setGuiOpen(!this.f_34618802.player.getRecipeBook().isGuiOpen());
    }

    public boolean m_24986368() {
        return this.f_34618802.player.getRecipeBook().isGuiOpen();
    }

    public void m_26195852(@Nullable InventorySlot inventorySlot) {
        if (inventorySlot != null && inventorySlot.index <= 9) {
            this.f_67138543.clear();
            if (inventorySlot instanceof CraftingResultSlot) {
                this.m_91703882();
            }
        }
    }

    private void m_91703882() {
        Iterator iterator = this.f_17241045.iterator();

        while (iterator.hasNext()) {
            if (((ButtonWidget)iterator.next()).id == 5) {
                iterator.remove();
            }
        }

        if (this.f_53364476.containsKey(this.f_86399980) || this.f_86399980 == CreativeModeTab.SEARCH) {
            String string = this.f_16070961.getText().toLowerCase(Locale.ROOT);
            this.m_50048118(string);
            if (!string.equals(this.f_12678348)) {
                this.f_49734128 = 0;
            }

            List<RecipeCollection> list;
            if (this.f_86399980 == CreativeModeTab.SEARCH) {
                list = Lists.newArrayList();

                for (Entry<CreativeModeTab, List<RecipeCollection>> entry : this.f_53364476.entrySet()) {
                    list.addAll(entry.getValue());
                }

                Collections.sort(list, new C_42905442());
            } else {
                list = this.f_53364476.get(this.f_86399980);
            }

            int i = this.m_61560869(string, list);
            this.f_46759677 = i < 20 ? 1 : (int)Math.ceil(i / 20.0);
            if (this.f_46759677 < this.f_49734128 + 1) {
                this.f_49734128 = this.f_46759677 - 1;
                this.m_91703882();
            } else {
                this.m_85827925();
            }
        }
    }

    private void m_26017366(int i, int j) {
        int k = 1;
        int l = (i - 147) / 2 - this.f_73950306 - 30;
        int m = (j - 166) / 2 + 4;
        int n = 26;

        for (ButtonWidget buttonWidget : this.f_17241045) {
            if (buttonWidget instanceof RecipeBookTabButton) {
                RecipeBookTabButton recipeBookTabButton = (RecipeBookTabButton)buttonWidget;
                CreativeModeTab creativeModeTab = recipeBookTabButton.getTab();
                List<RecipeCollection> list = this.f_53364476.get(creativeModeTab);
                if (recipeBookTabButton.getTab() == CreativeModeTab.SEARCH) {
                    recipeBookTabButton.visible = true;
                } else if (list != null && !list.isEmpty()) {
                    recipeBookTabButton.visible = true;
                    recipeBookTabButton.setPosition(l, m + 26 * k++);
                    boolean bl = true;

                    for (RecipeCollection recipeCollection : list) {
                        if (recipeCollection.m_28401639().isEmpty()) {
                            bl = false;
                        }
                    }

                    if (bl) {
                        recipeBookTabButton.startAnimation();
                    }
                } else {
                    recipeBookTabButton.visible = false;
                }
            }
        }
    }

    private int m_61560869(String string, List<RecipeCollection> list) {
        int i = this.f_49734128 * 20;
        int j = 0;
        int k = 0;

        for (RecipeCollection recipeCollection : list) {
            RecipeCollection recipeCollection2 = recipeCollection.m_00874544();
            if (this.m_70202586(recipeCollection2, string)) {
                recipeCollection2.m_85772385(this.m_46569872(recipeCollection2));
                if (!this.f_34618802.player.getRecipeBook().isFilteringCraftable() || recipeCollection2.m_10611987()) {
                    k++;
                    if (j < i) {
                        j++;
                    } else if (j - i < 20) {
                        RecipeButton recipeButton = new RecipeButton(5, recipeCollection2.m_60232825(), recipeCollection2.m_10611987());
                        recipeButton.m_43050929(this);
                        this.f_17241045.add(recipeButton);
                        j++;
                    }
                }
            }
        }

        return k;
    }

    private void m_50048118(String string) {
        if (string.equals("excited")) {
            LanguageManager languageManager = this.f_34618802.getLanguageManager();
            Language language = languageManager.getLanguage("en_pt");
            languageManager.setLanguage(language);
            this.f_34618802.options.language = language.getCode();
            this.f_34618802.reloadResources();
            this.f_09038489.setUnicode(this.f_34618802.getLanguageManager().isUnicode() || this.f_34618802.options.forceUnicodeFont);
            this.f_09038489.setBidirectional(languageManager.isBidirectional());
            this.f_34618802.options.save();
        }
    }

    private boolean m_70202586(RecipeCollection recipeCollection, String string) {
        ItemStack itemStack = recipeCollection.m_64858846();
        boolean bl = false;

        for (String string2 : itemStack.getTooltip(this.f_34618802.player, this.f_34618802.options.advancedItemTooltips)) {
            String string3 = Formatting.strip(string2);
            if (string3 != null && string3.toLowerCase(Locale.ROOT).contains(string)) {
                bl = true;
                break;
            }
        }

        return bl;
    }

    private boolean m_46569872(RecipeCollection recipeCollection) {
        boolean bl = false;

        for (Entry<Recipe, Boolean> entry : recipeCollection.m_25069341().entrySet()) {
            boolean bl2 = CraftingManager.m_89958009(this.f_34618802.player.inventory, this.f_60723835, entry.getKey());
            entry.setValue(bl2);
            if (!recipeCollection.m_10611987() && bl2) {
                bl = true;
            }
        }

        return bl;
    }

    public void m_12509802(int i, int j, float f) {
        if (this.f_34618802.player.getRecipeBook().isGuiOpen()) {
            Lighting.turnOnGui();
            GlStateManager.disableLighting();
            GlStateManager.disableDepthTest();
            this.f_34618802.getTextureManager().bind(f_75070487);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            int k = (this.f_82230509 - 147) / 2 - this.f_73950306;
            int l = (this.f_66569484 - 166) / 2;
            this.drawTexture(k, l, 1, 1, 147, 166);
            String string = this.f_49734128 + 1 + "/" + Math.max(this.f_46759677, 1);
            int m = this.f_09038489.getWidth(string);
            this.f_09038489.draw(string, k - m / 2 + 73, l + 141, -1);
            this.m_08004124(k, l);
            Lighting.turnOff();
            GlStateManager.enableDepthTest();
            this.f_11044848 = null;

            for (ButtonWidget buttonWidget : this.f_17241045) {
                buttonWidget.render(this.f_34618802, i, j, f);
                if (buttonWidget.isHovered() && buttonWidget instanceof RecipeButton) {
                    this.f_11044848 = (RecipeButton)buttonWidget;
                }
            }

            this.f_16070961.render();
            if (this.f_89271517) {
                this.f_77030692++;
                if (!this.f_92275488.isVisible() && this.f_77030692 > 10 && this.f_25112127 != null && this.f_25112127.getRecipes().m_20601995() > 1) {
                    this.f_92275488.init(this.f_34618802, this.f_25112127.getRecipes(), this.f_25112127.x, this.f_25112127.y, k + 73, l + 13 + 83);
                }
            }

            this.f_92275488.render(i, j);
        }
    }

    public void m_23499951(int i, int j, int k, int l) {
        if (this.f_34618802.screen != null && this.f_11044848 != null && !this.f_92275488.isVisible()) {
            this.f_34618802.screen.renderTooltip(this.f_11044848.getTooltip(this.f_34618802), k, l);
        }

        if (this.f_77524116.isHovered()) {
            String string = I18n.translate(this.f_77524116.isToggled() ? "gui.toggleRecipes.craftable" : "gui.toggleRecipes.all");
            this.f_34618802.screen.renderTooltip(string, k, l);
        }

        C_70266325.m_38214923(this.f_34618802, this.f_67138543, i, j, k, l);
    }

    public void m_32864347(int i, int j, boolean bl, boolean bl2) {
        if (!this.f_34618802.player.getRecipeBook().isGuiOpen() || !bl2) {
            C_70266325.m_79244939(this.f_67138543, i, j, this.f_34618802, this.f_09038489, bl);
        }
    }

    private void m_08004124(int i, int j) {
        int k = i + 11;
        int l = k;
        int m = j + 31;
        int n = 0;

        for (ButtonWidget buttonWidget : this.f_17241045) {
            if (buttonWidget instanceof RecipeButton) {
                RecipeButton recipeButton = (RecipeButton)buttonWidget;
                recipeButton.setPosition(l, m);
                l += 25;
                if (++n > 4) {
                    m += 25;
                    l = k;
                    n = 0;
                }
            }
        }
    }

    public void m_29145476(int i, int j, int k) {
        if (this.f_34618802.player.getRecipeBook().isGuiOpen() && !this.f_34618802.player.isSpectator()) {
            this.f_89271517 = true;
            this.f_25112127 = null;
            if (k == 0) {
                for (ButtonWidget buttonWidget : this.f_17241045) {
                    if (buttonWidget.mouseClicked(this.f_34618802, i, j)) {
                        if (buttonWidget instanceof RecipeButton) {
                            this.f_25112127 = (RecipeButton)buttonWidget;
                            buttonWidget.playClickSound(this.f_34618802.getSoundManager());
                            this.m_99042985(buttonWidget);
                            return;
                        }

                        buttonWidget.playClickSound(this.f_34618802.getSoundManager());
                        this.m_99042985(buttonWidget);
                        break;
                    }
                }
            }

            this.f_16070961.mouseClicked(i, j, k);
        }
    }

    public void m_25849253(int i, int j, int k) {
        if (this.f_92275488.isVisible() && !this.m_20364730()) {
            this.m_56363354();
        }

        this.f_92275488.m_73575187(i, j, k);
        this.f_89271517 = false;
        this.f_77030692 = 0;
    }

    public boolean m_58414993(char c, int i) {
        RecipeBook recipeBook = this.f_34618802.player.getRecipeBook();
        if (!recipeBook.isGuiOpen()) {
            return false;
        }

        if (i == 1) {
            if (this.f_16070961.isFocused()) {
                this.f_16070961.setFocused(false);
                return true;
            }

            if (!this.m_20364730()) {
                recipeBook.setGuiOpen(false);
                return true;
            }
        }

        if (this.f_16070961.keyPressed(c, i)) {
            this.m_91703882();
            this.f_12678348 = this.f_16070961.getText().toLowerCase(Locale.ROOT);
            return true;
        } else {
            return false;
        }
    }

    private boolean m_20364730() {
        return this.f_73950306 == 86;
    }

    private void m_85827925() {
        this.f_27016685.visible = this.f_49734128 < this.f_46759677 - 1;
        this.f_44267581.visible = this.f_49734128 > 0;
    }

    protected void m_99042985(ButtonWidget buttonWidget) {
        if (buttonWidget.active) {
            if (buttonWidget.id == 0) {
                if (this.f_49734128 < this.f_46759677 - 1) {
                    this.f_49734128++;
                    this.m_91703882();
                }
            } else if (buttonWidget.id == 1) {
                if (this.f_49734128 > 0) {
                    this.f_49734128--;
                    this.m_91703882();
                }
            } else if (buttonWidget.id == 5) {
                RecipeButton recipeButton = (RecipeButton)buttonWidget;
                C_70266325.m_83127962(
                    recipeButton.getRecipe(this.f_34618802.player.inventory, this.f_60723835),
                    this.f_34618802.player.inventory,
                    this.f_86270493,
                    this.f_34618802,
                    this.f_67138543
                );
                if (!this.m_20364730() && recipeButton.getRecipes().m_20601995() == 1) {
                    this.m_56363354();
                }
            } else if (buttonWidget.id == 4) {
                this.f_30596589.setToggled(false);
                this.f_30596589 = (RecipeBookTabButton)buttonWidget;
                this.f_30596589.setToggled(true);
                this.f_86399980 = this.f_30596589.getTab();
                this.f_49734128 = 0;
                this.m_91703882();
            } else if (buttonWidget.id == 3) {
                this.f_34618802.player.getRecipeBook().setFilteringCraftable(!this.f_34618802.player.getRecipeBook().isFilteringCraftable());
                this.f_77524116.setToggled(this.f_34618802.player.getRecipeBook().isFilteringCraftable());
                this.m_91703882();
            }

            this.m_85827925();
        }
    }

    public void m_37762076(int i, int j) {
        this.m_80282588();
        this.m_91703882();
        this.m_85827925();
        this.m_26017366(i, j);
    }

    @Override
    public void recipesShown(Identifier identifier) {
        this.f_34618802.player.onRecipeDisplayed(identifier);

        for (Entry<CreativeModeTab, List<RecipeCollection>> entry : this.f_53364476.entrySet()) {
            for (RecipeCollection recipeCollection : entry.getValue()) {
                if (recipeCollection.m_28401639().contains(identifier)) {
                    recipeCollection.m_28401639().clear();
                }
            }
        }
    }

    @Override
    public void m_11899004(Recipe recipe) {
        C_70266325.m_83127962(recipe, this.f_34618802.player.inventory, this.f_86270493, this.f_34618802, this.f_67138543);
    }

    public void m_64625976() {
        Keyboard.enableRepeatEvents(false);
        if (this.f_34618802 != null && this.f_34618802.getNetworkHandler() != null) {
            this.f_34618802
                .getNetworkHandler()
                .sendPacket(
                    new RecipeBookUpdateC2SPacket(
                        this.f_34618802.player.getRecipeBook().isGuiOpen(), this.f_34618802.player.getRecipeBook().isFilteringCraftable()
                    )
                );
        }
    }

    public int m_48434849() {
        return 147;
    }

    static {
        f_87724641.add("white");
        f_87724641.add("orange");
        f_87724641.add("magenta");
        f_87724641.add("lightBlue");
        f_87724641.add("yellow");
        f_87724641.add("lime");
        f_87724641.add("pink");
        f_87724641.add("gray");
        f_87724641.add("silver");
        f_87724641.add("cyan");
        f_87724641.add("purple");
        f_87724641.add("blue");
        f_87724641.add("brown");
        f_87724641.add("green");
        f_87724641.add("red");
        f_87724641.add("black");
        f_12846243.add("oak");
        f_12846243.add("darkOak");
        f_12846243.add("dark_oak");
        f_12846243.add("big_oak");
        f_12846243.add("jungle");
        f_12846243.add("acacia");
        f_12846243.add("birch");
        f_12846243.add("spruce");
        f_39254427.add("doorOak");
        f_39254427.add("doorSpruce");
        f_39254427.add("doorBirch");
        f_39254427.add("doorJungle");
        f_39254427.add("doorAcacia");
        f_39254427.add("doorDarkOak");
        f_35464049.add("fence");
        f_35464049.add("birchFence");
        f_35464049.add("spruceFence");
        f_35464049.add("jungleFence");
        f_35464049.add("acaciaFence");
        f_35464049.add("darkOakFence");
        f_70263781.add("fenceGate");
        f_70263781.add("birchFenceGate");
        f_70263781.add("spruceFenceGate");
        f_70263781.add("jungleFenceGate");
        f_70263781.add("acaciaFenceGate");
        f_70263781.add("darkOakFenceGate");
        f_65487566.add("stairsWood");
        f_65487566.add("stairsWoodBirch");
        f_65487566.add("stairsWoodSpruce");
        f_65487566.add("stairsWoodJungle");
        f_65487566.add("stairsWoodAcacia");
        f_65487566.add("stairsWoodDarkOak");
    }
}

