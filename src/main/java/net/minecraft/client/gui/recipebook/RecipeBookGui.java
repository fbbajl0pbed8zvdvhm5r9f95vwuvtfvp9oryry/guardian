package net.minecraft.client.gui.recipebook;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.RecipeCollection;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.RecipeBookTabButton;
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
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.ShapedRecipe;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.ResultInventory;
import net.minecraft.inventory.menu.CraftingTableMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.PlayerMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.item.StackedContents;
import net.minecraft.network.packet.c2s.play.PlaceRecipeC2SPacket;
import net.minecraft.network.packet.c2s.play.RecipeBookUpdateC2SPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import net.minecraft.unmapped.C_2731603;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class RecipeBookGui extends GuiElement implements RecipeShownListener, C_2731603 {
    private static final Identifier RECIPE_BOOK_LOCATION = new Identifier("textures/gui/recipe_book.png");
    private int offset;
    private int width;
    private int height;
    private static final Logger f_1747437 = LogManager.getLogger();
    private final GhostRecipe ghostRecipe = new GhostRecipe();
    private final List<RecipeBookTabButton> tabButtons = Lists.newArrayList();
    private RecipeBookTabButton selectedTabButton;
    private ToggleButton filterButton;
    private ToggleButton f_6138568;
    private ToggleButton f_9426620;
    private CreativeModeTab f_0136727;
    private InventoryMenu inventoryMenu;
    private CraftingInventory inventory;
    private Minecraft minecraft;
    private TextRenderer f_3496945;
    private int f_9839092;
    private int f_0428869;
    private int f_1700983;
    private TextFieldWidget searchField;
    private String f_2918653 = "";
    private String prevSearch = "";
    private final Map<CreativeModeTab, List<RecipeCollection>> f_0803352 = Maps.newHashMap();
    private List<RecipeCollection> f_8893447 = Lists.newArrayList();
    private Map<String, Integer> f_7132081 = Maps.newHashMap();
    private Map<CreativeModeTab, Map<String, Integer>> f_6511681 = Maps.newHashMap();
    private final RecipeBookPage page = new RecipeBookPage();
    private StackedContents contents = new StackedContents();
    private RecipeBook recipeBook;
    private int inventoryChangedCount;

    public void init(int i, int j, Minecraft minecraft, TextRenderer textRenderer, boolean bl, InventoryMenu inventoryMenu, CraftingInventory craftingInventory) {
        this.minecraft = minecraft;
        this.f_3496945 = textRenderer;
        this.width = i;
        this.height = j;
        this.inventoryMenu = inventoryMenu;
        this.inventory = craftingInventory;
        this.recipeBook = minecraft.player.getRecipeBook();
        this.inventoryChangedCount = minecraft.player.inventory.getChangedCount();
        if (this.isGuiOpen()) {
            this.initGui(bl, craftingInventory);
        }

        Keyboard.enableRepeatEvents(true);
    }

    public void initGui(boolean bl, CraftingInventory craftingInventory) {
        this.tabButtons.clear();
        this.offset = bl ? 0 : 86;
        int i = (this.width - 147) / 2 - this.offset;
        int j = (this.height - 166) / 2;
        this.contents.clear();
        this.minecraft.player.inventory.fill(this.contents, false);
        craftingInventory.fill(this.contents);
        this.m_7156300();
        this.searchField = new TextFieldWidget(0, this.f_3496945, i + 25, j + 14, 89, this.f_3496945.fontHeight + 5);
        this.searchField.setMaxLength(15);
        this.searchField.setHasBorder(false);
        this.searchField.setVisible(true);
        this.searchField.setEditableColor(16777215);
        this.f_6138568 = new ToggleButton(0, i + 93, j + 137, 12, 17, false);
        this.f_6138568.setTexture(1, 208, 13, 18, RECIPE_BOOK_LOCATION);
        this.f_9426620 = new ToggleButton(0, i + 38, j + 137, 12, 17, true);
        this.f_9426620.setTexture(1, 208, 13, 18, RECIPE_BOOK_LOCATION);
        this.page.init(this.minecraft);
        this.page.addListener(this);
        this.filterButton = new ToggleButton(0, i + 110, j + 12, 26, 16, this.minecraft.player.getRecipeBook().isFilteringCraftable());
        this.filterButton.setTexture(152, 41, 28, 18, RECIPE_BOOK_LOCATION);
        this.selectedTabButton = new RecipeBookTabButton(0, CreativeModeTab.SEARCH, RECIPE_BOOK_LOCATION);
        this.selectedTabButton.setToggled(true);
        this.tabButtons.add(this.selectedTabButton);
        this.f_0136727 = CreativeModeTab.SEARCH;
        this.tabButtons.add(new RecipeBookTabButton(0, CreativeModeTab.TOOLS, RECIPE_BOOK_LOCATION));
        this.tabButtons.add(new RecipeBookTabButton(0, CreativeModeTab.BUILDING_BLOCKS, RECIPE_BOOK_LOCATION));
        this.tabButtons.add(new RecipeBookTabButton(0, CreativeModeTab.MISC, RECIPE_BOOK_LOCATION));
        this.tabButtons.add(new RecipeBookTabButton(0, CreativeModeTab.REDSTONE, RECIPE_BOOK_LOCATION));
        this.updateTabs();
        this.m_7530250();
        this.m_1032813(true);
    }

    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    public int updatePosition(boolean bl, int i, int j) {
        int k;
        if (this.isGuiOpen() && !bl) {
            k = 177 + (i - j - 200) / 2;
        } else {
            k = (i - j) / 2;
        }

        return k;
    }

    public boolean hasClickedOutside(int i, int j, int k, int l, int m, int n) {
        if (!this.isGuiOpen()) {
            return false;
        }

        boolean bl = k < i || l < j || k >= i + m || l >= j + n;
        boolean bl2 = i - 147 - this.selectedTabButton.getWidth() < k && k < i && j < l && l < j + n;
        return bl && bl2 && !this.minecraft.player.inventory.getCursorItem().isEmpty();
    }

    private void m_7156300() {
        this.f_0803352.clear();
        this.f_6511681.clear();

        for (Recipe recipe : this.recipeBook.getRecipes()) {
            if (!recipe.isSpecial() && this.m_3016974(recipe)) {
                CreativeModeTab creativeModeTab = this.m_0103149(recipe.getResult().getItem().getCreativeModeTab());
                this.m_0639023(creativeModeTab, recipe, this.recipeBook.willHighlight(recipe));
                this.m_0639023(CreativeModeTab.SEARCH, recipe, this.recipeBook.willHighlight(recipe));
                this.m_8287062(creativeModeTab, recipe);
                this.m_8287062(CreativeModeTab.SEARCH, recipe);
            }
        }
    }

    public void m_8287062(CreativeModeTab creativeModeTab, Recipe recipe) {
        Map<String, Integer> map;
        if (this.f_6511681.containsKey(creativeModeTab)) {
            map = this.f_6511681.get(creativeModeTab);
        } else {
            map = Maps.newHashMap();
            this.f_6511681.put(creativeModeTab, map);
        }

        String string = "";

        for (String string2 : recipe.getResult().getTooltip(this.minecraft.player, this.minecraft.options.advancedItemTooltips)) {
            string = string + Formatting.strip(string2).toLowerCase(Locale.ROOT);
        }

        map.put(string, CraftingManager.getId(recipe));
    }

    protected boolean m_3016974(Recipe recipe) {
        return true;
    }

    private RecipeCollection m_0639023(CreativeModeTab creativeModeTab, Recipe recipe, boolean bl) {
        List<RecipeCollection> list;
        if (this.f_0803352.containsKey(creativeModeTab)) {
            list = this.f_0803352.get(creativeModeTab);
        } else {
            list = Lists.newArrayList();
            this.f_0803352.put(creativeModeTab, list);
        }

        RecipeCollection recipeCollection = null;

        for (RecipeCollection recipeCollection2 : list) {
            Recipe recipe2 = recipeCollection2.m_6810576();
            String string = recipe2 == null ? "" : recipe2.getGroup();
            if (!"".equals(string) && string.equals(recipe.getGroup())) {
                recipeCollection = recipeCollection2;
                break;
            }
        }

        if (recipeCollection == null) {
            recipeCollection = new RecipeCollection();
            list.add(recipeCollection);
        }

        recipeCollection.m_0853721(recipe, bl);
        if (this.contents.canCraft(recipe, null)) {
            recipeCollection.m_8245161(recipe);
        }

        return recipeCollection;
    }

    private CreativeModeTab m_0103149(@Nullable CreativeModeTab creativeModeTab) {
        if (creativeModeTab == CreativeModeTab.BUILDING_BLOCKS || creativeModeTab == CreativeModeTab.TOOLS || creativeModeTab == CreativeModeTab.REDSTONE) {
            return creativeModeTab;
        } else {
            return creativeModeTab == CreativeModeTab.COMBAT ? CreativeModeTab.TOOLS : CreativeModeTab.MISC;
        }
    }

    private void m_2396433() {
        for (List<RecipeCollection> list : this.f_0803352.values()) {
            for (RecipeCollection recipeCollection : list) {
                recipeCollection.m_4553054(this.contents);
            }
        }
    }

    public void toggleGuiOpen() {
        this.setGuiOpen(!this.isGuiOpen());
    }

    public boolean isGuiOpen() {
        return this.recipeBook.isGuiOpen();
    }

    private void setGuiOpen(boolean bl) {
        this.recipeBook.setGuiOpen(bl);
        this.sendUpdate(this.minecraft);
    }

    public void clickSlot(@Nullable InventorySlot inventorySlot) {
        if (this.isGuiOpen()) {
            if (inventorySlot != null && inventorySlot.index <= 9) {
                this.ghostRecipe.clear();
            }
        }
    }

    private void m_1032813(boolean bl) {
        this.m_2188437(bl);
        this.m_1174393();
        this.m_4739369();
    }

    private void m_1174393() {
        int i = this.m_6843166();
        if (this.f_1700983 != i) {
            this.m_0029920(i);
            if (this.f_9839092 < this.f_0428869 + 1) {
                this.f_0428869 = this.f_9839092 - 1;
                this.m_0029920(this.m_6843166());
            }
        }
    }

    private int m_6843166() {
        List<RecipeCollection> list = Lists.newArrayList();
        int i = this.f_0428869 * 20;
        int j = 0;
        int k = 0;

        for (RecipeCollection recipeCollection : this.f_8893447) {
            boolean bl = false;

            for (Recipe recipe : recipeCollection.m_9458892()) {
                if (this.f_7132081.values().contains(CraftingManager.getId(recipe))) {
                    bl = true;
                    break;
                }
            }

            if (bl && (!this.minecraft.player.getRecipeBook().isFilteringCraftable() || recipeCollection.m_2841710())) {
                k++;
                if (j < i) {
                    j++;
                } else if (k - i <= 20) {
                    list.add(recipeCollection);
                }
            }
        }

        this.page.m_5566077(list);
        return k;
    }

    private void m_0029920(int i) {
        this.f_1700983 = i;
        this.f_9839092 = i < 20 ? 1 : (int)Math.ceil(i / 20.0);
    }

    private void m_7530250() {
        if (this.f_0803352.containsKey(this.f_0136727)) {
            this.f_8893447.clear();
            this.f_8893447.addAll(this.f_0803352.get(this.f_0136727));
        }
    }

    private void m_2188437(boolean bl) {
        if (bl || this.f_2918653.isEmpty()) {
            this.f_7132081.clear();
            if (this.f_6511681.containsKey(this.f_0136727)) {
                this.f_7132081.putAll(this.f_6511681.get(this.f_0136727));
            }
        }

        if (!this.f_2918653.isEmpty()) {
            if (this.f_2918653.contains(this.prevSearch)) {
                Iterator<Entry<String, Integer>> iterator = this.f_7132081.entrySet().iterator();

                while (iterator.hasNext()) {
                    Entry<String, Integer> entry = iterator.next();
                    String string = entry.getKey();
                    if (!string.contains(this.f_2918653)) {
                        iterator.remove();
                    }
                }
            } else if (!this.f_2918653.contains(this.prevSearch)) {
                this.f_7132081.clear();
                Map<String, Integer> map = Maps.newHashMap();
                if (this.f_6511681.containsKey(this.f_0136727)) {
                    map.putAll(this.f_6511681.get(this.f_0136727));
                }

                for (String string2 : map.keySet()) {
                    if (string2.contains(this.f_2918653)) {
                        this.f_7132081.put(string2, map.get(string2));
                    }
                }
            }
        }
    }

    private void updateTabs() {
        int i = 0;
        int j = (this.width - 147) / 2 - this.offset - 30;
        int k = (this.height - 166) / 2 + 3;
        int l = 27;

        for (RecipeBookTabButton recipeBookTabButton : this.tabButtons) {
            List<RecipeCollection> list = this.f_0803352.get(recipeBookTabButton.getTab());
            if ((list == null || list.isEmpty()) && recipeBookTabButton.getTab() != CreativeModeTab.SEARCH) {
                recipeBookTabButton.visible = false;
            } else {
                recipeBookTabButton.visible = true;
                recipeBookTabButton.setPosition(j, k + 27 * i++);
                if (list != null) {
                    boolean bl = false;
                    Iterator var9 = list.iterator();

                    while (true) {
                        if (var9.hasNext()) {
                            RecipeCollection recipeCollection = (RecipeCollection)var9.next();
                            if (recipeCollection.m_5219683().isEmpty()) {
                                continue;
                            }

                            bl = true;
                        }

                        if (bl) {
                            recipeBookTabButton.startAnimation();
                        }
                        break;
                    }
                }
            }
        }
    }

    private void m_4739369() {
        this.f_6138568.visible = this.f_0428869 < this.f_9839092 - 1;
        this.f_9426620.visible = this.f_0428869 > 0;
    }

    public void tick() {
        if (this.isGuiOpen()) {
            if (this.inventoryChangedCount != this.minecraft.player.inventory.getChangedCount()) {
                this.contents.clear();
                this.minecraft.player.inventory.fill(this.contents, false);
                this.inventory.fill(this.contents);
                this.m_2396433();
                this.m_1032813(true);
                this.inventoryChangedCount = this.minecraft.player.inventory.getChangedCount();
            }
        }
    }

    public void render(int i, int j, float f) {
        if (this.isGuiOpen()) {
            Lighting.turnOnGui();
            GlStateManager.disableLighting();
            GlStateManager.pushMatrix();
            GlStateManager.translatef(0.0F, 0.0F, 100.0F);
            this.minecraft.getTextureManager().bind(RECIPE_BOOK_LOCATION);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            int k = (this.width - 147) / 2 - this.offset;
            int l = (this.height - 166) / 2;
            this.drawTexture(k, l, 1, 1, 147, 166);
            this.searchField.render();
            String string = this.f_0428869 + 1 + "/" + Math.max(this.f_9839092, 1);
            int m = this.f_3496945.getWidth(string);
            this.f_3496945.draw(string, k - m / 2 + 73, l + 141, -1);
            Lighting.turnOff();

            for (RecipeBookTabButton recipeBookTabButton : this.tabButtons) {
                recipeBookTabButton.render(this.minecraft, i, j, f);
            }

            this.f_9426620.render(this.minecraft, i, j, f);
            this.f_6138568.render(this.minecraft, i, j, f);
            this.filterButton.render(this.minecraft, i, j, f);
            this.page.m_1680564(k, l, 147, 166, i, j, f);
            GlStateManager.popMatrix();
        }
    }

    public void renderTooltip(int i, int j, int k, int l) {
        if (this.isGuiOpen()) {
            this.page.renderTooltip(k, l);
            if (this.filterButton.isHovered()) {
                String string = I18n.translate(this.filterButton.isToggled() ? "gui.toggleRecipes.craftable" : "gui.toggleRecipes.all");
                if (this.minecraft.screen != null) {
                    this.minecraft.screen.renderTooltip(string, k, l);
                }
            }

            this.renderGhostRecipeTooltip(i, j, k, l);
        }
    }

    private void renderGhostRecipeTooltip(int i, int j, int k, int l) {
        ItemStack itemStack = null;

        for (int m = 0; m < this.ghostRecipe.size(); m++) {
            GhostRecipe.GhostIngredient ghostIngredient = this.ghostRecipe.getIngredient(m);
            int n = ghostIngredient.getX() + i;
            int o = ghostIngredient.getY() + j;
            if (k >= n && l >= o && k < n + 16 && l < o + 16) {
                itemStack = ghostIngredient.getItem();
            }
        }

        if (itemStack != null && this.minecraft.screen != null) {
            this.minecraft.screen.renderTooltip(this.minecraft.screen.getTooltip(itemStack), k, l);
        }
    }

    public void m_6289731(int i, int j, boolean bl, boolean bl2, float f) {
        if (!this.isGuiOpen() || !bl2) {
            Lighting.turnOnGui();
            GlStateManager.disableLighting();

            for (int k = 0; k < this.ghostRecipe.size(); k++) {
                GhostRecipe.GhostIngredient ghostIngredient = this.ghostRecipe.getIngredient(k);
                int l = ghostIngredient.getX() + i;
                int m = ghostIngredient.getY() + j;
                if (k == 0 && bl) {
                    GuiElement.fill(l - 4, m - 4, l + 20, m + 20, 822018048);
                } else {
                    GuiElement.fill(l, m, l + 16, m + 16, 822018048);
                }

                ghostIngredient.m_4279654(f);
                GlStateManager.disableLighting();
                this.minecraft.getItemRenderer().renderGuiItem(this.minecraft.player, ghostIngredient.getItem(), l, m);
                GlStateManager.depthFunc(516);
                GuiElement.fill(l, m, l + 16, m + 16, 822083583);
                GlStateManager.depthFunc(515);
                if (k == 0 && ghostIngredient.getItem().getSize() > 1) {
                    this.minecraft
                        .getItemRenderer()
                        .renderGuiItemDecorations(this.f_3496945, ghostIngredient.getItem(), l, m, ghostIngredient.getItem().getSize() + "");
                }

                GlStateManager.enableLighting();
            }

            Lighting.turnOff();
        }
    }

    public boolean mouseClicked(int i, int j, int k) {
        if (!this.isGuiOpen() || this.minecraft.player.isSpectator()) {
            return false;
        }

        if (k != 0) {
            return false;
        }

        if (!this.searchField.mouseClicked(i, j, k) && !this.page.m_3370892(i, j, k)) {
            for (RecipeBookTabButton recipeBookTabButton : this.tabButtons) {
                if (recipeBookTabButton.active && recipeBookTabButton.mouseClicked(this.minecraft, i, j)) {
                    recipeBookTabButton.playClickSound(this.minecraft.getSoundManager());
                    if (this.selectedTabButton.getTab() != recipeBookTabButton.getTab()) {
                        this.selectedTabButton.setToggled(false);
                        this.selectedTabButton = recipeBookTabButton;
                        this.selectedTabButton.setToggled(true);
                        this.f_0136727 = this.selectedTabButton.getTab();
                        this.f_0428869 = 0;
                        this.m_7530250();
                        this.m_1032813(true);
                    }

                    return true;
                }
            }

            if (this.f_6138568.mouseClicked(this.minecraft, i, j)) {
                this.f_0428869++;
                this.m_1032813(false);
                return true;
            } else if (this.f_9426620.mouseClicked(this.minecraft, i, j)) {
                this.f_0428869--;
                this.m_1032813(false);
                return true;
            } else if (this.filterButton.mouseClicked(this.minecraft, i, j)) {
                this.minecraft.player.getRecipeBook().setFilteringCraftable(!this.minecraft.player.getRecipeBook().isFilteringCraftable());
                this.filterButton.setToggled(this.minecraft.player.getRecipeBook().isFilteringCraftable());
                this.sendUpdate(this.minecraft);
                this.m_1174393();
                this.m_4739369();
                return true;
            } else {
                return false;
            }
        } else {
            return true;
        }
    }

    public void m_0483566() {
        if (this.isGuiOpen() && this.page.m_9476541(this.isOffset())) {
            this.toggleGuiOpen();
        }
    }

    public boolean keyPressed(char c, int i) {
        if (!this.isGuiOpen()) {
            return false;
        }

        if (i == 1 && !this.isOffset()) {
            this.setGuiOpen(false);
            return true;
        }

        if (i == 20 && !this.searchField.isFocused()) {
            this.searchField.setFocused(true);
        } else if (this.searchField.keyPressed(c, i)) {
            this.f_2918653 = this.searchField.getText().toLowerCase(Locale.ROOT);
            this.enablePirateSpeech(this.f_2918653);
            if (!this.f_2918653.equals(this.prevSearch)) {
                this.f_0428869 = 0;
                this.m_1032813(false);
            }

            this.prevSearch = this.f_2918653;
            return true;
        }

        return false;
    }

    private void enablePirateSpeech(String string) {
        if ("excitedze".equals(string)) {
            LanguageManager languageManager = this.minecraft.getLanguageManager();
            Language language = languageManager.getLanguage("en_pt");
            languageManager.setLanguage(language);
            this.minecraft.options.language = language.getCode();
            this.minecraft.reloadResources();
            this.f_3496945.setUnicode(this.minecraft.getLanguageManager().isUnicode() || this.minecraft.options.forceUnicodeFont);
            this.f_3496945.setBidirectional(languageManager.isBidirectional());
            this.minecraft.options.save();
            this.m_7156300();
        }
    }

    private boolean isOffset() {
        return this.offset == 86;
    }

    public void recipesUpdated() {
        if (this.isGuiOpen()) {
            this.m_7156300();
            this.m_2396433();
            this.m_7530250();
            this.m_1032813(true);
            this.updateTabs();
        }
    }

    @Override
    public void recipesShown(List<Recipe> list) {
        for (Recipe recipe : list) {
            this.minecraft.player.onRecipeDisplayed(recipe);
        }

        for (Entry<CreativeModeTab, List<RecipeCollection>> entry : this.f_0803352.entrySet()) {
            for (RecipeCollection recipeCollection : entry.getValue()) {
                if (recipeCollection.m_5219683().equals(list)) {
                    recipeCollection.m_5219683().clear();
                }
            }
        }
    }

    @Override
    public void m_8341293(Recipe recipe, int i, boolean bl) {
        ResultInventory resultInventory = null;
        if (this.inventoryMenu instanceof CraftingTableMenu) {
            resultInventory = ((CraftingTableMenu)this.inventoryMenu).resultInventory;
        } else if (this.inventoryMenu instanceof PlayerMenu) {
            resultInventory = ((PlayerMenu)this.inventoryMenu).resultInventory;
        }

        if (resultInventory != null) {
            if (this.ghostRecipe.getRecipe() != null && this.ghostRecipe.getRecipe() == recipe && !bl) {
                return;
            }

            if (!this.m_3444083() && !this.minecraft.player.isCreative()) {
                return;
            }

            if (bl) {
                this.m_3365907(recipe, this.inventoryMenu.slots, this.inventoryMenu.networkId, resultInventory);
            } else {
                List<PlaceRecipeC2SPacket.C_2959218> list = this.m_6352270(resultInventory);
                this.setGhostRecipe(recipe, this.inventoryMenu.slots);
                this.minecraft.interactionManager.placeRecipe(this.inventoryMenu.networkId, list, Lists.newArrayList(), this.minecraft.player);
                this.minecraft.player.inventory.markDirty();
            }

            if (!this.isOffset() && i == 1) {
                this.toggleGuiOpen();
            }
        }
    }

    private void m_3365907(Recipe recipe, List<InventorySlot> list, int i, ResultInventory resultInventory) {
        boolean bl = recipe.matches(this.inventory, this.minecraft.world);
        int j = this.contents.countCrafts(recipe, null);
        if (bl) {
            boolean bl2 = true;

            for (int k = 1; k < this.inventory.getSize(); k++) {
                ItemStack itemStack = this.inventory.getItem(k);
                if (!itemStack.isEmpty() && j > itemStack.getSize()) {
                    bl2 = false;
                }
            }

            if (bl2) {
                return;
            }
        }

        int l = this.m_7429013(j, bl);
        IntList intList = new IntArrayList();
        if (this.contents.canCraft(recipe, intList, l)) {
            int m = l;

            for (int n : intList) {
                int o = StackedContents.fromStackingIndex(n).getMaxSize();
                if (o < m) {
                    m = o;
                }
            }

            l = m;
            if (this.contents.canCraft(recipe, intList, l)) {
                List<PlaceRecipeC2SPacket.C_2959218> list2 = this.m_6352270(resultInventory);
                List<PlaceRecipeC2SPacket.C_2959218> list3 = Lists.newArrayList();
                this.m_4195487(recipe, list, l, intList, list3);
                this.minecraft.interactionManager.placeRecipe(i, list2, list3, this.minecraft.player);
                this.minecraft.player.inventory.markDirty();
            }
        }
    }

    @Nonnull
    private List<PlaceRecipeC2SPacket.C_2959218> m_6352270(ResultInventory resultInventory) {
        this.ghostRecipe.clear();
        PlayerInventory playerInventory = this.minecraft.player.inventory;
        List<PlaceRecipeC2SPacket.C_2959218> list = Lists.newArrayList();

        for (int i = 0; i < this.inventory.getSize(); i++) {
            ItemStack itemStack = this.inventory.getItem(i);
            if (!itemStack.isEmpty()) {
                while (itemStack.getSize() > 0) {
                    int j = playerInventory.getSlotWithSpace(itemStack);
                    if (j == -1) {
                        j = playerInventory.getEmptySlot();
                    }

                    ItemStack itemStack2 = itemStack.copy();
                    itemStack2.setSize(1);
                    if (playerInventory.addItem(j, itemStack2)) {
                        itemStack2.increase(1);
                    } else {
                        f_1747437.error("Can't find any space for item in inventory");
                    }

                    this.inventory.removeItem(i, 1);
                    int k = i + 1;
                    list.add(new PlaceRecipeC2SPacket.C_2959218(itemStack2.copy(), k, j));
                }
            }
        }

        this.inventory.clear();
        resultInventory.clear();
        return list;
    }

    private int m_7429013(int i, boolean bl) {
        int j = 1;
        if (Screen.isShiftDown()) {
            j = i;
        } else if (bl) {
            j = 64;

            for (int k = 0; k < this.inventory.getSize(); k++) {
                ItemStack itemStack = this.inventory.getItem(k);
                if (!itemStack.isEmpty() && j > itemStack.getSize()) {
                    j = itemStack.getSize();
                }
            }

            if (j < 64) {
                j++;
            }
        }

        return j;
    }

    private void m_4195487(Recipe recipe, List<InventorySlot> list, int i, IntList intList, List<PlaceRecipeC2SPacket.C_2959218> list2) {
        int j = this.inventory.getWidth();
        int k = this.inventory.getHeight();
        if (recipe instanceof ShapedRecipe) {
            ShapedRecipe shapedRecipe = (ShapedRecipe)recipe;
            j = shapedRecipe.getWidth();
            k = shapedRecipe.getHeight();
        }

        int l = 1;
        Iterator<Integer> iterator = intList.iterator();

        for (int m = 0; m < this.inventory.getWidth() && k != m; m++) {
            for (int n = 0; n < this.inventory.getHeight(); n++) {
                if (j == n || !iterator.hasNext()) {
                    l += this.inventory.getWidth() - n;
                    break;
                }

                InventorySlot inventorySlot = list.get(l);
                ItemStack itemStack = StackedContents.fromStackingIndex(iterator.next());
                if (itemStack.isEmpty()) {
                    l++;
                } else {
                    for (int o = 0; o < i; o++) {
                        PlaceRecipeC2SPacket.C_2959218 c_2959218 = this.m_7553127(l, inventorySlot, itemStack);
                        if (c_2959218 != null) {
                            list2.add(c_2959218);
                        }
                    }

                    l++;
                }
            }

            if (!iterator.hasNext()) {
                break;
            }
        }
    }

    @Nullable
    private PlaceRecipeC2SPacket.C_2959218 m_7553127(int i, InventorySlot inventorySlot, ItemStack itemStack) {
        PlayerInventory playerInventory = this.minecraft.player.inventory;
        int j = playerInventory.getSlot(itemStack);
        if (j == -1) {
            return null;
        }

        ItemStack itemStack2 = playerInventory.getItem(j).copy();
        if (itemStack2.isEmpty()) {
            return null;
        }

        if (itemStack2.getSize() > 1) {
            playerInventory.removeItem(j, 1);
        } else {
            playerInventory.removeItemQuietly(j);
        }

        itemStack2.setSize(1);
        if (inventorySlot.getItem().isEmpty()) {
            inventorySlot.setItem(itemStack2);
        } else {
            inventorySlot.getItem().increase(1);
        }

        return new PlaceRecipeC2SPacket.C_2959218(itemStack2, i, j);
    }

    private boolean m_3444083() {
        PlayerInventory playerInventory = this.minecraft.player.inventory;

        for (int i = 0; i < this.inventory.getSize(); i++) {
            ItemStack itemStack = this.inventory.getItem(i);
            if (!itemStack.isEmpty()) {
                int j = playerInventory.getSlotWithSpace(itemStack);
                if (j == -1) {
                    j = playerInventory.getEmptySlot();
                }

                if (j == -1) {
                    return false;
                }
            }
        }

        return true;
    }

    private void setGhostRecipe(Recipe recipe, List<InventorySlot> list) {
        ItemStack itemStack = recipe.getResult();
        this.ghostRecipe.setRecipe(recipe);
        int i = 1;
        this.ghostRecipe.addIngredient(new GhostRecipe.GhostIngredient(Lists.newArrayList(itemStack), list.get(0).x, list.get(0).y));
        int j = this.inventory.getWidth();
        int k = this.inventory.getHeight();
        if (recipe instanceof ShapedRecipe) {
            ShapedRecipe shapedRecipe = (ShapedRecipe)recipe;
            j = shapedRecipe.getWidth();
            k = shapedRecipe.getHeight();
        }

        Iterator<Ingredient> iterator = recipe.getIngredients().iterator();

        for (int l = 0; l < k; l++) {
            for (int m = 0; m < j; m++) {
                InventorySlot inventorySlot = list.get(i);
                i++;
                if (iterator.hasNext()) {
                    Ingredient ingredient = iterator.next();
                    if (!ingredient.equals(Ingredient.EMPTY)) {
                        this.ghostRecipe.addIngredient(new GhostRecipe.GhostIngredient(Arrays.asList(ingredient.getItems()), inventorySlot.x, inventorySlot.y));
                    }
                }
            }

            if (j < this.inventory.getWidth()) {
                i += this.inventory.getWidth() - j;
            }
        }
    }

    private void sendUpdate(@Nullable Minecraft minecraft) {
        if (minecraft != null && minecraft.getNetworkHandler() != null) {
            minecraft.getNetworkHandler()
                .sendPacket(
                    new RecipeBookUpdateC2SPacket(minecraft.player.getRecipeBook().isGuiOpen(), minecraft.player.getRecipeBook().isFilteringCraftable())
                );
        }
    }
}

