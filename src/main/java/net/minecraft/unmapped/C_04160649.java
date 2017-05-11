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
public class C_04160649 extends GuiElement implements RecipeShownListener, C_81894418 {
    private static final Identifier f_75070487 = new Identifier("textures/gui/recipe_book.png");
    private int f_73950306;
    private int f_82230509;
    private int f_66569484;
    private final GhostRecipe f_67138543 = new GhostRecipe();
    private final List<RecipeBookTabButton> f_50489571 = Lists.newArrayList();
    private RecipeBookTabButton f_30596589;
    private CreativeModeTab f_86399980;
    private InventoryMenu f_86270493;
    private Minecraft f_34618802;
    private TextRenderer f_09038489;
    private Map<CreativeModeTab, Map<String, Integer>> f_57866870 = Maps.newHashMap();
    private final Map<CreativeModeTab, List<RecipeCollection>> f_53364476 = Maps.newHashMap();
    private List<RecipeCollection> f_48506964 = Lists.newArrayList();
    private final C_20912137 f_22088107 = new C_20912137();
    private RecipeBook f_47205512;

    public void m_10536087(
        int i, int j, Minecraft minecraft, TextRenderer textRenderer, boolean bl, InventoryMenu inventoryMenu, CraftingInventory craftingInventory
    ) {
        this.f_34618802 = minecraft;
        this.f_09038489 = textRenderer;
        this.f_82230509 = i;
        this.f_66569484 = j;
        this.f_86270493 = inventoryMenu;
        this.f_47205512 = minecraft.player.getRecipeBook();
        if (this.m_24986368()) {
            this.m_97364105(bl, craftingInventory);
        }

        Keyboard.enableRepeatEvents(true);
    }

    public void m_97364105(boolean bl, CraftingInventory craftingInventory) {
        this.f_50489571.clear();
        this.f_73950306 = bl ? 0 : 86;
        int i = (this.f_82230509 - 147) / 2 - this.f_73950306;
        int j = (this.f_66569484 - 166) / 2;
        this.m_80282588();
        this.f_22088107.m_79681952(this, this.f_34618802, this.f_09038489, craftingInventory, i, j);
        this.f_22088107.m_28415611(this);
        this.f_22088107.m_09194759(this);
        this.f_30596589 = new RecipeBookTabButton(4, CreativeModeTab.SEARCH, f_75070487);
        this.f_30596589.setPosition(i - 30, j + 4);
        this.f_30596589.setToggled(true);
        this.f_50489571.add(this.f_30596589);
        this.f_50489571.add(new RecipeBookTabButton(4, CreativeModeTab.TOOLS, f_75070487));
        this.f_50489571.add(new RecipeBookTabButton(4, CreativeModeTab.BUILDING_BLOCKS, f_75070487));
        this.f_50489571.add(new RecipeBookTabButton(4, CreativeModeTab.MISC, f_75070487));
        this.f_50489571.add(new RecipeBookTabButton(4, CreativeModeTab.REDSTONE, f_75070487));
        this.f_86399980 = CreativeModeTab.SEARCH;
        this.m_85827925();
        this.m_91703882();
        this.f_22088107.m_85790527(this.f_86399980, this.f_48506964, this.f_57866870);
    }

    public void m_40515539() {
        Keyboard.enableRepeatEvents(false);
    }

    public int m_30926224(boolean bl, int i, int j) {
        int k;
        if (this.m_24986368() && !bl) {
            k = 177 + (i - j - 200) / 2;
        } else {
            k = (i - j) / 2;
        }

        return k;
    }

    public boolean m_87841435(int i, int j, int k, int l, int m, int n) {
        if (!this.m_24986368()) {
            return false;
        }

        boolean bl = k < i || l < j || k >= i + m || l >= j + n;
        boolean bl2 = i - 147 - this.f_30596589.getWidth() < k && k < i && j < l && l < j + n;
        return bl && bl2 && !this.f_34618802.player.inventory.getCursorItem().isEmpty();
    }

    private void m_80282588() {
        this.f_53364476.clear();
        this.f_57866870.clear();

        for (Recipe recipe : this.f_47205512.getRecipes()) {
            if (!recipe.isSpecial() && this.m_59290545(recipe)) {
                CreativeModeTab creativeModeTab = this.m_88307575(recipe.getResult().getItem().getCreativeModeTab());
                this.m_96586576(creativeModeTab, recipe, this.f_47205512.willHighlight(recipe));
                this.m_19069184(creativeModeTab, recipe);
            }
        }

        Map<String, Integer> map = Maps.newHashMap();

        for (Entry<CreativeModeTab, Map<String, Integer>> entry : this.f_57866870.entrySet()) {
            map.putAll(entry.getValue());
        }

        this.f_57866870.put(CreativeModeTab.SEARCH, map);
    }

    private void m_19069184(CreativeModeTab creativeModeTab, Recipe recipe) {
        Map<String, Integer> map;
        if (this.f_57866870.containsKey(creativeModeTab)) {
            map = this.f_57866870.get(creativeModeTab);
        } else {
            map = Maps.newHashMap();
            this.f_57866870.put(creativeModeTab, map);
        }

        String string = "";

        for (String string2 : recipe.getResult().getTooltip(this.f_34618802.player, this.f_34618802.options.advancedItemTooltips)) {
            string = string + Formatting.strip(string2).toLowerCase(Locale.ROOT);
        }

        map.put(string, CraftingManager.getId(recipe));
    }

    protected boolean m_59290545(Recipe recipe) {
        return true;
    }

    private RecipeCollection m_96586576(CreativeModeTab creativeModeTab, Recipe recipe, boolean bl) {
        List<RecipeCollection> list;
        if (this.f_53364476.containsKey(creativeModeTab)) {
            list = this.f_53364476.get(creativeModeTab);
        } else {
            list = Lists.newArrayList();
            this.f_53364476.put(creativeModeTab, list);
        }

        RecipeCollection recipeCollection = null;

        for (RecipeCollection recipeCollection2 : list) {
            Recipe recipe2 = recipeCollection2.m_16959597();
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

        recipeCollection.m_44543870(recipe, bl);
        return recipeCollection;
    }

    private CreativeModeTab m_88307575(@Nullable CreativeModeTab creativeModeTab) {
        if (creativeModeTab == CreativeModeTab.BUILDING_BLOCKS || creativeModeTab == CreativeModeTab.TOOLS || creativeModeTab == CreativeModeTab.REDSTONE) {
            return creativeModeTab;
        } else {
            return creativeModeTab == CreativeModeTab.COMBAT ? CreativeModeTab.TOOLS : CreativeModeTab.MISC;
        }
    }

    public void m_56363354() {
        this.m_01371501(!this.m_24986368());
    }

    public boolean m_24986368() {
        return this.f_47205512.isGuiOpen();
    }

    private void m_01371501(boolean bl) {
        this.f_47205512.setGuiOpen(bl);
        this.f_22088107.m_09075219(this.f_34618802);
    }

    public void m_26195852(@Nullable InventorySlot inventorySlot) {
        if (inventorySlot != null && inventorySlot.index <= 9) {
            this.f_67138543.clear();
            if (inventorySlot instanceof CraftingResultSlot && this.m_24986368()) {
                this.f_22088107.m_85790527(this.f_86399980, this.f_48506964, this.f_57866870);
            }
        }
    }

    private void m_91703882() {
        if (this.f_53364476.containsKey(this.f_86399980) || this.f_86399980 == CreativeModeTab.SEARCH) {
            this.f_48506964.clear();
            if (this.f_86399980 == CreativeModeTab.SEARCH) {
                for (Entry<CreativeModeTab, List<RecipeCollection>> entry : this.f_53364476.entrySet()) {
                    this.f_48506964.addAll(entry.getValue());
                }

                Collections.sort(this.f_48506964);
            } else {
                this.f_48506964.addAll(this.f_53364476.get(this.f_86399980));
            }
        }
    }

    private void m_85827925() {
        int i = 1;
        int j = (this.f_82230509 - 147) / 2 - this.f_73950306 - 30;
        int k = (this.f_66569484 - 166) / 2 + 4;
        int l = 26;

        for (RecipeBookTabButton recipeBookTabButton : this.f_50489571) {
            List<RecipeCollection> list = this.f_53364476.get(recipeBookTabButton.getTab());
            boolean bl = recipeBookTabButton.getTab() == CreativeModeTab.SEARCH;
            if (list != null && !list.isEmpty() && !bl) {
                recipeBookTabButton.visible = true;
                recipeBookTabButton.setPosition(j, k + 26 * i++);
                boolean bl2 = false;

                for (RecipeCollection recipeCollection : list) {
                    if (!recipeCollection.m_28401639().isEmpty()) {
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

    public void m_12509802(int i, int j, float f) {
        if (this.m_24986368()) {
            Lighting.turnOnGui();
            GlStateManager.disableLighting();
            GlStateManager.pushMatrix();
            GlStateManager.translatef(0.0F, 0.0F, 100.0F);
            this.f_34618802.getTextureManager().bind(f_75070487);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            int k = (this.f_82230509 - 147) / 2 - this.f_73950306;
            int l = (this.f_66569484 - 166) / 2;
            this.drawTexture(k, l, 1, 1, 147, 166);
            this.f_22088107.m_61104471(k, l, 147, 166, i, j, f);
            Lighting.turnOff();

            for (RecipeBookTabButton recipeBookTabButton : this.f_50489571) {
                recipeBookTabButton.render(this.f_34618802, i, j, f);
            }

            GlStateManager.popMatrix();
        }
    }

    public void m_23499951(int i, int j, int k, int l) {
        if (this.m_24986368()) {
            this.f_22088107.m_86300901(k, l);
            this.m_41193348(i, j, k, l);
        }
    }

    private void m_41193348(int i, int j, int k, int l) {
        ItemStack itemStack = null;

        for (int m = 0; m < this.f_67138543.size(); m++) {
            GhostRecipe.GhostIngredient ghostIngredient = this.f_67138543.getIngredient(m);
            int n = ghostIngredient.getX() + i;
            int o = ghostIngredient.getY() + j;
            if (k >= n && l >= o && k < n + 16 && l < o + 16) {
                itemStack = ghostIngredient.getItem();
            }
        }

        if (itemStack != null && this.f_34618802.screen != null) {
            this.f_34618802.screen.renderTooltip(this.f_34618802.screen.getTooltip(itemStack), k, l);
        }
    }

    public void m_32864347(int i, int j, boolean bl, boolean bl2) {
        if (!this.m_24986368() || !bl2) {
            Lighting.turnOnGui();
            GlStateManager.disableLighting();

            for (int k = 0; k < this.f_67138543.size(); k++) {
                GhostRecipe.GhostIngredient ghostIngredient = this.f_67138543.getIngredient(k);
                int l = ghostIngredient.getX() + i;
                int m = ghostIngredient.getY() + j;
                if (k == 0 && bl) {
                    GuiElement.fill(l - 4, m - 4, l + 20, m + 20, 822018048);
                } else {
                    GuiElement.fill(l, m, l + 16, m + 16, 822018048);
                }

                GlStateManager.disableLighting();
                this.f_34618802.getItemRenderer().renderGuiItem(this.f_34618802.player, ghostIngredient.getItem(), l, m);
                GlStateManager.depthFunc(516);
                GuiElement.fill(l, m, l + 16, m + 16, 822083583);
                GlStateManager.depthFunc(515);
                if (k == 0 && ghostIngredient.getItem().getSize() > 1) {
                    this.f_34618802
                        .getItemRenderer()
                        .renderGuiItemDecorations(this.f_09038489, ghostIngredient.getItem(), l, m, ghostIngredient.getItem().getSize() + "");
                }

                GlStateManager.enableLighting();
            }

            Lighting.turnOff();
        }
    }

    public void m_29145476(int i, int j, int k) {
        if (this.m_24986368() && !this.f_34618802.player.isSpectator()) {
            this.f_22088107.m_46615771(i, j, k, this.f_48506964);
            if (k == 0) {
                for (RecipeBookTabButton recipeBookTabButton : this.f_50489571) {
                    if (recipeBookTabButton.mouseClicked(this.f_34618802, i, j)) {
                        recipeBookTabButton.playClickSound(this.f_34618802.getSoundManager());
                        this.m_12772215(recipeBookTabButton);
                        break;
                    }
                }
            }
        }
    }

    public void m_60223417() {
        if (this.m_24986368() && this.f_22088107.m_89143804(this.m_20364730())) {
            this.m_56363354();
        }
    }

    public boolean m_58414993(char c, int i) {
        if (!this.m_24986368()) {
            return false;
        } else if (i == 1 && !this.m_20364730()) {
            this.m_01371501(false);
            return true;
        } else {
            return this.f_22088107.m_55331499(c, i, this.f_86399980, this.f_48506964, this.f_57866870);
        }
    }

    private boolean m_20364730() {
        return this.f_73950306 == 86;
    }

    private void m_12772215(RecipeBookTabButton recipeBookTabButton) {
        if (recipeBookTabButton.active) {
            if (this.f_30596589.getTab() != recipeBookTabButton.getTab()) {
                this.f_30596589.setToggled(false);
                this.f_30596589 = recipeBookTabButton;
                this.f_30596589.setToggled(true);
                this.f_86399980 = this.f_30596589.getTab();
                this.f_22088107.m_14984437();
                this.m_91703882();
                this.f_22088107.m_85790527(this.f_86399980, this.f_48506964, this.f_57866870);
            }
        }
    }

    public void m_37762076() {
        if (this.m_24986368()) {
            this.m_80282588();
            this.m_91703882();
            this.f_22088107.m_85790527(this.f_86399980, this.f_48506964, this.f_57866870);
            this.m_85827925();
        }
    }

    @Override
    public void recipesShown(List<Recipe> list) {
        if (this.m_24986368()) {
            for (Recipe recipe : list) {
                this.f_34618802.player.onRecipeDisplayed(recipe);
            }

            for (Entry<CreativeModeTab, List<RecipeCollection>> entry : this.f_53364476.entrySet()) {
                for (RecipeCollection recipeCollection : entry.getValue()) {
                    if (recipeCollection.m_28401639().equals(list)) {
                        recipeCollection.m_28401639().clear();
                    }
                }
            }
        }
    }

    @Override
    public void m_11899004(Recipe recipe, int i) {
        this.m_46008530(recipe);
        if (!this.m_20364730() && i == 1) {
            this.m_56363354();
        }
    }

    private void m_46008530(Recipe recipe) {
        if (this.f_86270493 instanceof CraftingTableMenu) {
            CraftingTableMenu craftingTableMenu = (CraftingTableMenu)this.f_86270493;
            this.m_72961653(recipe, craftingTableMenu.slots, craftingTableMenu.networkId, craftingTableMenu.inventory, craftingTableMenu.resultInventory);
        } else if (this.f_86270493 instanceof PlayerMenu) {
            PlayerMenu playerMenu = (PlayerMenu)this.f_86270493;
            this.m_72961653(recipe, playerMenu.slots, playerMenu.networkId, playerMenu.craftingInventory, playerMenu.resultInventory);
        }
    }

    private void m_72961653(Recipe recipe, List<InventorySlot> list, int i, CraftingInventory craftingInventory, ResultInventory resultInventory) {
        if (this.f_67138543.getRecipe() == null || this.f_67138543.getRecipe() != recipe) {
            List<PlaceRecipeC2SPacket.C_29068163> list2;
            if (!Screen.isShiftDown() && recipe.matches(craftingInventory, this.f_34618802.world)) {
                list2 = Lists.newArrayList();
            } else {
                this.f_67138543.clear();
                list2 = this.m_39454895(craftingInventory);
                craftingInventory.clear();
                resultInventory.clear();
            }

            List<Ingredient> list4 = recipe.getIngredients();
            if (recipe instanceof ShapedRecipe && craftingInventory.getSize() == 4) {
                list4 = this.m_91443729(list4, craftingInventory);
            }

            List<PlaceRecipeC2SPacket.C_29068163> list5 = Lists.newArrayList();
            if (CraftingManager.m_89958009(this.f_34618802.player.inventory, craftingInventory, recipe)) {
                list5 = this.m_71054186(list5, list, craftingInventory.getWidth(), list4, recipe);
            } else {
                this.m_42465457(recipe, list4, list, craftingInventory);
            }

            this.f_34618802.interactionManager.placeRecipe(i, list2, list5, this.f_34618802.player);
            this.f_34618802.player.inventory.markDirty();
        }
    }

    private List<Ingredient> m_91443729(List<Ingredient> list, CraftingInventory craftingInventory) {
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

    private List<PlaceRecipeC2SPacket.C_29068163> m_71054186(
        List<PlaceRecipeC2SPacket.C_29068163> list, List<InventorySlot> list2, int i, List<Ingredient> list3, Recipe recipe
    ) {
        while (CraftingManager.m_65982899(this.f_34618802.player.inventory, recipe)) {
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
                                PlaceRecipeC2SPacket.C_29068163 c_29068163 = this.m_73989677(inventorySlot, ingredient);
                                if (c_29068163 == null) {
                                    bl = true;
                                    break;
                                }

                                list.add(c_29068163);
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
    private PlaceRecipeC2SPacket.C_29068163 m_73989677(InventorySlot inventorySlot, Ingredient ingredient) {
        PlayerInventory playerInventory = this.f_34618802.player.inventory;
        int i = playerInventory.m_35421141(ingredient, inventorySlot.getItem().isEmpty() ? 32767 : inventorySlot.getItem().getMetadata());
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

            return new PlaceRecipeC2SPacket.C_29068163(itemStack.copy(), inventorySlot.index, i);
        } else {
            return null;
        }
    }

    private List<PlaceRecipeC2SPacket.C_29068163> m_39454895(CraftingInventory craftingInventory) {
        PlayerInventory playerInventory = this.f_34618802.player.inventory;
        List<PlaceRecipeC2SPacket.C_29068163> list = Lists.newArrayList();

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
                        this.f_34618802.player.dropItem(itemStack2, true);
                    }

                    craftingInventory.removeItem(i, 1);
                    int k = i + 1;
                    list.add(new PlaceRecipeC2SPacket.C_29068163(itemStack2.copy(), k, j));
                }
            }
        }

        return list;
    }

    private void m_42465457(Recipe recipe, List<Ingredient> list, List<InventorySlot> list2, CraftingInventory craftingInventory) {
        ItemStack itemStack = recipe.getResult();
        this.f_67138543.setRecipe(recipe);
        int i = 1;
        this.f_67138543.addIngredient(new GhostRecipe.GhostIngredient(itemStack, list2.get(0).x, list2.get(0).y, false));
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

                        this.f_67138543.addIngredient(new GhostRecipe.GhostIngredient(itemStack2, inventorySlot.x, inventorySlot.y, bl));
                    }
                }
            }

            if (j < craftingInventory.getWidth()) {
                i += craftingInventory.getWidth() - j;
            }
        }
    }
}

