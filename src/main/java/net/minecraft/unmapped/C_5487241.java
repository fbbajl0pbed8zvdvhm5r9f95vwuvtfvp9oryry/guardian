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
import net.minecraft.client.gui.recipebook.GhostRecipe;
import net.minecraft.client.gui.recipebook.RecipeShownListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.RecipeBookTabButton;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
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
import net.minecraft.inventory.slot.CraftingResultSlot;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlaceRecipeC2SPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class C_5487241 extends GuiElement implements RecipeShownListener, C_2731603 {
    private static final Identifier f_5052066 = new Identifier("textures/gui/recipe_book.png");
    private int f_0977282;
    private int f_4142914;
    private int f_0951501;
    private final GhostRecipe f_7851776 = new GhostRecipe();
    private final List<RecipeBookTabButton> f_1391571 = Lists.newArrayList();
    private RecipeBookTabButton f_7930157;
    private CreativeModeTab f_8854305;
    private InventoryMenu f_6595925;
    private Minecraft f_5494294;
    private TextRenderer f_9657157;
    private Map<CreativeModeTab, Map<String, Integer>> f_1357245 = Maps.newHashMap();
    private final Map<CreativeModeTab, List<RecipeCollection>> f_1440328 = Maps.newHashMap();
    private List<RecipeCollection> f_6817304 = Lists.newArrayList();
    private final C_1818302 f_6736115 = new C_1818302();
    private RecipeBook f_9278311;

    public void m_0199167(
        int i, int j, Minecraft minecraft, TextRenderer textRenderer, boolean bl, InventoryMenu inventoryMenu, CraftingInventory craftingInventory
    ) {
        this.f_5494294 = minecraft;
        this.f_9657157 = textRenderer;
        this.f_4142914 = i;
        this.f_0951501 = j;
        this.f_6595925 = inventoryMenu;
        this.f_9278311 = minecraft.player.getRecipeBook();
        if (this.m_4030012()) {
            this.m_3046539(bl, craftingInventory);
        }

        Keyboard.enableRepeatEvents(true);
    }

    public void m_3046539(boolean bl, CraftingInventory craftingInventory) {
        this.f_1391571.clear();
        this.f_0977282 = bl ? 0 : 86;
        int i = (this.f_4142914 - 147) / 2 - this.f_0977282;
        int j = (this.f_0951501 - 166) / 2;
        this.m_8018745();
        this.f_6736115.m_4821786(this, this.f_5494294, this.f_9657157, craftingInventory, i, j);
        this.f_6736115.m_2296125(this);
        this.f_6736115.m_5067540(this);
        this.f_7930157 = new RecipeBookTabButton(4, CreativeModeTab.SEARCH, f_5052066);
        this.f_7930157.setPosition(i - 30, j + 4);
        this.f_7930157.setToggled(true);
        this.f_1391571.add(this.f_7930157);
        this.f_1391571.add(new RecipeBookTabButton(4, CreativeModeTab.TOOLS, f_5052066));
        this.f_1391571.add(new RecipeBookTabButton(4, CreativeModeTab.BUILDING_BLOCKS, f_5052066));
        this.f_1391571.add(new RecipeBookTabButton(4, CreativeModeTab.MISC, f_5052066));
        this.f_1391571.add(new RecipeBookTabButton(4, CreativeModeTab.REDSTONE, f_5052066));
        this.f_8854305 = CreativeModeTab.SEARCH;
        this.m_9114493();
        this.m_9395215();
        this.f_6736115.m_0799468(this.f_8854305, this.f_6817304, this.f_1357245);
    }

    public void m_4814671() {
        Keyboard.enableRepeatEvents(false);
    }

    public int m_6793113(boolean bl, int i, int j) {
        int k;
        if (this.m_4030012() && !bl) {
            k = 177 + (i - j - 200) / 2;
        } else {
            k = (i - j) / 2;
        }

        return k;
    }

    public boolean m_6125573(int i, int j, int k, int l, int m, int n) {
        if (!this.m_4030012()) {
            return false;
        }

        boolean bl = k < i || l < j || k >= i + m || l >= j + n;
        boolean bl2 = i - 147 - this.f_7930157.getWidth() < k && k < i && j < l && l < j + n;
        return bl && bl2 && !this.f_5494294.player.inventory.getCursorItem().isEmpty();
    }

    private void m_8018745() {
        this.f_1440328.clear();
        this.f_1357245.clear();

        for (Recipe recipe : this.f_9278311.getRecipes()) {
            if (!recipe.isSpecial() && this.m_3016974(recipe)) {
                CreativeModeTab creativeModeTab = this.m_3766861(recipe.getResult().getItem().getCreativeModeTab());
                this.m_9328363(creativeModeTab, recipe, this.f_9278311.willHighlight(recipe));
                this.m_4660393(creativeModeTab, recipe);
            }
        }

        Map<String, Integer> map = Maps.newHashMap();

        for (Entry<CreativeModeTab, Map<String, Integer>> entry : this.f_1357245.entrySet()) {
            map.putAll(entry.getValue());
        }

        this.f_1357245.put(CreativeModeTab.SEARCH, map);
    }

    private void m_4660393(CreativeModeTab creativeModeTab, Recipe recipe) {
        Map<String, Integer> map;
        if (this.f_1357245.containsKey(creativeModeTab)) {
            map = this.f_1357245.get(creativeModeTab);
        } else {
            map = Maps.newHashMap();
            this.f_1357245.put(creativeModeTab, map);
        }

        String string = "";

        for (String string2 : recipe.getResult().getTooltip(this.f_5494294.player, this.f_5494294.options.advancedItemTooltips)) {
            string = string + Formatting.strip(string2).toLowerCase(Locale.ROOT);
        }

        map.put(string, CraftingManager.getId(recipe));
    }

    protected boolean m_3016974(Recipe recipe) {
        return true;
    }

    private RecipeCollection m_9328363(CreativeModeTab creativeModeTab, Recipe recipe, boolean bl) {
        List<RecipeCollection> list;
        if (this.f_1440328.containsKey(creativeModeTab)) {
            list = this.f_1440328.get(creativeModeTab);
        } else {
            list = Lists.newArrayList();
            this.f_1440328.put(creativeModeTab, list);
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
        return recipeCollection;
    }

    private CreativeModeTab m_3766861(@Nullable CreativeModeTab creativeModeTab) {
        if (creativeModeTab == CreativeModeTab.BUILDING_BLOCKS || creativeModeTab == CreativeModeTab.TOOLS || creativeModeTab == CreativeModeTab.REDSTONE) {
            return creativeModeTab;
        } else {
            return creativeModeTab == CreativeModeTab.COMBAT ? CreativeModeTab.TOOLS : CreativeModeTab.MISC;
        }
    }

    public void m_7710118() {
        this.m_1742021(!this.m_4030012());
    }

    public boolean m_4030012() {
        return this.f_9278311.isGuiOpen();
    }

    private void m_1742021(boolean bl) {
        this.f_9278311.setGuiOpen(bl);
        this.f_6736115.m_2071927(this.f_5494294);
    }

    public void m_9498907(@Nullable InventorySlot inventorySlot) {
        if (inventorySlot != null && inventorySlot.index <= 9) {
            this.f_7851776.clear();
            if (inventorySlot instanceof CraftingResultSlot && this.m_4030012()) {
                this.f_6736115.m_0799468(this.f_8854305, this.f_6817304, this.f_1357245);
            }
        }
    }

    private void m_9395215() {
        if (this.f_1440328.containsKey(this.f_8854305) || this.f_8854305 == CreativeModeTab.SEARCH) {
            this.f_6817304.clear();
            if (this.f_8854305 == CreativeModeTab.SEARCH) {
                for (Entry<CreativeModeTab, List<RecipeCollection>> entry : this.f_1440328.entrySet()) {
                    this.f_6817304.addAll(entry.getValue());
                }

                Collections.sort(this.f_6817304);
            } else {
                this.f_6817304.addAll(this.f_1440328.get(this.f_8854305));
            }
        }
    }

    private void m_9114493() {
        int i = 1;
        int j = (this.f_4142914 - 147) / 2 - this.f_0977282 - 30;
        int k = (this.f_0951501 - 166) / 2 + 4;
        int l = 26;

        for (RecipeBookTabButton recipeBookTabButton : this.f_1391571) {
            List<RecipeCollection> list = this.f_1440328.get(recipeBookTabButton.getTab());
            boolean bl = recipeBookTabButton.getTab() == CreativeModeTab.SEARCH;
            if (list != null && !list.isEmpty() && !bl) {
                recipeBookTabButton.visible = true;
                recipeBookTabButton.setPosition(j, k + 26 * i++);
                boolean bl2 = false;

                for (RecipeCollection recipeCollection : list) {
                    if (!recipeCollection.m_5219683().isEmpty()) {
                        bl2 = true;
                        break;
                    }
                }

                if (bl2) {
                    recipeBookTabButton.startAnimation();
                }
            } else {
                recipeBookTabButton.visible = bl;
            }
        }
    }

    public void m_6953635(int i, int j, float f) {
        if (this.m_4030012()) {
            Lighting.turnOnGui();
            GlStateManager.disableLighting();
            GlStateManager.pushMatrix();
            GlStateManager.translatef(0.0F, 0.0F, 100.0F);
            this.f_5494294.getTextureManager().bind(f_5052066);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            int k = (this.f_4142914 - 147) / 2 - this.f_0977282;
            int l = (this.f_0951501 - 166) / 2;
            this.drawTexture(k, l, 1, 1, 147, 166);
            this.f_6736115.m_7314872(k, l, 147, 166, i, j, f);
            Lighting.turnOff();

            for (RecipeBookTabButton recipeBookTabButton : this.f_1391571) {
                recipeBookTabButton.render(this.f_5494294, i, j, f);
            }

            GlStateManager.popMatrix();
        }
    }

    public void m_0378810(int i, int j, int k, int l) {
        if (this.m_4030012()) {
            this.f_6736115.m_6091207(k, l);
            this.m_7732593(i, j, k, l);
        }
    }

    private void m_7732593(int i, int j, int k, int l) {
        ItemStack itemStack = null;

        for (int m = 0; m < this.f_7851776.size(); m++) {
            GhostRecipe.GhostIngredient ghostIngredient = this.f_7851776.getIngredient(m);
            int n = ghostIngredient.getX() + i;
            int o = ghostIngredient.getY() + j;
            if (k >= n && l >= o && k < n + 16 && l < o + 16) {
                itemStack = ghostIngredient.getItem();
            }
        }

        if (itemStack != null && this.f_5494294.screen != null) {
            this.f_5494294.screen.renderTooltip(this.f_5494294.screen.getTooltip(itemStack), k, l);
        }
    }

    public void m_7658098(int i, int j, boolean bl, boolean bl2) {
        if (!this.m_4030012() || !bl2) {
            Lighting.turnOnGui();
            GlStateManager.disableLighting();

            for (int k = 0; k < this.f_7851776.size(); k++) {
                GhostRecipe.GhostIngredient ghostIngredient = this.f_7851776.getIngredient(k);
                int l = ghostIngredient.getX() + i;
                int m = ghostIngredient.getY() + j;
                if (k == 0 && bl) {
                    GuiElement.fill(l - 4, m - 4, l + 20, m + 20, 822018048);
                } else {
                    GuiElement.fill(l, m, l + 16, m + 16, 822018048);
                }

                GlStateManager.disableLighting();
                this.f_5494294.getItemRenderer().renderGuiItem(this.f_5494294.player, ghostIngredient.getItem(), l, m);
                GlStateManager.depthFunc(516);
                GuiElement.fill(l, m, l + 16, m + 16, 822083583);
                GlStateManager.depthFunc(515);
                if (k == 0 && ghostIngredient.getItem().getSize() > 1) {
                    this.f_5494294
                        .getItemRenderer()
                        .renderGuiItemDecorations(this.f_9657157, ghostIngredient.getItem(), l, m, ghostIngredient.getItem().getSize() + "");
                }

                GlStateManager.enableLighting();
            }

            Lighting.turnOff();
        }
    }

    public void m_7941967(int i, int j, int k) {
        if (this.m_4030012() && !this.f_5494294.player.isSpectator()) {
            this.f_6736115.m_1750104(i, j, k, this.f_6817304);
            if (k == 0) {
                for (RecipeBookTabButton recipeBookTabButton : this.f_1391571) {
                    if (recipeBookTabButton.mouseClicked(this.f_5494294, i, j)) {
                        recipeBookTabButton.playClickSound(this.f_5494294.getSoundManager());
                        this.m_5415169(recipeBookTabButton);
                        break;
                    }
                }
            }
        }
    }

    public void m_9781243() {
        if (this.m_4030012() && this.f_6736115.m_6113543(this.m_7580910())) {
            this.m_7710118();
        }
    }

    public boolean m_5627019(char c, int i) {
        if (!this.m_4030012()) {
            return false;
        } else if (i == 1 && !this.m_7580910()) {
            this.m_1742021(false);
            return true;
        } else {
            return this.f_6736115.m_1150703(c, i, this.f_8854305, this.f_6817304, this.f_1357245);
        }
    }

    private boolean m_7580910() {
        return this.f_0977282 == 86;
    }

    private void m_5415169(RecipeBookTabButton recipeBookTabButton) {
        if (recipeBookTabButton.active) {
            if (this.f_7930157.getTab() != recipeBookTabButton.getTab()) {
                this.f_7930157.setToggled(false);
                this.f_7930157 = recipeBookTabButton;
                this.f_7930157.setToggled(true);
                this.f_8854305 = this.f_7930157.getTab();
                this.f_6736115.m_4037640();
                this.m_9395215();
                this.f_6736115.m_0799468(this.f_8854305, this.f_6817304, this.f_1357245);
            }
        }
    }

    public void m_6128307() {
        if (this.m_4030012()) {
            this.m_8018745();
            this.m_9395215();
            this.f_6736115.m_0799468(this.f_8854305, this.f_6817304, this.f_1357245);
            this.m_9114493();
        }
    }

    @Override
    public void recipesShown(List<Recipe> list) {
        if (this.m_4030012()) {
            for (Recipe recipe : list) {
                this.f_5494294.player.onRecipeDisplayed(recipe);
            }

            for (Entry<CreativeModeTab, List<RecipeCollection>> entry : this.f_1440328.entrySet()) {
                for (RecipeCollection recipeCollection : entry.getValue()) {
                    if (recipeCollection.m_5219683().equals(list)) {
                        recipeCollection.m_5219683().clear();
                    }
                }
            }
        }
    }

    @Override
    public void m_8341293(Recipe recipe, int i) {
        this.m_0545592(recipe);
        if (!this.m_7580910() && i == 1) {
            this.m_7710118();
        }
    }

    private void m_0545592(Recipe recipe) {
        if (this.f_6595925 instanceof CraftingTableMenu) {
            CraftingTableMenu craftingTableMenu = (CraftingTableMenu)this.f_6595925;
            this.m_1931300(recipe, craftingTableMenu.slots, craftingTableMenu.networkId, craftingTableMenu.inventory, craftingTableMenu.resultInventory);
        } else if (this.f_6595925 instanceof PlayerMenu) {
            PlayerMenu playerMenu = (PlayerMenu)this.f_6595925;
            this.m_1931300(recipe, playerMenu.slots, playerMenu.networkId, playerMenu.craftingInventory, playerMenu.resultInventory);
        }
    }

    private void m_1931300(Recipe recipe, List<InventorySlot> list, int i, CraftingInventory craftingInventory, ResultInventory resultInventory) {
        if (this.f_7851776.getRecipe() == null || this.f_7851776.getRecipe() != recipe) {
            List<PlaceRecipeC2SPacket.C_2959218> list2;
            if (!Screen.isShiftDown() && recipe.matches(craftingInventory, this.f_5494294.world)) {
                list2 = Lists.newArrayList();
            } else {
                this.f_7851776.clear();
                list2 = this.m_1796305(craftingInventory);
                craftingInventory.clear();
                resultInventory.clear();
            }

            List<Ingredient> list4 = recipe.getIngredients();
            if (recipe instanceof ShapedRecipe && craftingInventory.getSize() == 4) {
                list4 = this.m_2834245(list4, craftingInventory);
            }

            List<PlaceRecipeC2SPacket.C_2959218> list5 = Lists.newArrayList();
            if (CraftingManager.m_5595858(this.f_5494294.player.inventory, craftingInventory, recipe)) {
                list5 = this.m_5850092(list5, list, craftingInventory.getWidth(), list4, recipe);
            } else {
                this.m_7171298(recipe, list4, list, craftingInventory);
            }

            this.f_5494294.interactionManager.placeRecipe(i, list2, list5, this.f_5494294.player);
            this.f_5494294.player.inventory.markDirty();
        }
    }

    private List<Ingredient> m_2834245(List<Ingredient> list, CraftingInventory craftingInventory) {
        List<Ingredient> list2 = Lists.newArrayList();
        int i = 0;

        for (Ingredient ingredient : list) {
            if (i + 1 <= craftingInventory.getWidth() || ingredient.getItems().length != 0) {
                list2.add(ingredient);
                if (++i > 2) {
                    i = 0;
                }
            }
        }

        return list2;
    }

    private List<PlaceRecipeC2SPacket.C_2959218> m_5850092(
        List<PlaceRecipeC2SPacket.C_2959218> list, List<InventorySlot> list2, int i, List<Ingredient> list3, Recipe recipe
    ) {
        while (CraftingManager.m_4991921(this.f_5494294.player.inventory, recipe)) {
            boolean bl = false;
            int j = 1;
            int k = 3;
            int l = 3;
            if (recipe instanceof ShapedRecipe) {
                ShapedRecipe shapedRecipe = (ShapedRecipe)recipe;
                k = shapedRecipe.getWidth();
                l = shapedRecipe.getHeight();
            }

            Iterator<Ingredient> iterator = list3.iterator();

            for (int m = 0; m < l; m++) {
                for (int n = 0; n < k; n++) {
                    InventorySlot inventorySlot = list2.get(j);
                    if (iterator.hasNext()) {
                        Ingredient ingredient = iterator.next();
                        j++;
                        if (inventorySlot.getItem().getSize() != inventorySlot.getItem().getMaxSize()) {
                            if (ingredient.getItems().length == 0) {
                                inventorySlot.setItem(ItemStack.EMPTY);
                            } else {
                                PlaceRecipeC2SPacket.C_2959218 c_2959218 = this.m_0273583(inventorySlot, ingredient);
                                if (c_2959218 == null) {
                                    bl = true;
                                    break;
                                }

                                list.add(c_2959218);
                            }

                            if (inventorySlot.getItem().getSize() == inventorySlot.getItem().getMaxSize()) {
                                bl = true;
                            }
                        }
                    }
                }

                if (k < i) {
                    j += i - k;
                }
            }

            if (!Screen.isShiftDown() || bl) {
                break;
            }
        }

        return list;
    }

    @Nullable
    private PlaceRecipeC2SPacket.C_2959218 m_0273583(InventorySlot inventorySlot, Ingredient ingredient) {
        PlayerInventory playerInventory = this.f_5494294.player.inventory;
        int i = playerInventory.m_7163192(ingredient, inventorySlot.getItem().isEmpty() ? 32767 : inventorySlot.getItem().getMetadata());
        ItemStack itemStack = i == -1 ? ItemStack.EMPTY : playerInventory.getItem(i).copy();
        if (!itemStack.isEmpty() && (inventorySlot.getItem().isEmpty() || inventorySlot.getItem().getMetadata() == itemStack.getMetadata())) {
            if (itemStack.getSize() > 1) {
                playerInventory.removeItem(i, 1);
            } else {
                playerInventory.removeItemQuietly(i);
            }

            itemStack.setSize(1);
            if (inventorySlot.getItem().isEmpty()) {
                inventorySlot.setItem(itemStack);
            } else {
                inventorySlot.getItem().increase(1);
            }

            return new PlaceRecipeC2SPacket.C_2959218(itemStack.copy(), inventorySlot.index, i);
        } else {
            return null;
        }
    }

    private List<PlaceRecipeC2SPacket.C_2959218> m_1796305(CraftingInventory craftingInventory) {
        PlayerInventory playerInventory = this.f_5494294.player.inventory;
        List<PlaceRecipeC2SPacket.C_2959218> list = Lists.newArrayList();

        for (int i = 0; i < craftingInventory.getSize(); i++) {
            ItemStack itemStack = craftingInventory.getItem(i);
            if (!itemStack.isEmpty()) {
                while (itemStack.getSize() > 0) {
                    int j = playerInventory.getSlotWithSpace(itemStack);
                    ItemStack itemStack2 = itemStack.copy();
                    itemStack2.setSize(1);
                    if (j == -1) {
                        j = playerInventory.getEmptySlot();
                    }

                    if (playerInventory.addItem(j, itemStack2)) {
                        itemStack2.increase(1);
                    } else {
                        this.f_5494294.player.dropItem(itemStack2, true);
                    }

                    craftingInventory.removeItem(i, 1);
                    int k = i + 1;
                    list.add(new PlaceRecipeC2SPacket.C_2959218(itemStack2.copy(), k, j));
                }
            }
        }

        return list;
    }

    private void m_7171298(Recipe recipe, List<Ingredient> list, List<InventorySlot> list2, CraftingInventory craftingInventory) {
        ItemStack itemStack = recipe.getResult();
        this.f_7851776.setRecipe(recipe);
        int i = 1;
        this.f_7851776.addIngredient(new GhostRecipe.GhostIngredient(itemStack, list2.get(0).x, list2.get(0).y, false));
        int j = 3;
        int k = 3;
        if (recipe instanceof ShapedRecipe) {
            ShapedRecipe shapedRecipe = (ShapedRecipe)recipe;
            j = shapedRecipe.getWidth();
            k = shapedRecipe.getHeight();
        }

        Iterator<Ingredient> iterator = list.iterator();

        for (int l = 0; l < k; l++) {
            for (int m = 0; m < j; m++) {
                InventorySlot inventorySlot = list2.get(i);
                i++;
                if (iterator.hasNext()) {
                    ItemStack[] itemStacks = iterator.next().getItems();
                    if (itemStacks.length != 0) {
                        ItemStack itemStack2 = itemStacks[0].copy();
                        boolean bl = itemStack2.getMetadata() == 32767;
                        if (itemStack2.getMetadata() == 32767) {
                            itemStack2.setDamage(0);
                        }

                        this.f_7851776.addIngredient(new GhostRecipe.GhostIngredient(itemStack2, inventorySlot.x, inventorySlot.y, bl));
                    }
                }
            }

            if (j < craftingInventory.getWidth()) {
                i += craftingInventory.getWidth() - j;
            }
        }
    }
}

