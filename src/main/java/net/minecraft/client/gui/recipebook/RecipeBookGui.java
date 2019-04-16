package net.minecraft.client.gui.recipebook;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.RecipeCollection;
import net.minecraft.client.crafting.ClientRecipeBook;
import net.minecraft.client.crafting.RecipeBookGroup;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.RecipeBookTabButton;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.ToggleButton;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.language.Language;
import net.minecraft.client.resource.language.LanguageManager;
import net.minecraft.client.search.SearchRegistry;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.inventory.menu.AbstractRecipeMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.StackedContents;
import net.minecraft.network.packet.c2s.play.RecipeBookUpdateC2SPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_60019681;

@Environment(EnvType.CLIENT)
public class RecipeBookGui extends GuiElement implements Widget, GuiEventListener, RecipeShownListener, C_60019681<Ingredient> {
    protected static final Identifier RECIPE_BOOK_LOCATION = new Identifier("textures/gui/recipe_book.png");
    private int offset;
    private int width;
    private int height;
    protected final GhostRecipe ghostRecipe = new GhostRecipe();
    private final List<RecipeBookTabButton> tabButtons = Lists.newArrayList();
    private RecipeBookTabButton selectedTabButton;
    protected ToggleButton filterButton;
    protected AbstractRecipeMenu<?> menu;
    protected Minecraft minecraft;
    private TextFieldWidget searchField;
    private String prevSearch = "";
    protected ClientRecipeBook recipeBook;
    protected final RecipeBookPage page = new RecipeBookPage();
    protected final StackedContents contents = new StackedContents();
    private int inventoryChangedCount;
    private boolean f_31213007;

    public void init(int i, int j, Minecraft minecraft, boolean bl, AbstractRecipeMenu<?> abstractRecipeMenu) {
        this.minecraft = minecraft;
        this.width = i;
        this.height = j;
        this.menu = abstractRecipeMenu;
        minecraft.player.menu = abstractRecipeMenu;
        this.recipeBook = minecraft.player.getRecipeBook();
        this.inventoryChangedCount = minecraft.player.inventory.getChangedCount();
        if (this.isGuiOpen()) {
            this.initGui(bl);
        }

        minecraft.keyboardHandler.setSendRepeatsToGui(true);
    }

    public void initGui(boolean bl) {
        this.offset = bl ? 0 : 86;
        int i = (this.width - 147) / 2 - this.offset;
        int j = (this.height - 166) / 2;
        this.contents.clear();
        this.minecraft.player.inventory.fill(this.contents);
        this.menu.populateRecipeFinder(this.contents);
        String string = this.searchField != null ? this.searchField.getText() : "";
        this.searchField = new TextFieldWidget(this.minecraft.textRenderer, i + 25, j + 14, 80, 9 + 5, I18n.translate("itemGroup.search"));
        this.searchField.setMaxLength(50);
        this.searchField.setHasBorder(false);
        this.searchField.setVisible(true);
        this.searchField.setEditableColor(16777215);
        this.searchField.setText(string);
        this.page.init(this.minecraft, i, j);
        this.page.addListener(this);
        this.filterButton = new ToggleButton(i + 110, j + 12, 26, 16, this.recipeBook.isFilteringCraftable(this.menu));
        this.m_12926873();
        this.tabButtons.clear();

        for (RecipeBookGroup recipeBookGroup : ClientRecipeBook.getTabs(this.menu)) {
            this.tabButtons.add(new RecipeBookTabButton(recipeBookGroup));
        }

        if (this.selectedTabButton != null) {
            this.selectedTabButton = this.tabButtons
                .stream()
                .filter(recipeBookTabButton -> recipeBookTabButton.getTab().equals(this.selectedTabButton.getTab()))
                .findFirst()
                .orElse(null);
        }

        if (this.selectedTabButton == null) {
            this.selectedTabButton = this.tabButtons.get(0);
        }

        this.selectedTabButton.setToggled(true);
        this.updateCollections(false);
        this.updateTabs();
    }

    @Override
    public boolean m_92379633(boolean bl) {
        return false;
    }

    protected void m_12926873() {
        this.filterButton.setTexture(152, 41, 28, 18, RECIPE_BOOK_LOCATION);
    }

    public void removed() {
        this.searchField = null;
        this.selectedTabButton = null;
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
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

    public void toggleGuiOpen() {
        this.setGuiOpen(!this.isGuiOpen());
    }

    public boolean isGuiOpen() {
        return this.recipeBook.isGuiOpen();
    }

    protected void setGuiOpen(boolean bl) {
        this.recipeBook.setGuiOpen(bl);
        if (!bl) {
            this.page.setInvisible();
        }

        this.sendUpdate();
    }

    public void clickSlot(@Nullable InventorySlot inventorySlot) {
        if (inventorySlot != null && inventorySlot.index < this.menu.getCraftingSlotCount()) {
            this.ghostRecipe.clear();
            if (this.isGuiOpen()) {
                this.updateContents();
            }
        }
    }

    private void updateCollections(boolean bl) {
        List<RecipeCollection> list = this.recipeBook.getResultsForGroup(this.selectedTabButton.getTab());
        list.forEach(
            recipeCollection -> recipeCollection.updateCraftableAndFittingRecipes(
                this.contents, this.menu.getCraftingWidth(), this.menu.getCraftingHeight(), this.recipeBook
            )
        );
        List<RecipeCollection> list2 = Lists.newArrayList(list);
        list2.removeIf(recipeCollection -> !recipeCollection.hasKnownRecipes());
        list2.removeIf(recipeCollection -> !recipeCollection.hasFittingRecipes());
        String string = this.searchField.getText();
        if (!string.isEmpty()) {
            ObjectSet<RecipeCollection> objectSet = new ObjectLinkedOpenHashSet<>(
                this.minecraft.getSearchTree(SearchRegistry.RECIPE_COLLECTIONS).search(string.toLowerCase(Locale.ROOT))
            );
            list2.removeIf(recipeCollection -> !objectSet.contains(recipeCollection));
        }

        if (this.recipeBook.isFilteringCraftable(this.menu)) {
            list2.removeIf(recipeCollection -> !recipeCollection.hasCraftableRecipes());
        }

        this.page.updateCollections(list2, bl);
    }

    private void updateTabs() {
        int i = (this.width - 147) / 2 - this.offset - 30;
        int j = (this.height - 166) / 2 + 3;
        int k = 27;
        int l = 0;

        for (RecipeBookTabButton recipeBookTabButton : this.tabButtons) {
            RecipeBookGroup recipeBookGroup = recipeBookTabButton.getTab();
            if (recipeBookGroup == RecipeBookGroup.SEARCH || recipeBookGroup == RecipeBookGroup.FURNACE_SEARCH) {
                recipeBookTabButton.visible = true;
                recipeBookTabButton.setPosition(i, j + 27 * l++);
            } else if (recipeBookTabButton.updateVisibility(this.recipeBook)) {
                recipeBookTabButton.setPosition(i, j + 27 * l++);
                recipeBookTabButton.startAnimation(this.minecraft);
            }
        }
    }

    public void tick() {
        if (this.isGuiOpen()) {
            if (this.inventoryChangedCount != this.minecraft.player.inventory.getChangedCount()) {
                this.updateContents();
                this.inventoryChangedCount = this.minecraft.player.inventory.getChangedCount();
            }
        }
    }

    private void updateContents() {
        this.contents.clear();
        this.minecraft.player.inventory.fill(this.contents);
        this.menu.populateRecipeFinder(this.contents);
        this.updateCollections(false);
    }

    @Override
    public void render(int i, int j, float f) {
        if (this.isGuiOpen()) {
            Lighting.turnOnGui();
            GlStateManager.disableLighting();
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, 0.0F, 100.0F);
            this.minecraft.getTextureManager().bind(RECIPE_BOOK_LOCATION);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            int k = (this.width - 147) / 2 - this.offset;
            int l = (this.height - 166) / 2;
            this.drawTexture(k, l, 1, 1, 147, 166);
            this.searchField.render(i, j, f);
            Lighting.turnOff();

            for (RecipeBookTabButton recipeBookTabButton : this.tabButtons) {
                recipeBookTabButton.render(i, j, f);
            }

            this.filterButton.render(i, j, f);
            this.page.render(k, l, i, j, f);
            GlStateManager.popMatrix();
        }
    }

    public void renderTooltip(int i, int j, int k, int l) {
        if (this.isGuiOpen()) {
            this.page.renderTooltip(k, l);
            if (this.filterButton.isHovered()) {
                String string = this.m_90599221();
                if (this.minecraft.screen != null) {
                    this.minecraft.screen.renderTooltip(string, k, l);
                }
            }

            this.renderGhostRecipeTooltip(i, j, k, l);
        }
    }

    protected String m_90599221() {
        return I18n.translate(this.filterButton.isToggled() ? "gui.recipebook.toggleRecipes.craftable" : "gui.recipebook.toggleRecipes.all");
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

    public void renderGhostRecipe(int i, int j, boolean bl, float f) {
        this.ghostRecipe.render(this.minecraft, i, j, bl, f);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (this.isGuiOpen() && !this.minecraft.player.isSpectator()) {
            if (this.page.mouseClicked(d, e, i, (this.width - 147) / 2 - this.offset, (this.height - 166) / 2, 147, 166)) {
                Recipe<?> recipe = this.page.getLastClickedRecipe();
                RecipeCollection recipeCollection = this.page.getLastClickedRecipeCollection();
                if (recipe != null && recipeCollection != null) {
                    if (!recipeCollection.isCraftable(recipe) && this.ghostRecipe.getRecipe() == recipe) {
                        return false;
                    }

                    this.ghostRecipe.clear();
                    this.minecraft.interactionManager.placeRecipe(this.minecraft.player.menu.networkId, recipe, Screen.isShiftDown());
                    if (!this.isOffset()) {
                        this.setGuiOpen(false);
                    }
                }

                return true;
            } else {
                if (this.searchField.mouseClicked(d, e, i)) {
                    return true;
                }

                if (this.filterButton.mouseClicked(d, e, i)) {
                    boolean bl = this.m_96977712();
                    this.filterButton.setToggled(bl);
                    this.sendUpdate();
                    this.updateCollections(false);
                    return true;
                }

                for (RecipeBookTabButton recipeBookTabButton : this.tabButtons) {
                    if (recipeBookTabButton.mouseClicked(d, e, i)) {
                        if (this.selectedTabButton != recipeBookTabButton) {
                            this.selectedTabButton.setToggled(false);
                            this.selectedTabButton = recipeBookTabButton;
                            this.selectedTabButton.setToggled(true);
                            this.updateCollections(true);
                        }

                        return true;
                    }
                }

                return false;
            }
        } else {
            return false;
        }
    }

    protected boolean m_96977712() {
        boolean bl = !this.recipeBook.isFilteringCraftable();
        this.recipeBook.setFilteringCraftable(bl);
        return bl;
    }

    public boolean hasClickedOutside(double d, double e, int i, int j, int k, int l, int m) {
        if (!this.isGuiOpen()) {
            return true;
        }

        boolean bl = d < i || e < j || d >= i + k || e >= j + l;
        boolean bl2 = i - 147 < d && d < i && j < e && e < j + l;
        return bl && !bl2 && !this.selectedTabButton.isHovered();
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        this.f_31213007 = false;
        if (!this.isGuiOpen() || this.minecraft.player.isSpectator()) {
            return false;
        } else if (i == 256 && !this.isOffset()) {
            this.setGuiOpen(false);
            return true;
        } else if (this.searchField.keyPressed(i, j, k)) {
            this.m_07291786();
            return true;
        } else if (this.searchField.m_17837825() && this.searchField.isVisible() && i != 256) {
            return true;
        } else if (this.minecraft.options.chatKey.matches(i, j) && !this.searchField.m_17837825()) {
            this.f_31213007 = true;
            this.searchField.setFocused(true);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean keyReleased(int i, int j, int k) {
        this.f_31213007 = false;
        return GuiEventListener.super.keyReleased(i, j, k);
    }

    @Override
    public boolean charTyped(char c, int i) {
        if (this.f_31213007) {
            return false;
        } else if (!this.isGuiOpen() || this.minecraft.player.isSpectator()) {
            return false;
        } else if (this.searchField.charTyped(c, i)) {
            this.m_07291786();
            return true;
        } else {
            return GuiEventListener.super.charTyped(c, i);
        }
    }

    @Override
    public boolean m_74503738(double d, double e) {
        return false;
    }

    private void m_07291786() {
        String string = this.searchField.getText().toLowerCase(Locale.ROOT);
        this.enablePirateSpeech(string);
        if (!string.equals(this.prevSearch)) {
            this.updateCollections(false);
            this.prevSearch = string;
        }
    }

    private void enablePirateSpeech(String string) {
        if ("excitedze".equals(string)) {
            LanguageManager languageManager = this.minecraft.getLanguageManager();
            Language language = languageManager.getLanguage("en_pt");
            if (languageManager.getLanguage().compareTo(language) == 0) {
                return;
            }

            languageManager.setLanguage(language);
            this.minecraft.options.language = language.getCode();
            this.minecraft.reloadResources();
            this.minecraft.textRenderer.setBidirectional(languageManager.isBidirectional());
            this.minecraft.options.save();
        }
    }

    private boolean isOffset() {
        return this.offset == 86;
    }

    public void recipesUpdated() {
        this.updateTabs();
        if (this.isGuiOpen()) {
            this.updateCollections(false);
        }
    }

    @Override
    public void recipesShown(List<Recipe<?>> list) {
        for (Recipe<?> recipe : list) {
            this.minecraft.player.onRecipeDisplayed(recipe);
        }
    }

    public void setGhostRecipe(Recipe<?> recipe, List<InventorySlot> list) {
        ItemStack itemStack = recipe.getResult();
        this.ghostRecipe.setRecipe(recipe);
        this.ghostRecipe.addIngredient(Ingredient.of(itemStack), list.get(0).x, list.get(0).y);
        this.m_13659771(
            this.menu.getCraftingWidth(), this.menu.getCraftingHeight(), this.menu.getCraftingResultSlotIndex(), recipe, recipe.getIngredients().iterator(), 0
        );
    }

    @Override
    public void m_77335540(Iterator<Ingredient> iterator, int i, int j, int k, int l) {
        Ingredient ingredient = iterator.next();
        if (!ingredient.isEmpty()) {
            InventorySlot inventorySlot = this.menu.slots.get(i);
            this.ghostRecipe.addIngredient(ingredient, inventorySlot.x, inventorySlot.y);
        }
    }

    protected void sendUpdate() {
        if (this.minecraft.getNetworkHandler() != null) {
            this.minecraft
                .getNetworkHandler()
                .sendPacket(
                    new RecipeBookUpdateC2SPacket(
                        this.recipeBook.isGuiOpen(),
                        this.recipeBook.isFilteringCraftable(),
                        this.recipeBook.isFurnaceGuiOpen(),
                        this.recipeBook.isFurnaceFilteringCraftable(),
                        this.recipeBook.m_49615030(),
                        this.recipeBook.m_90506216()
                    )
                );
        }
    }
}

