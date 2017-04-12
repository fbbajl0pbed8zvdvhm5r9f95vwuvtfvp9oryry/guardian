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
public class C_5487241 extends GuiElement implements RecipeShownListener, C_2731603 {
    private static final Identifier f_5052066 = new Identifier("textures/gui/recipe_book.png");
    private static final List<String> f_8644392 = Lists.newArrayList();
    private static final List<String> f_4455013 = Lists.newArrayList();
    private static final List<String> f_7499420 = Lists.newArrayList();
    private static final List<String> f_5592605 = Lists.newArrayList();
    private static final List<String> f_1600690 = Lists.newArrayList();
    private static final List<String> f_6554155 = Lists.newArrayList();
    private final int f_4816797 = 147;
    private final int f_1019971 = 166;
    private int f_0977282;
    private int f_4142914;
    private int f_0951501;
    private int f_0523151;
    private int f_5841023;
    private InventoryMenu f_6595925;
    private CraftingInventory f_7845857;
    private ToggleButton f_3152334;
    private ToggleButton f_6083460;
    private ToggleButton f_8227638;
    private RecipeBookTabButton f_7930157;
    private List<ButtonWidget> f_4019064 = Lists.newArrayList();
    private GhostRecipe f_7851776 = new GhostRecipe();
    private RecipeButton f_7995994;
    private RecipeButton f_9354710;
    private TextFieldWidget f_8919291;
    private String f_7308756 = "";
    private CreativeModeTab f_8854305;
    private Minecraft f_5494294;
    private TextRenderer f_9657157;
    private RecipeOverlay f_7103443 = new RecipeOverlay();
    private boolean f_0241491;
    private int f_6853537;
    private Map<CreativeModeTab, List<RecipeCollection>> f_1440328 = Maps.newHashMap();

    public void m_0199167(
        int i, int j, Minecraft minecraft, TextRenderer textRenderer, boolean bl, InventoryMenu inventoryMenu, CraftingInventory craftingInventory
    ) {
        this.f_5494294 = minecraft;
        this.f_9657157 = textRenderer;
        this.f_4142914 = i;
        this.f_0951501 = j;
        this.f_6595925 = inventoryMenu;
        this.f_7845857 = craftingInventory;
        this.f_4019064.clear();
        this.m_8018745();
        this.f_7103443.m_2127482(this);
        this.f_7103443.m_9601453(this);
        if (bl) {
            this.f_0977282 = 0;
        } else {
            this.f_0977282 = 86;
        }

        int k = (i - 147) / 2 - this.f_0977282;
        int l = (j - 166) / 2;
        this.f_3152334 = new ToggleButton(0, k + 93, l + 137, 12, 17, false);
        this.f_3152334.setTexture(1, 208, 13, 18, f_5052066);
        this.f_4019064.add(this.f_3152334);
        this.f_6083460 = new ToggleButton(1, k + 38, l + 137, 12, 17, true);
        this.f_6083460.setTexture(1, 208, 13, 18, f_5052066);
        this.f_4019064.add(this.f_6083460);
        this.f_8227638 = new ToggleButton(3, k + 110, l + 12, 26, 16, minecraft.player.getRecipeBook().isFilteringCraftable());
        this.f_8227638.setTexture(152, 41, 28, 18, f_5052066);
        this.f_4019064.add(this.f_8227638);
        Keyboard.enableRepeatEvents(true);
        this.f_8919291 = new TextFieldWidget(2, textRenderer, k + 25, l + 14, 89, textRenderer.fontHeight + 5);
        this.f_8919291.setMaxLength(15);
        this.f_8919291.setHasBorder(false);
        this.f_8919291.setVisible(true);
        this.f_8919291.setEditableColor(16777215);
        int m = k - 30;
        int n = l + 4;
        this.f_7930157 = new RecipeBookTabButton(4, m, n, CreativeModeTab.SEARCH, f_5052066);
        this.f_7930157.setToggled(true);
        this.f_4019064.add(this.f_7930157);
        int o = 26;
        this.f_4019064.add(new RecipeBookTabButton(4, m, n + 26, CreativeModeTab.TOOLS, f_5052066));
        this.f_4019064.add(new RecipeBookTabButton(4, m, n + 52, CreativeModeTab.BUILDING_BLOCKS, f_5052066));
        this.f_4019064.add(new RecipeBookTabButton(4, m, n + 78, CreativeModeTab.MISC, f_5052066));
        this.f_4019064.add(new RecipeBookTabButton(4, m, n + 104, CreativeModeTab.REDSTONE, f_5052066));
        this.f_8854305 = CreativeModeTab.SEARCH;
        this.m_1316976(i, j);
        this.m_9395215();
        this.m_9114493();
    }

    private void m_8018745() {
        for (Entry<Identifier, RecipeBook.Status> entry : this.f_5494294.player.getRecipeBook().getRecipes().entrySet()) {
            Recipe recipe = CraftingManager.getInstance().getRecipe(entry.getKey());
            if (entry.getValue().m_4656840() && recipe != null && !recipe.isSpecial() && this.m_3016974(recipe)) {
                this.m_9328363(this.m_3766861(recipe.getResult().getItem().getCreativeModeTab()), recipe, entry.getValue().m_6861059());
            }
        }

        for (Entry<CreativeModeTab, List<RecipeCollection>> entry2 : this.f_1440328.entrySet()) {
            Collections.sort(entry2.getValue(), new C_5613573());
        }
    }

    protected boolean m_3016974(Recipe recipe) {
        return true;
    }

    private void m_9328363(CreativeModeTab creativeModeTab, Recipe recipe, boolean bl) {
        List<RecipeCollection> list;
        if (this.f_1440328.containsKey(creativeModeTab)) {
            list = this.f_1440328.get(creativeModeTab);
        } else {
            list = Lists.newArrayList();
            this.f_1440328.put(creativeModeTab, list);
        }

        RecipeCollection recipeCollection = null;

        for (RecipeCollection recipeCollection2 : list) {
            boolean bl2 = this.m_4928334(recipeCollection2.m_8524898(), recipe.getResult())
                || CraftingManager.m_9667013(recipeCollection2.m_8524898(), recipe.getResult());
            if (this.m_6795896(recipeCollection2.m_4532853().keySet().iterator().next(), recipe) && bl2) {
                recipeCollection = recipeCollection2;
                break;
            }
        }

        if (recipeCollection == null) {
            recipeCollection = new RecipeCollection();
            list.add(recipeCollection);
        }

        recipeCollection.m_0853721(recipe, bl);
    }

    private boolean m_4928334(ItemStack itemStack, ItemStack itemStack2) {
        if (!itemStack.getTranslationKey().contains("banner")
            && !itemStack2.getTranslationKey().contains("banner")
            && itemStack.getTranslationKey().equals(itemStack2.getTranslationKey())) {
            return false;
        }

        String[] strings = itemStack.getTranslationKey().split("\\.");
        String[] strings2 = itemStack2.getTranslationKey().split("\\.");
        boolean bl = f_8644392.contains(strings[strings.length - 1]) && f_8644392.contains(strings2[strings2.length - 1]);
        boolean bl2 = f_4455013.contains(strings[strings.length - 1]) && f_4455013.contains(strings2[strings2.length - 1]);
        boolean bl3 = strings[strings.length - 1].contains("banner") && strings2[strings2.length - 1].contains("banner");
        boolean bl4 = f_7499420.contains(strings[strings.length - 1]) && f_7499420.contains(strings2[strings2.length - 1]);
        boolean bl5 = f_5592605.contains(strings[strings.length - 1]) && f_5592605.contains(strings2[strings2.length - 1]);
        boolean bl6 = f_1600690.contains(strings[strings.length - 1]) && f_1600690.contains(strings2[strings2.length - 1]);
        boolean bl7 = f_6554155.contains(strings[strings.length - 1]) && f_6554155.contains(strings2[strings2.length - 1]);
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

    private boolean m_6795896(Recipe recipe, Recipe recipe2) {
        return !recipe.getLocation().toString().contains("bed")
            || !recipe2.getLocation().toString().contains("bed")
            || recipe.getIngredients().size() == recipe2.getIngredients().size();
    }

    private CreativeModeTab m_3766861(@Nullable CreativeModeTab creativeModeTab) {
        if (creativeModeTab == null
            || creativeModeTab != CreativeModeTab.BUILDING_BLOCKS && creativeModeTab != CreativeModeTab.TOOLS && creativeModeTab != CreativeModeTab.REDSTONE) {
            return creativeModeTab == CreativeModeTab.COMBAT ? CreativeModeTab.TOOLS : CreativeModeTab.MISC;
        } else {
            return creativeModeTab;
        }
    }

    public void m_7710118() {
        this.f_5494294.player.getRecipeBook().setGuiOpen(!this.f_5494294.player.getRecipeBook().isGuiOpen());
    }

    public boolean m_4030012() {
        return this.f_5494294.player.getRecipeBook().isGuiOpen();
    }

    public void m_9498907(@Nullable InventorySlot inventorySlot) {
        if (inventorySlot != null && inventorySlot.index <= 9) {
            this.f_7851776.clear();
            if (inventorySlot instanceof CraftingResultSlot) {
                this.m_9395215();
            }
        }
    }

    private void m_9395215() {
        Iterator iterator = this.f_4019064.iterator();

        while (iterator.hasNext()) {
            if (((ButtonWidget)iterator.next()).id == 5) {
                iterator.remove();
            }
        }

        if (this.f_1440328.containsKey(this.f_8854305) || this.f_8854305 == CreativeModeTab.SEARCH) {
            String string = this.f_8919291.getText().toLowerCase(Locale.ROOT);
            this.m_7212955(string);
            if (!string.equals(this.f_7308756)) {
                this.f_5841023 = 0;
            }

            List<RecipeCollection> list;
            if (this.f_8854305 == CreativeModeTab.SEARCH) {
                list = Lists.newArrayList();

                for (Entry<CreativeModeTab, List<RecipeCollection>> entry : this.f_1440328.entrySet()) {
                    list.addAll(entry.getValue());
                }

                Collections.sort(list, new C_5613573());
            } else {
                list = this.f_1440328.get(this.f_8854305);
            }

            int i = this.m_3552299(string, list);
            this.f_0523151 = i < 20 ? 1 : (int)Math.ceil(i / 20.0);
            if (this.f_0523151 < this.f_5841023 + 1) {
                this.f_5841023 = this.f_0523151 - 1;
                this.m_9395215();
            } else {
                this.m_9114493();
            }
        }
    }

    private void m_1316976(int i, int j) {
        int k = 1;
        int l = (i - 147) / 2 - this.f_0977282 - 30;
        int m = (j - 166) / 2 + 4;
        int n = 26;

        for (ButtonWidget buttonWidget : this.f_4019064) {
            if (buttonWidget instanceof RecipeBookTabButton) {
                RecipeBookTabButton recipeBookTabButton = (RecipeBookTabButton)buttonWidget;
                CreativeModeTab creativeModeTab = recipeBookTabButton.getTab();
                List<RecipeCollection> list = this.f_1440328.get(creativeModeTab);
                if (recipeBookTabButton.getTab() == CreativeModeTab.SEARCH) {
                    recipeBookTabButton.visible = true;
                } else if (list != null && !list.isEmpty()) {
                    recipeBookTabButton.visible = true;
                    recipeBookTabButton.setPosition(l, m + 26 * k++);
                    boolean bl = true;

                    for (RecipeCollection recipeCollection : list) {
                        if (recipeCollection.m_5219683().isEmpty()) {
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

    private int m_3552299(String string, List<RecipeCollection> list) {
        int i = this.f_5841023 * 20;
        int j = 0;
        int k = 0;

        for (RecipeCollection recipeCollection : list) {
            RecipeCollection recipeCollection2 = recipeCollection.m_3738936();
            if (this.m_0898140(recipeCollection2, string)) {
                recipeCollection2.m_8245161(this.m_2491077(recipeCollection2));
                if (!this.f_5494294.player.getRecipeBook().isFilteringCraftable() || recipeCollection2.m_2841710()) {
                    k++;
                    if (j < i) {
                        j++;
                    } else if (j - i < 20) {
                        RecipeButton recipeButton = new RecipeButton(5, recipeCollection2.m_2485141(), recipeCollection2.m_2841710());
                        recipeButton.m_6547463(this);
                        this.f_4019064.add(recipeButton);
                        j++;
                    }
                }
            }
        }

        return k;
    }

    private void m_7212955(String string) {
        if (string.equals("excited")) {
            LanguageManager languageManager = this.f_5494294.getLanguageManager();
            Language language = languageManager.getLanguage("en_pt");
            languageManager.setLanguage(language);
            this.f_5494294.options.language = language.getCode();
            this.f_5494294.reloadResources();
            this.f_9657157.setUnicode(this.f_5494294.getLanguageManager().isUnicode() || this.f_5494294.options.forceUnicodeFont);
            this.f_9657157.setBidirectional(languageManager.isBidirectional());
            this.f_5494294.options.save();
        }
    }

    private boolean m_0898140(RecipeCollection recipeCollection, String string) {
        ItemStack itemStack = recipeCollection.m_8524898();
        boolean bl = false;

        for (String string2 : itemStack.getTooltip(this.f_5494294.player, this.f_5494294.options.advancedItemTooltips)) {
            String string3 = Formatting.strip(string2);
            if (string3 != null && string3.toLowerCase(Locale.ROOT).contains(string)) {
                bl = true;
                break;
            }
        }

        return bl;
    }

    private boolean m_2491077(RecipeCollection recipeCollection) {
        boolean bl = false;

        for (Entry<Recipe, Boolean> entry : recipeCollection.m_4532853().entrySet()) {
            boolean bl2 = CraftingManager.m_5595858(this.f_5494294.player.inventory, this.f_7845857, entry.getKey());
            entry.setValue(bl2);
            if (!recipeCollection.m_2841710() && bl2) {
                bl = true;
            }
        }

        return bl;
    }

    public void m_6953635(int i, int j, float f) {
        if (this.f_5494294.player.getRecipeBook().isGuiOpen()) {
            Lighting.turnOnGui();
            GlStateManager.disableLighting();
            GlStateManager.disableDepthTest();
            this.f_5494294.getTextureManager().bind(f_5052066);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            int k = (this.f_4142914 - 147) / 2 - this.f_0977282;
            int l = (this.f_0951501 - 166) / 2;
            this.drawTexture(k, l, 1, 1, 147, 166);
            String string = this.f_5841023 + 1 + "/" + Math.max(this.f_0523151, 1);
            int m = this.f_9657157.getWidth(string);
            this.f_9657157.draw(string, k - m / 2 + 73, l + 141, -1);
            this.m_2739359(k, l);
            Lighting.turnOff();
            GlStateManager.enableDepthTest();
            this.f_9354710 = null;

            for (ButtonWidget buttonWidget : this.f_4019064) {
                buttonWidget.render(this.f_5494294, i, j, f);
                if (buttonWidget.isHovered() && buttonWidget instanceof RecipeButton) {
                    this.f_9354710 = (RecipeButton)buttonWidget;
                }
            }

            this.f_8919291.render();
            if (this.f_0241491) {
                this.f_6853537++;
                if (!this.f_7103443.isVisible() && this.f_6853537 > 10 && this.f_7995994 != null && this.f_7995994.getRecipes().m_4537944() > 1) {
                    this.f_7103443.init(this.f_5494294, this.f_7995994.getRecipes(), this.f_7995994.x, this.f_7995994.y, k + 73, l + 13 + 83);
                }
            }

            this.f_7103443.render(i, j);
        }
    }

    public void m_0378810(int i, int j, int k, int l) {
        if (this.f_5494294.screen != null && this.f_9354710 != null && !this.f_7103443.isVisible()) {
            this.f_5494294.screen.renderTooltip(this.f_9354710.getTooltip(this.f_5494294), k, l);
        }

        if (this.f_8227638.isHovered()) {
            String string = I18n.translate(this.f_8227638.isToggled() ? "gui.toggleRecipes.craftable" : "gui.toggleRecipes.all");
            this.f_5494294.screen.renderTooltip(string, k, l);
        }

        C_4359457.m_4517665(this.f_5494294, this.f_7851776, i, j, k, l);
    }

    public void m_7658098(int i, int j, boolean bl, boolean bl2) {
        if (!this.f_5494294.player.getRecipeBook().isGuiOpen() || !bl2) {
            C_4359457.m_0662501(this.f_7851776, i, j, this.f_5494294, this.f_9657157, bl);
        }
    }

    private void m_2739359(int i, int j) {
        int k = i + 11;
        int l = k;
        int m = j + 31;
        int n = 0;

        for (ButtonWidget buttonWidget : this.f_4019064) {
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

    public void m_7941967(int i, int j, int k) {
        if (this.f_5494294.player.getRecipeBook().isGuiOpen() && !this.f_5494294.player.isSpectator()) {
            this.f_0241491 = true;
            this.f_7995994 = null;
            if (k == 0) {
                for (ButtonWidget buttonWidget : this.f_4019064) {
                    if (buttonWidget.mouseClicked(this.f_5494294, i, j)) {
                        if (buttonWidget instanceof RecipeButton) {
                            this.f_7995994 = (RecipeButton)buttonWidget;
                            buttonWidget.playClickSound(this.f_5494294.getSoundManager());
                            this.m_4604226(buttonWidget);
                            return;
                        }

                        buttonWidget.playClickSound(this.f_5494294.getSoundManager());
                        this.m_4604226(buttonWidget);
                        break;
                    }
                }
            }

            this.f_8919291.mouseClicked(i, j, k);
        }
    }

    public void m_8639670(int i, int j, int k) {
        if (this.f_7103443.isVisible() && !this.m_7580910()) {
            this.m_7710118();
        }

        this.f_7103443.m_4554797(i, j, k);
        this.f_0241491 = false;
        this.f_6853537 = 0;
    }

    public boolean m_5627019(char c, int i) {
        RecipeBook recipeBook = this.f_5494294.player.getRecipeBook();
        if (!recipeBook.isGuiOpen()) {
            return false;
        }

        if (i == 1) {
            if (this.f_8919291.isFocused()) {
                this.f_8919291.setFocused(false);
                return true;
            }

            if (!this.m_7580910()) {
                recipeBook.setGuiOpen(false);
                return true;
            }
        }

        if (this.f_8919291.keyPressed(c, i)) {
            this.m_9395215();
            this.f_7308756 = this.f_8919291.getText().toLowerCase(Locale.ROOT);
            return true;
        } else {
            return false;
        }
    }

    private boolean m_7580910() {
        return this.f_0977282 == 86;
    }

    private void m_9114493() {
        this.f_3152334.visible = this.f_5841023 < this.f_0523151 - 1;
        this.f_6083460.visible = this.f_5841023 > 0;
    }

    protected void m_4604226(ButtonWidget buttonWidget) {
        if (buttonWidget.active) {
            if (buttonWidget.id == 0) {
                if (this.f_5841023 < this.f_0523151 - 1) {
                    this.f_5841023++;
                    this.m_9395215();
                }
            } else if (buttonWidget.id == 1) {
                if (this.f_5841023 > 0) {
                    this.f_5841023--;
                    this.m_9395215();
                }
            } else if (buttonWidget.id == 5) {
                RecipeButton recipeButton = (RecipeButton)buttonWidget;
                C_4359457.m_8687810(
                    recipeButton.getRecipe(this.f_5494294.player.inventory, this.f_7845857),
                    this.f_5494294.player.inventory,
                    this.f_6595925,
                    this.f_5494294,
                    this.f_7851776
                );
                if (!this.m_7580910() && recipeButton.getRecipes().m_4537944() == 1) {
                    this.m_7710118();
                }
            } else if (buttonWidget.id == 4) {
                this.f_7930157.setToggled(false);
                this.f_7930157 = (RecipeBookTabButton)buttonWidget;
                this.f_7930157.setToggled(true);
                this.f_8854305 = this.f_7930157.getTab();
                this.f_5841023 = 0;
                this.m_9395215();
            } else if (buttonWidget.id == 3) {
                this.f_5494294.player.getRecipeBook().setFilteringCraftable(!this.f_5494294.player.getRecipeBook().isFilteringCraftable());
                this.f_8227638.setToggled(this.f_5494294.player.getRecipeBook().isFilteringCraftable());
                this.m_9395215();
            }

            this.m_9114493();
        }
    }

    public void m_6128307(int i, int j) {
        this.m_8018745();
        this.m_9395215();
        this.m_9114493();
        this.m_1316976(i, j);
    }

    @Override
    public void recipesShown(Identifier identifier) {
        this.f_5494294.player.onRecipeDisplayed(identifier);

        for (Entry<CreativeModeTab, List<RecipeCollection>> entry : this.f_1440328.entrySet()) {
            for (RecipeCollection recipeCollection : entry.getValue()) {
                if (recipeCollection.m_5219683().contains(identifier)) {
                    recipeCollection.m_5219683().clear();
                }
            }
        }
    }

    @Override
    public void m_8341293(Recipe recipe) {
        C_4359457.m_8687810(recipe, this.f_5494294.player.inventory, this.f_6595925, this.f_5494294, this.f_7851776);
    }

    public void m_1354677() {
        Keyboard.enableRepeatEvents(false);
        if (this.f_5494294 != null && this.f_5494294.getNetworkHandler() != null) {
            this.f_5494294
                .getNetworkHandler()
                .sendPacket(
                    new RecipeBookUpdateC2SPacket(
                        this.f_5494294.player.getRecipeBook().isGuiOpen(), this.f_5494294.player.getRecipeBook().isFilteringCraftable()
                    )
                );
        }
    }

    public int m_6232308() {
        return 147;
    }

    static {
        f_8644392.add("white");
        f_8644392.add("orange");
        f_8644392.add("magenta");
        f_8644392.add("lightBlue");
        f_8644392.add("yellow");
        f_8644392.add("lime");
        f_8644392.add("pink");
        f_8644392.add("gray");
        f_8644392.add("silver");
        f_8644392.add("cyan");
        f_8644392.add("purple");
        f_8644392.add("blue");
        f_8644392.add("brown");
        f_8644392.add("green");
        f_8644392.add("red");
        f_8644392.add("black");
        f_4455013.add("oak");
        f_4455013.add("darkOak");
        f_4455013.add("dark_oak");
        f_4455013.add("big_oak");
        f_4455013.add("jungle");
        f_4455013.add("acacia");
        f_4455013.add("birch");
        f_4455013.add("spruce");
        f_7499420.add("doorOak");
        f_7499420.add("doorSpruce");
        f_7499420.add("doorBirch");
        f_7499420.add("doorJungle");
        f_7499420.add("doorAcacia");
        f_7499420.add("doorDarkOak");
        f_5592605.add("fence");
        f_5592605.add("birchFence");
        f_5592605.add("spruceFence");
        f_5592605.add("jungleFence");
        f_5592605.add("acaciaFence");
        f_5592605.add("darkOakFence");
        f_1600690.add("fenceGate");
        f_1600690.add("birchFenceGate");
        f_1600690.add("spruceFenceGate");
        f_1600690.add("jungleFenceGate");
        f_1600690.add("acaciaFenceGate");
        f_1600690.add("darkOakFenceGate");
        f_6554155.add("stairsWood");
        f_6554155.add("stairsWoodBirch");
        f_6554155.add("stairsWoodSpruce");
        f_6554155.add("stairsWoodJungle");
        f_6554155.add("stairsWoodAcacia");
        f_6554155.add("stairsWoodDarkOak");
    }
}

