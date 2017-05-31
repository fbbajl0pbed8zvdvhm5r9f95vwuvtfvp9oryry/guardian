package net.minecraft.client.gui.recipebook;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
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
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.RecipeBookTabButton;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.ToggleButton;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.language.Language;
import net.minecraft.client.resource.language.LanguageManager;
import net.minecraft.client.search.SearchRegistry;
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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class RecipeBookGui extends GuiElement implements RecipeShownListener {
    protected static final Identifier RECIPE_BOOK_LOCATION = new Identifier("textures/gui/recipe_book.png");
    private int offset;
    private int width;
    private int height;
    private static final Logger f_02224382 = LogManager.getLogger();
    private final GhostRecipe ghostRecipe = new GhostRecipe();
    private final List<RecipeBookTabButton> tabButtons = Lists.newArrayList(
        new RecipeBookTabButton(0, CreativeModeTab.SEARCH),
        new RecipeBookTabButton(0, CreativeModeTab.TOOLS),
        new RecipeBookTabButton(0, CreativeModeTab.BUILDING_BLOCKS),
        new RecipeBookTabButton(0, CreativeModeTab.MISC),
        new RecipeBookTabButton(0, CreativeModeTab.REDSTONE)
    );
    private RecipeBookTabButton selectedTabButton;
    private ToggleButton filterButton;
    private InventoryMenu inventoryMenu;
    private CraftingInventory inventory;
    private Minecraft minecraft;
    private TextFieldWidget searchField;
    private String prevSearch = "";
    private RecipeBook recipeBook;
    private final RecipeBookPage page = new RecipeBookPage();
    private StackedContents contents = new StackedContents();
    private int inventoryChangedCount;

    public void init(int i, int j, Minecraft minecraft, boolean bl, InventoryMenu inventoryMenu, CraftingInventory craftingInventory) {
        this.minecraft = minecraft;
        this.width = i;
        this.height = j;
        this.inventoryMenu = inventoryMenu;
        this.inventory = craftingInventory;
        this.recipeBook = minecraft.player.getRecipeBook();
        this.inventoryChangedCount = minecraft.player.inventory.getChangedCount();
        this.selectedTabButton = this.tabButtons.get(0);
        this.selectedTabButton.setToggled(true);
        if (this.isGuiOpen()) {
            this.initGui(bl, craftingInventory);
        }

        Keyboard.enableRepeatEvents(true);
    }

    public void initGui(boolean bl, CraftingInventory craftingInventory) {
        this.offset = bl ? 0 : 86;
        int i = (this.width - 147) / 2 - this.offset;
        int j = (this.height - 166) / 2;
        this.contents.clear();
        this.minecraft.player.inventory.fill(this.contents, false);
        craftingInventory.fill(this.contents);
        this.searchField = new TextFieldWidget(0, this.minecraft.textRenderer, i + 25, j + 14, 80, this.minecraft.textRenderer.fontHeight + 5);
        this.searchField.setMaxLength(50);
        this.searchField.setHasBorder(false);
        this.searchField.setVisible(true);
        this.searchField.setEditableColor(16777215);
        this.page.init(this.minecraft, i, j);
        this.page.addListener(this);
        this.filterButton = new ToggleButton(0, i + 110, j + 12, 26, 16, this.recipeBook.isFilteringCraftable());
        this.filterButton.setTexture(152, 41, 28, 18, RECIPE_BOOK_LOCATION);
        this.updateCollections(false);
        this.updateTabs();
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

    public void toggleGuiOpen() {
        this.setGuiOpen(!this.isGuiOpen());
    }

    public boolean isGuiOpen() {
        return this.recipeBook.isGuiOpen();
    }

    private void setGuiOpen(boolean bl) {
        this.recipeBook.setGuiOpen(bl);
        if (!bl) {
            this.page.setInvisible();
        }

        this.sendUpdate();
    }

    public void clickSlot(@Nullable InventorySlot inventorySlot) {
        if (inventorySlot != null && inventorySlot.index <= 9) {
            this.ghostRecipe.clear();
            if (this.isGuiOpen()) {
                this.updateContents();
            }
        }
    }

    private void updateCollections(boolean bl) {
        List<RecipeCollection> list = ClientRecipeBook.COLLECTIONS_BY_TAB.get(this.selectedTabButton.getTab());
        list.forEach(
            recipeCollection -> recipeCollection.updateCraftableAndFittingRecipes(
                this.contents, this.inventory.getWidth(), this.inventory.getHeight(), this.recipeBook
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

        if (this.recipeBook.isFilteringCraftable()) {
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
            CreativeModeTab creativeModeTab = recipeBookTabButton.getTab();
            if (creativeModeTab == CreativeModeTab.SEARCH) {
                recipeBookTabButton.visible = true;
                recipeBookTabButton.setPosition(i, j + 27 * l++);
            } else if (recipeBookTabButton.updateVisibility()) {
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
        this.minecraft.player.inventory.fill(this.contents, false);
        this.inventory.fill(this.contents);
        this.updateCollections(false);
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
            Lighting.turnOff();

            for (RecipeBookTabButton recipeBookTabButton : this.tabButtons) {
                recipeBookTabButton.render(this.minecraft, i, j, f);
            }

            this.filterButton.render(this.minecraft, i, j, f);
            this.page.render(k, l, i, j, f);
            GlStateManager.popMatrix();
        }
    }

    public void renderTooltip(int i, int j, int k, int l) {
        if (this.isGuiOpen()) {
            this.page.renderTooltip(k, l);
            if (this.filterButton.isHovered()) {
                String string = I18n.translate(this.filterButton.isToggled() ? "gui.recipebook.toggleRecipes.craftable" : "gui.recipebook.toggleRecipes.all");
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

    public void renderGhostRecipe(int i, int j, boolean bl, float f) {
        this.ghostRecipe.render(this.minecraft, i, j, bl, f);
    }

    public boolean mouseClicked(int i, int j, int k) {
        if (this.isGuiOpen() && !this.minecraft.player.isSpectator()) {
            if (this.page.mouseClicked(i, j, k, (this.width - 147) / 2 - this.offset, (this.height - 166) / 2, 147, 166)) {
                Recipe recipe = this.page.getLastClickedRecipe();
                RecipeCollection recipeCollection = this.page.getLastClickedRecipeCollection();
                if (recipe != null && recipeCollection != null) {
                    this.m_11899004(recipe, recipeCollection);
                    if (!this.isOffset() && k == 0) {
                        this.setGuiOpen(false);
                    }
                }

                return true;
            } else {
                if (k != 0) {
                    return false;
                }

                if (this.searchField.mouseClicked(i, j, k)) {
                    return true;
                }

                if (this.filterButton.mouseClicked(this.minecraft, i, j)) {
                    boolean bl = !this.recipeBook.isFilteringCraftable();
                    this.recipeBook.setFilteringCraftable(bl);
                    this.filterButton.setToggled(bl);
                    this.filterButton.playClickSound(this.minecraft.getSoundManager());
                    this.sendUpdate();
                    this.updateCollections(false);
                    return true;
                }

                for (RecipeBookTabButton recipeBookTabButton : this.tabButtons) {
                    if (recipeBookTabButton.mouseClicked(this.minecraft, i, j)) {
                        if (this.selectedTabButton != recipeBookTabButton) {
                            recipeBookTabButton.playClickSound(this.minecraft.getSoundManager());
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

    public boolean hasClickedOutside(int i, int j, int k, int l, int m, int n) {
        if (!this.isGuiOpen()) {
            return true;
        }

        boolean bl = i < k || j < l || i >= k + m || j >= l + n;
        boolean bl2 = k - 147 < i && i < k && l < j && j < l + n;
        return bl && !bl2 && !this.selectedTabButton.mouseClicked(this.minecraft, i, j);
    }

    public boolean keyPressed(char c, int i) {
        if (!this.isGuiOpen() || this.minecraft.player.isSpectator()) {
            return false;
        }

        if (i == 1 && !this.isOffset()) {
            this.setGuiOpen(false);
            return true;
        }

        if (GameOptions.isPressed(this.minecraft.options.chatKey) && !this.searchField.isFocused()) {
            this.searchField.setFocused(true);
        } else if (this.searchField.keyPressed(c, i)) {
            String string = this.searchField.getText().toLowerCase(Locale.ROOT);
            this.enablePirateSpeech(string);
            if (!string.equals(this.prevSearch)) {
                this.updateCollections(false);
                this.prevSearch = string;
            }

            return true;
        }

        return false;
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
            this.minecraft.textRenderer.setUnicode(this.minecraft.getLanguageManager().isUnicode() || this.minecraft.options.forceUnicodeFont);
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
    public void recipesShown(List<Recipe> list) {
        for (Recipe recipe : list) {
            this.minecraft.player.onRecipeDisplayed(recipe);
        }
    }

    private void m_11899004(Recipe recipe, RecipeCollection recipeCollection) {
        boolean bl = recipeCollection.isCraftable(recipe);
        ResultInventory resultInventory = null;
        if (this.inventoryMenu instanceof CraftingTableMenu) {
            resultInventory = ((CraftingTableMenu)this.inventoryMenu).resultInventory;
        } else if (this.inventoryMenu instanceof PlayerMenu) {
            resultInventory = ((PlayerMenu)this.inventoryMenu).resultInventory;
        }

        if (resultInventory != null) {
            if (!bl && this.ghostRecipe.getRecipe() == recipe) {
                return;
            }

            if (!this.m_44562626() && !this.minecraft.player.isCreative()) {
                return;
            }

            if (bl) {
                this.m_04729218(recipe, this.inventoryMenu.slots, this.inventoryMenu.networkId, resultInventory);
            } else {
                List<PlaceRecipeC2SPacket.C_29068163> list = this.m_10317896(resultInventory);
                this.setGhostRecipe(recipe, this.inventoryMenu.slots);
                if (!list.isEmpty()) {
                    this.minecraft.interactionManager.placeRecipe(this.inventoryMenu.networkId, list, Lists.newArrayList(), this.minecraft.player);
                    if (this.recipeBook.isFilteringCraftable()) {
                        this.minecraft.player.inventory.markDirty();
                    }
                }
            }

            if (!this.isOffset()) {
                this.toggleGuiOpen();
            }
        }
    }

    private void m_04729218(Recipe recipe, List<InventorySlot> list, int i, ResultInventory resultInventory) {
        boolean bl = recipe.matches(this.inventory, this.minecraft.world);
        int j = this.contents.countCrafts(recipe, null);
        if (bl) {
            boolean bl2 = true;

            for (int k = 0; k < this.inventory.getSize(); k++) {
                ItemStack itemStack = this.inventory.getItem(k);
                if (!itemStack.isEmpty() && j > itemStack.getSize()) {
                    bl2 = false;
                }
            }

            if (bl2) {
                return;
            }
        }

        int l = this.m_54140522(j, bl);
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
                List<PlaceRecipeC2SPacket.C_29068163> list2 = this.m_10317896(resultInventory);
                List<PlaceRecipeC2SPacket.C_29068163> list3 = Lists.newArrayList();
                this.m_10667178(recipe, list, l, intList, list3);
                this.minecraft.interactionManager.placeRecipe(i, list2, list3, this.minecraft.player);
                this.minecraft.player.inventory.markDirty();
            }
        }
    }

    private List<PlaceRecipeC2SPacket.C_29068163> m_10317896(ResultInventory resultInventory) {
        this.ghostRecipe.clear();
        PlayerInventory playerInventory = this.minecraft.player.inventory;
        List<PlaceRecipeC2SPacket.C_29068163> list = Lists.newArrayList();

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
                        f_02224382.error("Can't find any space for item in inventory");
                    }

                    this.inventory.removeItem(i, 1);
                    int k = i + 1;
                    list.add(new PlaceRecipeC2SPacket.C_29068163(itemStack2.copy(), k, j));
                }
            }
        }

        this.inventory.clear();
        resultInventory.clear();
        return list;
    }

    private int m_54140522(int i, boolean bl) {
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

    private void m_10667178(Recipe recipe, List<InventorySlot> list, int i, IntList intList, List<PlaceRecipeC2SPacket.C_29068163> list2) {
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
                        PlaceRecipeC2SPacket.C_29068163 c_29068163 = this.m_51678188(l, inventorySlot, itemStack);
                        if (c_29068163 != null) {
                            list2.add(c_29068163);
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
    private PlaceRecipeC2SPacket.C_29068163 m_51678188(int i, InventorySlot inventorySlot, ItemStack itemStack) {
        PlayerInventory playerInventory = this.minecraft.player.inventory;
        int j = playerInventory.getMatchingSlot(itemStack);
        if (j == -1) {
            return null;
        }

        ItemStack itemStack2 = playerInventory.getItem(j).copy();
        if (itemStack2.isEmpty()) {
            f_02224382.error("Matched: " + itemStack.getTranslationKey() + " with empty item.");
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

        return new PlaceRecipeC2SPacket.C_29068163(itemStack2, i, j);
    }

    private boolean m_44562626() {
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
        this.ghostRecipe.addIngredient(Ingredient.of(new ItemStack[]{itemStack}), list.get(0).x, list.get(0).y);
        int i = this.inventory.getWidth();
        int j = this.inventory.getHeight();
        int k = recipe instanceof ShapedRecipe ? ((ShapedRecipe)recipe).getWidth() : i;
        int l = 1;
        Iterator<Ingredient> iterator = recipe.getIngredients().iterator();

        for (int m = 0; m < j; m++) {
            for (int n = 0; n < k; n++) {
                if (!iterator.hasNext()) {
                    return;
                }

                Ingredient ingredient = iterator.next();
                if (ingredient != Ingredient.EMPTY) {
                    InventorySlot inventorySlot = list.get(l);
                    this.ghostRecipe.addIngredient(ingredient, inventorySlot.x, inventorySlot.y);
                }

                l++;
            }

            if (k < i) {
                l += i - k;
            }
        }
    }

    private void sendUpdate() {
        if (this.minecraft.getNetworkHandler() != null) {
            this.minecraft.getNetworkHandler().sendPacket(new RecipeBookUpdateC2SPacket(this.isGuiOpen(), this.recipeBook.isFilteringCraftable()));
        }
    }
}

