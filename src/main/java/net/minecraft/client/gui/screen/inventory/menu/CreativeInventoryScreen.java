package net.minecraft.client.gui.screen.inventory.menu;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Hotbar;
import net.minecraft.client.HotbarManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.search.SearchRegistry;
import net.minecraft.client.search.SearchTree;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.menu.ActionType;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.TooltipFlag;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.ItemTags;
import net.minecraft.tag.Tag;
import net.minecraft.tag.TagCollection;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;

@Environment(EnvType.CLIENT)
public class CreativeInventoryScreen extends PlayerInventoryScreen {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/creative_inventory/tabs.png");
    private static final SimpleInventory INVENTORY = new SimpleInventory(new LiteralText("tmp"), 45);
    private static int selectedTab = CreativeModeTab.BUILDING_BLOCKS.getId();
    private float scrollPosition;
    private boolean hasScrollBar;
    private TextFieldWidget searchField;
    private List<InventorySlot> slots;
    private InventorySlot slot;
    private CreativeInventoryListener listener;
    private boolean isMouseButtonDown;
    private boolean f_54765343;
    private final Map<Identifier, Tag<Item>> f_24883623 = Maps.newTreeMap();

    public CreativeInventoryScreen(PlayerEntity playerEntity) {
        super(new CreativeInventoryScreen.CreativePlayerMenu(playerEntity));
        playerEntity.menu = this.menu;
        this.passEvents = true;
        this.backgroundHeight = 136;
        this.backgroundWidth = 195;
    }

    @Override
    public void tick() {
        if (!this.minecraft.interactionManager.hasCreativeInventory()) {
            this.minecraft.openScreen(new SurvivalInventoryScreen(this.minecraft.player));
        } else if (this.searchField != null) {
            this.searchField.tick();
        }
    }

    @Override
    protected void clickSlot(@Nullable InventorySlot inventorySlot, int i, int j, ActionType actionType) {
        if (this.m_11224117(inventorySlot)) {
            this.searchField.setCursorToEnd();
            this.searchField.setSelectionEnd(0);
        }

        boolean bl = actionType == ActionType.QUICK_MOVE;
        actionType = i == -999 && actionType == ActionType.PICKUP ? ActionType.THROW : actionType;
        if (inventorySlot == null && selectedTab != CreativeModeTab.INVENTORY.getId() && actionType != ActionType.QUICK_CRAFT) {
            PlayerInventory playerInventory2 = this.minecraft.player.inventory;
            if (!playerInventory2.getCursorItem().isEmpty() && this.f_54765343) {
                if (j == 0) {
                    this.minecraft.player.dropItem(playerInventory2.getCursorItem(), true);
                    this.minecraft.interactionManager.dropItemFromCreativeMenu(playerInventory2.getCursorItem());
                    playerInventory2.setCursorItem(ItemStack.EMPTY);
                }

                if (j == 1) {
                    ItemStack itemStack11 = playerInventory2.getCursorItem().split(1);
                    this.minecraft.player.dropItem(itemStack11, true);
                    this.minecraft.interactionManager.dropItemFromCreativeMenu(itemStack11);
                }
            }
        } else {
            if (inventorySlot != null && !inventorySlot.canPickUp(this.minecraft.player)) {
                return;
            }

            if (inventorySlot == this.slot && bl) {
                for (int k = 0; k < this.minecraft.player.playerMenu.getItems().size(); k++) {
                    this.minecraft.interactionManager.addItemToCreativeMenu(ItemStack.EMPTY, k);
                }
            } else if (selectedTab == CreativeModeTab.INVENTORY.getId()) {
                if (inventorySlot == this.slot) {
                    this.minecraft.player.inventory.setCursorItem(ItemStack.EMPTY);
                } else if (actionType == ActionType.THROW && inventorySlot != null && inventorySlot.hasItem()) {
                    ItemStack itemStack = inventorySlot.removeItem(j == 0 ? 1 : inventorySlot.getItem().getMaxSize());
                    ItemStack itemStack2 = inventorySlot.getItem();
                    this.minecraft.player.dropItem(itemStack, true);
                    this.minecraft.interactionManager.dropItemFromCreativeMenu(itemStack);
                    this.minecraft
                        .interactionManager
                        .addItemToCreativeMenu(itemStack2, ((CreativeInventoryScreen.CreativeInventorySlot)inventorySlot).slot.index);
                } else if (actionType == ActionType.THROW && !this.minecraft.player.inventory.getCursorItem().isEmpty()) {
                    this.minecraft.player.dropItem(this.minecraft.player.inventory.getCursorItem(), true);
                    this.minecraft.interactionManager.dropItemFromCreativeMenu(this.minecraft.player.inventory.getCursorItem());
                    this.minecraft.player.inventory.setCursorItem(ItemStack.EMPTY);
                } else {
                    this.minecraft
                        .player
                        .playerMenu
                        .onClickSlot(
                            inventorySlot == null ? i : ((CreativeInventoryScreen.CreativeInventorySlot)inventorySlot).slot.index,
                            j,
                            actionType,
                            this.minecraft.player
                        );
                    this.minecraft.player.playerMenu.updateListeners();
                }
            } else if (actionType != ActionType.QUICK_CRAFT && inventorySlot.inventory == INVENTORY) {
                PlayerInventory playerInventory = this.minecraft.player.inventory;
                ItemStack itemStack3 = playerInventory.getCursorItem();
                ItemStack itemStack4 = inventorySlot.getItem();
                if (actionType == ActionType.SWAP) {
                    if (!itemStack4.isEmpty() && j >= 0 && j < 9) {
                        ItemStack itemStack5 = itemStack4.copy();
                        itemStack5.setSize(itemStack5.getMaxSize());
                        this.minecraft.player.inventory.setItem(j, itemStack5);
                        this.minecraft.player.playerMenu.updateListeners();
                    }

                    return;
                }

                if (actionType == ActionType.CLONE) {
                    if (playerInventory.getCursorItem().isEmpty() && inventorySlot.hasItem()) {
                        ItemStack itemStack6 = inventorySlot.getItem().copy();
                        itemStack6.setSize(itemStack6.getMaxSize());
                        playerInventory.setCursorItem(itemStack6);
                    }

                    return;
                }

                if (actionType == ActionType.THROW) {
                    if (!itemStack4.isEmpty()) {
                        ItemStack itemStack7 = itemStack4.copy();
                        itemStack7.setSize(j == 0 ? 1 : itemStack7.getMaxSize());
                        this.minecraft.player.dropItem(itemStack7, true);
                        this.minecraft.interactionManager.dropItemFromCreativeMenu(itemStack7);
                    }

                    return;
                }

                if (!itemStack3.isEmpty() && !itemStack4.isEmpty() && itemStack3.matchesItem(itemStack4) && ItemStack.matchesNbt(itemStack3, itemStack4)) {
                    if (j == 0) {
                        if (bl) {
                            itemStack3.setSize(itemStack3.getMaxSize());
                        } else if (itemStack3.getSize() < itemStack3.getMaxSize()) {
                            itemStack3.increase(1);
                        }
                    } else {
                        itemStack3.decrease(1);
                    }
                } else if (!itemStack4.isEmpty() && itemStack3.isEmpty()) {
                    playerInventory.setCursorItem(itemStack4.copy());
                    itemStack3 = playerInventory.getCursorItem();
                    if (bl) {
                        itemStack3.setSize(itemStack3.getMaxSize());
                    }
                } else if (j == 0) {
                    playerInventory.setCursorItem(ItemStack.EMPTY);
                } else {
                    playerInventory.getCursorItem().decrease(1);
                }
            } else if (this.menu != null) {
                ItemStack itemStack8 = inventorySlot == null ? ItemStack.EMPTY : this.menu.getSlot(inventorySlot.index).getItem();
                this.menu.onClickSlot(inventorySlot == null ? i : inventorySlot.index, j, actionType, this.minecraft.player);
                if (InventoryMenu.unpackClickDragStage(j) == 2) {
                    for (int l = 0; l < 9; l++) {
                        this.minecraft.interactionManager.addItemToCreativeMenu(this.menu.getSlot(45 + l).getItem(), 36 + l);
                    }
                } else if (inventorySlot != null) {
                    ItemStack itemStack9 = this.menu.getSlot(inventorySlot.index).getItem();
                    this.minecraft.interactionManager.addItemToCreativeMenu(itemStack9, inventorySlot.index - this.menu.slots.size() + 9 + 36);
                    int m = 45 + j;
                    if (actionType == ActionType.SWAP) {
                        this.minecraft.interactionManager.addItemToCreativeMenu(itemStack8, m - this.menu.slots.size() + 9 + 36);
                    } else if (actionType == ActionType.THROW && !itemStack8.isEmpty()) {
                        ItemStack itemStack10 = itemStack8.copy();
                        itemStack10.setSize(j == 0 ? 1 : itemStack10.getMaxSize());
                        this.minecraft.player.dropItem(itemStack10, true);
                        this.minecraft.interactionManager.dropItemFromCreativeMenu(itemStack10);
                    }

                    this.minecraft.player.playerMenu.updateListeners();
                }
            }
        }
    }

    private boolean m_11224117(@Nullable InventorySlot inventorySlot) {
        return inventorySlot != null && inventorySlot.inventory == INVENTORY;
    }

    @Override
    protected void checkStatusEffects() {
        int i = this.x;
        super.checkStatusEffects();
        if (this.searchField != null && this.x != i) {
            this.searchField.m_36306336(this.x + 82);
        }
    }

    @Override
    protected void init() {
        if (this.minecraft.interactionManager.hasCreativeInventory()) {
            super.init();
            this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
            this.searchField = new TextFieldWidget(0, this.textRenderer, this.x + 82, this.y + 6, 80, this.textRenderer.fontHeight);
            this.searchField.setMaxLength(50);
            this.searchField.setHasBorder(false);
            this.searchField.setVisible(false);
            this.searchField.setEditableColor(16777215);
            this.children.add(this.searchField);
            int i = selectedTab;
            selectedTab = -1;
            this.setSelectedTab(CreativeModeTab.ALL[i]);
            this.listener = new CreativeInventoryListener(this.minecraft);
            this.minecraft.player.playerMenu.addListener(this.listener);
        } else {
            this.minecraft.openScreen(new SurvivalInventoryScreen(this.minecraft.player));
        }
    }

    @Override
    public void resize(Minecraft minecraft, int i, int j) {
        String string = this.searchField.getText();
        this.init(minecraft, i, j);
        this.searchField.setText(string);
        if (!this.searchField.getText().isEmpty()) {
            this.search();
        }
    }

    @Override
    public void removed() {
        super.removed();
        if (this.minecraft.player != null && this.minecraft.player.inventory != null) {
            this.minecraft.player.playerMenu.removeListener(this.listener);
        }

        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
    }

    @Override
    public boolean charTyped(char c, int i) {
        if (this.isMouseButtonDown) {
            return false;
        }

        if (selectedTab != CreativeModeTab.SEARCH.getId()) {
            return false;
        }

        String string = this.searchField.getText();
        if (this.searchField.charTyped(c, i)) {
            if (!Objects.equals(string, this.searchField.getText())) {
                this.search();
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        this.isMouseButtonDown = false;
        if (selectedTab != CreativeModeTab.SEARCH.getId()) {
            if (this.minecraft.options.chatKey.matches(i, j)) {
                this.isMouseButtonDown = true;
                this.setSelectedTab(CreativeModeTab.SEARCH);
                return true;
            } else {
                return super.keyPressed(i, j, k);
            }
        } else {
            boolean bl = !this.m_11224117(this.hoveredSlot) || this.hoveredSlot != null && this.hoveredSlot.hasItem();
            if (bl && this.moveHoveredSlotToHotbar(i, j)) {
                this.isMouseButtonDown = true;
                return true;
            }

            String string = this.searchField.getText();
            if (this.searchField.keyPressed(i, j, k)) {
                if (!Objects.equals(string, this.searchField.getText())) {
                    this.search();
                }

                return true;
            } else {
                return super.keyPressed(i, j, k);
            }
        }
    }

    @Override
    public boolean keyReleased(int i, int j, int k) {
        this.isMouseButtonDown = false;
        return super.keyReleased(i, j, k);
    }

    private void search() {
        CreativeInventoryScreen.CreativePlayerMenu creativePlayerMenu = (CreativeInventoryScreen.CreativePlayerMenu)this.menu;
        creativePlayerMenu.items.clear();
        this.f_24883623.clear();
        String string = this.searchField.getText();
        if (string.isEmpty()) {
            for (Item item : Registry.ITEM) {
                item.addToCreativeMenu(CreativeModeTab.SEARCH, creativePlayerMenu.items);
            }
        } else {
            SearchTree<ItemStack> searchTree;
            if (string.startsWith("#")) {
                string = string.substring(1);
                searchTree = this.minecraft.getSearchTree(SearchRegistry.f_61090001);
                this.m_24062849(string);
            } else {
                searchTree = this.minecraft.getSearchTree(SearchRegistry.CREATIVE_NAMES);
            }

            creativePlayerMenu.items.addAll(searchTree.search(string.toLowerCase(Locale.ROOT)));
        }

        this.scrollPosition = 0.0F;
        creativePlayerMenu.scrollItems(0.0F);
    }

    private void m_24062849(String string) {
        int i = string.indexOf(58);
        Predicate<Identifier> predicate;
        if (i == -1) {
            predicate = identifier -> identifier.getPath().contains(string);
        } else {
            String string2 = string.substring(0, i).trim();
            String string3 = string.substring(i + 1).trim();
            predicate = identifier -> identifier.getNamespace().contains(string2) && identifier.getPath().contains(string3);
        }

        TagCollection<Item> tagCollection = ItemTags.getAll();
        tagCollection.getKeys().stream().filter(predicate).forEach(identifier -> {
            Tag var10000 = this.f_24883623.put(identifier, tagCollection.get(identifier));
        });
    }

    @Override
    protected void renderLabels(int i, int j) {
        CreativeModeTab creativeModeTab = CreativeModeTab.ALL[selectedTab];
        if (creativeModeTab.hasTooltips()) {
            GlStateManager.disableBlend();
            this.textRenderer.draw(I18n.translate(creativeModeTab.getDisplayName()), 8.0F, 6.0F, 4210752);
        }
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (i == 0) {
            double f = d - this.x;
            double g = e - this.y;

            for (CreativeModeTab creativeModeTab : CreativeModeTab.ALL) {
                if (this.isInRow(creativeModeTab, f, g)) {
                    return true;
                }
            }

            if (selectedTab != CreativeModeTab.INVENTORY.getId() && this.m_00909671(d, e)) {
                this.hasScrollBar = this.hasScrollbar();
                return true;
            }
        }

        return super.mouseClicked(d, e, i);
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        if (i == 0) {
            double f = d - this.x;
            double g = e - this.y;
            this.hasScrollBar = false;

            for (CreativeModeTab creativeModeTab : CreativeModeTab.ALL) {
                if (this.isInRow(creativeModeTab, f, g)) {
                    this.setSelectedTab(creativeModeTab);
                    return true;
                }
            }
        }

        return super.mouseReleased(d, e, i);
    }

    private boolean hasScrollbar() {
        return selectedTab != CreativeModeTab.INVENTORY.getId()
            && CreativeModeTab.ALL[selectedTab].hasScrollbar()
            && ((CreativeInventoryScreen.CreativePlayerMenu)this.menu).isMaxTabsReached();
    }

    private void setSelectedTab(CreativeModeTab creativeModeTab) {
        int i = selectedTab;
        selectedTab = creativeModeTab.getId();
        CreativeInventoryScreen.CreativePlayerMenu creativePlayerMenu = (CreativeInventoryScreen.CreativePlayerMenu)this.menu;
        this.draggedInvSlots.clear();
        creativePlayerMenu.items.clear();
        if (creativeModeTab == CreativeModeTab.HOTBAR) {
            HotbarManager hotbarManager = this.minecraft.getHotbarManager();

            for (int j = 0; j < 9; j++) {
                Hotbar hotbar = hotbarManager.get(j);
                if (hotbar.isEmpty()) {
                    for (int k = 0; k < 9; k++) {
                        if (k == j) {
                            ItemStack itemStack = new ItemStack(Items.PAPER);
                            itemStack.getOrCreateNbt("CustomCreativeLock");
                            String string = this.minecraft.options.hotbarKeyBindings[j].getDisplayName();
                            String string2 = this.minecraft.options.saveToolbarKey.getDisplayName();
                            itemStack.setHoverName(new TranslatableText("inventory.hotbarInfo", string2, string));
                            creativePlayerMenu.items.add(itemStack);
                        } else {
                            creativePlayerMenu.items.add(ItemStack.EMPTY);
                        }
                    }
                } else {
                    creativePlayerMenu.items.addAll(hotbar);
                }
            }
        } else if (creativeModeTab != CreativeModeTab.SEARCH) {
            creativeModeTab.addItems(creativePlayerMenu.items);
        }

        if (creativeModeTab == CreativeModeTab.INVENTORY) {
            InventoryMenu inventoryMenu = this.minecraft.player.playerMenu;
            if (this.slots == null) {
                this.slots = creativePlayerMenu.slots;
            }

            creativePlayerMenu.slots = Lists.newArrayList();

            for (int l = 0; l < inventoryMenu.slots.size(); l++) {
                InventorySlot inventorySlot = new CreativeInventoryScreen.CreativeInventorySlot(inventoryMenu.slots.get(l), l);
                creativePlayerMenu.slots.add(inventorySlot);
                if (l >= 5 && l < 9) {
                    int m = l - 5;
                    int n = m / 2;
                    int o = m % 2;
                    inventorySlot.x = 54 + n * 54;
                    inventorySlot.y = 6 + o * 27;
                } else if (l >= 0 && l < 5) {
                    inventorySlot.x = -2000;
                    inventorySlot.y = -2000;
                } else if (l == 45) {
                    inventorySlot.x = 35;
                    inventorySlot.y = 20;
                } else if (l < inventoryMenu.slots.size()) {
                    int p = l - 9;
                    int q = p % 9;
                    int r = p / 9;
                    inventorySlot.x = 9 + q * 18;
                    if (l >= 36) {
                        inventorySlot.y = 112;
                    } else {
                        inventorySlot.y = 54 + r * 18;
                    }
                }
            }

            this.slot = new InventorySlot(INVENTORY, 0, 173, 112);
            creativePlayerMenu.slots.add(this.slot);
        } else if (i == CreativeModeTab.INVENTORY.getId()) {
            creativePlayerMenu.slots = this.slots;
            this.slots = null;
        }

        if (this.searchField != null) {
            if (creativeModeTab == CreativeModeTab.SEARCH) {
                this.searchField.setVisible(true);
                this.searchField.setFocusUnlocked(false);
                this.searchField.setFocused(true);
                if (i != creativeModeTab.getId()) {
                    this.searchField.setText("");
                }

                this.search();
            } else {
                this.searchField.setVisible(false);
                this.searchField.setFocusUnlocked(true);
                this.searchField.setFocused(false);
                this.searchField.setText("");
            }
        }

        this.scrollPosition = 0.0F;
        creativePlayerMenu.scrollItems(0.0F);
    }

    @Override
    public boolean mouseScrolled(double d) {
        if (!this.hasScrollbar()) {
            return false;
        }

        int i = (((CreativeInventoryScreen.CreativePlayerMenu)this.menu).items.size() + 9 - 1) / 9 - 5;
        this.scrollPosition = (float)(this.scrollPosition - d / i);
        this.scrollPosition = MathHelper.clamp(this.scrollPosition, 0.0F, 1.0F);
        ((CreativeInventoryScreen.CreativePlayerMenu)this.menu).scrollItems(this.scrollPosition);
        return true;
    }

    @Override
    protected boolean hasClickedOutside(double d, double e, int i, int j, int k) {
        boolean bl = d < i || e < j || d >= i + this.backgroundWidth || e >= j + this.backgroundHeight;
        this.f_54765343 = bl && !this.isInRow(CreativeModeTab.ALL[selectedTab], d, e);
        return this.f_54765343;
    }

    protected boolean m_00909671(double d, double e) {
        int i = this.x;
        int j = this.y;
        int k = i + 175;
        int l = j + 18;
        int m = k + 14;
        int n = l + 112;
        return d >= k && e >= l && d < m && e < n;
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        if (this.hasScrollBar) {
            int j = this.y + 18;
            int k = j + 112;
            this.scrollPosition = ((float)e - j - 7.5F) / (k - j - 15.0F);
            this.scrollPosition = MathHelper.clamp(this.scrollPosition, 0.0F, 1.0F);
            ((CreativeInventoryScreen.CreativePlayerMenu)this.menu).scrollItems(this.scrollPosition);
            return true;
        } else {
            return super.mouseDragged(d, e, i, f, g);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        super.render(i, j, f);

        for (CreativeModeTab creativeModeTab : CreativeModeTab.ALL) {
            if (this.renderTabTooltipIfHovered(creativeModeTab, i, j)) {
                break;
            }
        }

        if (this.slot != null && selectedTab == CreativeModeTab.INVENTORY.getId() && this.isMouseInRegion(this.slot.x, this.slot.y, 16, 16, i, j)) {
            this.renderTooltip(I18n.translate("inventory.binSlot"), i, j);
        }

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableLighting();
        this.renderTooltip(i, j);
    }

    @Override
    protected void renderTooltip(ItemStack itemStack, int i, int j) {
        if (selectedTab == CreativeModeTab.SEARCH.getId()) {
            List<Text> list = itemStack.getTooltip(
                this.minecraft.player, this.minecraft.options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL
            );
            List<String> list2 = Lists.newArrayListWithCapacity(list.size());

            for (Text text : list) {
                list2.add(text.getFormattedString());
            }

            Item item = itemStack.getItem();
            CreativeModeTab creativeModeTab = item.getCreativeModeTab();
            if (creativeModeTab == null && item == Items.ENCHANTED_BOOK) {
                Map<Enchantment, Integer> map = EnchantmentHelper.getEnchantments(itemStack);
                if (map.size() == 1) {
                    Enchantment enchantment = map.keySet().iterator().next();

                    for (CreativeModeTab creativeModeTab2 : CreativeModeTab.ALL) {
                        if (creativeModeTab2.hasEchantmentCategory(enchantment.category)) {
                            creativeModeTab = creativeModeTab2;
                            break;
                        }
                    }
                }
            }

            this.f_24883623.forEach((identifier, tag) -> {
                if (tag.contains(item)) {
                    list2.add(1, "" + Formatting.BOLD + Formatting.DARK_PURPLE + "#" + identifier);
                }
            });
            if (creativeModeTab != null) {
                list2.add(1, "" + Formatting.BOLD + Formatting.BLUE + I18n.translate(creativeModeTab.getDisplayName()));
            }

            for (int k = 0; k < list2.size(); k++) {
                if (k == 0) {
                    list2.set(k, itemStack.getRarity().formatting + list2.get(k));
                } else {
                    list2.set(k, Formatting.GRAY + list2.get(k));
                }
            }

            this.renderTooltip(list2, i, j);
        } else {
            super.renderTooltip(itemStack, i, j);
        }
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        Lighting.turnOnGui();
        CreativeModeTab creativeModeTab = CreativeModeTab.ALL[selectedTab];

        for (CreativeModeTab creativeModeTab2 : CreativeModeTab.ALL) {
            this.minecraft.getTextureManager().bind(MENU_LOCATION);
            if (creativeModeTab2.getId() != selectedTab) {
                this.renderTabIcon(creativeModeTab2);
            }
        }

        this.minecraft.getTextureManager().bind(new Identifier("textures/gui/container/creative_inventory/tab_" + creativeModeTab.getTexture()));
        this.drawTexture(this.x, this.y, 0, 0, this.backgroundWidth, this.backgroundHeight);
        this.searchField.render(i, j, f);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        int k = this.x + 175;
        int l = this.y + 18;
        int m = l + 112;
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        if (creativeModeTab.hasScrollbar()) {
            this.drawTexture(k, l + (int)((m - l - 17) * this.scrollPosition), 232 + (this.hasScrollbar() ? 0 : 12), 0, 12, 15);
        }

        this.renderTabIcon(creativeModeTab);
        if (creativeModeTab == CreativeModeTab.INVENTORY) {
            SurvivalInventoryScreen.renderEntity(this.x + 88, this.y + 45, 20, this.x + 88 - i, this.y + 45 - 30 - j, this.minecraft.player);
        }
    }

    protected boolean isInRow(CreativeModeTab creativeModeTab, double d, double e) {
        int i = creativeModeTab.getColumn();
        int j = 28 * i;
        int k = 0;
        if (creativeModeTab.isRightAligned()) {
            j = this.backgroundWidth - 28 * (6 - i) + 2;
        } else if (i > 0) {
            j += i;
        }

        if (creativeModeTab.isTopRow()) {
            k -= 32;
        } else {
            k += this.backgroundHeight;
        }

        return d >= j && d <= j + 28 && e >= k && e <= k + 32;
    }

    protected boolean renderTabTooltipIfHovered(CreativeModeTab creativeModeTab, int i, int j) {
        int k = creativeModeTab.getColumn();
        int l = 28 * k;
        int m = 0;
        if (creativeModeTab.isRightAligned()) {
            l = this.backgroundWidth - 28 * (6 - k) + 2;
        } else if (k > 0) {
            l += k;
        }

        if (creativeModeTab.isTopRow()) {
            m -= 32;
        } else {
            m += this.backgroundHeight;
        }

        if (this.isMouseInRegion(l + 3, m + 3, 23, 27, i, j)) {
            this.renderTooltip(I18n.translate(creativeModeTab.getDisplayName()), i, j);
            return true;
        } else {
            return false;
        }
    }

    protected void renderTabIcon(CreativeModeTab creativeModeTab) {
        boolean bl = creativeModeTab.getId() == selectedTab;
        boolean bl2 = creativeModeTab.isTopRow();
        int i = creativeModeTab.getColumn();
        int j = i * 28;
        int k = 0;
        int l = this.x + 28 * i;
        int m = this.y;
        int n = 32;
        if (bl) {
            k += 32;
        }

        if (creativeModeTab.isRightAligned()) {
            l = this.x + this.backgroundWidth - 28 * (6 - i);
        } else if (i > 0) {
            l += i;
        }

        if (bl2) {
            m -= 28;
        } else {
            k += 64;
            m += this.backgroundHeight - 4;
        }

        GlStateManager.disableLighting();
        this.drawTexture(l, m, j, k, 28, 32);
        this.drawOffset = 100.0F;
        this.itemRenderer.zOffset = 100.0F;
        l += 6;
        m += 8 + (bl2 ? 1 : -1);
        GlStateManager.enableLighting();
        GlStateManager.enableRescaleNormal();
        ItemStack itemStack = creativeModeTab.getIcon();
        this.itemRenderer.renderGuiItem(itemStack, l, m);
        this.itemRenderer.renderGuiItemDecoration(this.textRenderer, itemStack, l, m);
        GlStateManager.disableLighting();
        this.itemRenderer.zOffset = 0.0F;
        this.drawOffset = 0.0F;
    }

    public int getSelectedTab() {
        return selectedTab;
    }

    public static void saveOrLoadToolbar(Minecraft minecraft, int i, boolean bl, boolean bl2) {
        LocalClientPlayerEntity localClientPlayerEntity = minecraft.player;
        HotbarManager hotbarManager = minecraft.getHotbarManager();
        Hotbar hotbar = hotbarManager.get(i);
        if (bl) {
            for (int j = 0; j < PlayerInventory.getHotbarSize(); j++) {
                ItemStack itemStack = hotbar.get(j).copy();
                localClientPlayerEntity.inventory.setItem(j, itemStack);
                minecraft.interactionManager.addItemToCreativeMenu(itemStack, 36 + j);
            }

            localClientPlayerEntity.playerMenu.updateListeners();
        } else if (bl2) {
            for (int k = 0; k < PlayerInventory.getHotbarSize(); k++) {
                hotbar.set(k, localClientPlayerEntity.inventory.getItem(k).copy());
            }

            String string = minecraft.options.hotbarKeyBindings[i].getDisplayName();
            String string2 = minecraft.options.loadToolbarKey.getDisplayName();
            minecraft.gui.setOverlayMessage(new TranslatableText("inventory.hotbarSaved", string2, string), false);
            hotbarManager.save();
        }
    }

    @Environment(EnvType.CLIENT)
    class CreativeInventorySlot extends InventorySlot {
        private final InventorySlot slot;

        public CreativeInventorySlot(InventorySlot inventorySlot, int i) {
            super(inventorySlot.inventory, i, 0, 0);
            this.slot = inventorySlot;
        }

        @Override
        public ItemStack onItemRemoved(PlayerEntity playerEntity, ItemStack itemStack) {
            this.slot.onItemRemoved(playerEntity, itemStack);
            return itemStack;
        }

        @Override
        public boolean isItemAllowed(ItemStack itemStack) {
            return this.slot.isItemAllowed(itemStack);
        }

        @Override
        public ItemStack getItem() {
            return this.slot.getItem();
        }

        @Override
        public boolean hasItem() {
            return this.slot.hasItem();
        }

        @Override
        public void setItem(ItemStack itemStack) {
            this.slot.setItem(itemStack);
        }

        @Override
        public void markDirty() {
            this.slot.markDirty();
        }

        @Override
        public int getMaxStackSize() {
            return this.slot.getMaxStackSize();
        }

        @Override
        public int getMaxStackSize(ItemStack itemStack) {
            return this.slot.getMaxStackSize(itemStack);
        }

        @Nullable
        @Override
        public String getTexture() {
            return this.slot.getTexture();
        }

        @Override
        public ItemStack removeItem(int i) {
            return this.slot.removeItem(i);
        }

        @Override
        public boolean equals(Inventory inventory, int i) {
            return this.slot.equals(inventory, i);
        }

        @Override
        public boolean isActive() {
            return this.slot.isActive();
        }

        @Override
        public boolean canPickUp(PlayerEntity playerEntity) {
            return this.slot.canPickUp(playerEntity);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class CreativePlayerMenu extends InventoryMenu {
        public DefaultedList<ItemStack> items = DefaultedList.ofNull();

        public CreativePlayerMenu(PlayerEntity playerEntity) {
            PlayerInventory playerInventory = playerEntity.inventory;

            for (int i = 0; i < 5; i++) {
                for (int j = 0; j < 9; j++) {
                    this.addSlot(new CreativeInventoryScreen.CreativePlayerMenuSlot(CreativeInventoryScreen.INVENTORY, i * 9 + j, 9 + j * 18, 18 + i * 18));
                }
            }

            for (int k = 0; k < 9; k++) {
                this.addSlot(new InventorySlot(playerInventory, k, 9 + k * 18, 112));
            }

            this.scrollItems(0.0F);
        }

        @Override
        public boolean isValid(PlayerEntity playerEntity) {
            return true;
        }

        public void scrollItems(float f) {
            int i = (this.items.size() + 9 - 1) / 9 - 5;
            int j = (int)(f * i + 0.5);
            if (j < 0) {
                j = 0;
            }

            for (int k = 0; k < 5; k++) {
                for (int l = 0; l < 9; l++) {
                    int m = l + (k + j) * 9;
                    if (m >= 0 && m < this.items.size()) {
                        CreativeInventoryScreen.INVENTORY.setItem(l + k * 9, this.items.get(m));
                    } else {
                        CreativeInventoryScreen.INVENTORY.setItem(l + k * 9, ItemStack.EMPTY);
                    }
                }
            }
        }

        public boolean isMaxTabsReached() {
            return this.items.size() > 45;
        }

        @Override
        public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
            if (i >= this.slots.size() - 9 && i < this.slots.size()) {
                InventorySlot inventorySlot = this.slots.get(i);
                if (inventorySlot != null && inventorySlot.hasItem()) {
                    inventorySlot.setItem(ItemStack.EMPTY);
                }
            }

            return ItemStack.EMPTY;
        }

        @Override
        public boolean canRemoveForPickupAll(ItemStack itemStack, InventorySlot inventorySlot) {
            return inventorySlot.y > 90;
        }

        @Override
        public boolean canClickDragInto(InventorySlot inventorySlot) {
            return inventorySlot.inventory instanceof PlayerInventory || inventorySlot.y > 90 && inventorySlot.x <= 162;
        }
    }

    @Environment(EnvType.CLIENT)
    static class CreativePlayerMenuSlot extends InventorySlot {
        public CreativePlayerMenuSlot(Inventory inventory, int i, int j, int k) {
            super(inventory, i, j, k);
        }

        @Override
        public boolean canPickUp(PlayerEntity playerEntity) {
            return super.canPickUp(playerEntity) && this.hasItem() ? this.getItem().getNbt("CustomCreativeLock") == null : !this.hasItem();
        }
    }
}

