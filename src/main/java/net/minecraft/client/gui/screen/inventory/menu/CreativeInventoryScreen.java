package net.minecraft.client.gui.screen.inventory.menu;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Hotbar;
import net.minecraft.client.HotbarManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.screen.menu.AchievementsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.language.I18n;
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
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
public class CreativeInventoryScreen extends PlayerInventoryScreen {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/creative_inventory/tabs.png");
    private static final SimpleInventory INVENTORY = new SimpleInventory("tmp", true, 45);
    private static int selectedTab = CreativeModeTab.BUILDING_BLOCKS.getId();
    private float scrollPosition;
    private boolean hasScrollBar;
    private boolean isMouseButtonDown;
    private TextFieldWidget searchField;
    private List<InventorySlot> slots;
    private InventorySlot slot;
    private boolean scrolling;
    private CreativeInventoryListener listener;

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
        }
    }

    @Override
    protected void clickSlot(@Nullable InventorySlot inventorySlot, int i, int j, ActionType actionType) {
        this.scrolling = true;
        boolean bl = actionType == ActionType.QUICK_MOVE;
        actionType = i == -999 && actionType == ActionType.PICKUP ? ActionType.THROW : actionType;
        if (inventorySlot == null && selectedTab != CreativeModeTab.INVENTORY.getId() && actionType != ActionType.QUICK_CRAFT) {
            PlayerInventory playerInventory2 = this.minecraft.player.inventory;
            if (!playerInventory2.getCursorItem().isEmpty()) {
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
                    } else if (itemStack3.getSize() == 1) {
                        playerInventory.setCursorItem(ItemStack.EMPTY);
                    } else {
                        itemStack3.decrease(1);
                    }
                } else if (!itemStack4.isEmpty() && itemStack3.isEmpty()) {
                    playerInventory.setCursorItem(itemStack4.copy());
                    itemStack3 = playerInventory.getCursorItem();
                    if (bl) {
                        itemStack3.setSize(itemStack3.getMaxSize());
                    }
                } else {
                    playerInventory.setCursorItem(ItemStack.EMPTY);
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
                    } else if (actionType == ActionType.THROW && itemStack8 != ItemStack.EMPTY) {
                        ItemStack itemStack10 = itemStack8.copy();
                        itemStack10.setSize(j == 0 ? 1 : itemStack10.getMaxSize());
                        this.minecraft.player.dropItem(itemStack10, true);
                        this.minecraft.interactionManager.dropItemFromCreativeMenu(itemStack10);
                    }
                }
            }
        }
    }

    @Override
    protected void checkStatusEffects() {
        int i = this.x;
        super.checkStatusEffects();
        if (this.searchField != null && this.x != i) {
            this.searchField.x = this.x + 82;
        }
    }

    @Override
    public void init() {
        if (this.minecraft.interactionManager.hasCreativeInventory()) {
            super.init();
            this.buttons.clear();
            Keyboard.enableRepeatEvents(true);
            this.searchField = new TextFieldWidget(0, this.textRenderer, this.x + 82, this.y + 6, 89, this.textRenderer.fontHeight);
            this.searchField.setMaxLength(15);
            this.searchField.setHasBorder(false);
            this.searchField.setVisible(false);
            this.searchField.setEditableColor(16777215);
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
    public void removed() {
        super.removed();
        if (this.minecraft.player != null && this.minecraft.player.inventory != null) {
            this.minecraft.player.playerMenu.removeListener(this.listener);
        }

        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void keyPressed(char c, int i) {
        if (selectedTab != CreativeModeTab.SEARCH.getId()) {
            if (GameOptions.isPressed(this.minecraft.options.chatKey)) {
                this.setSelectedTab(CreativeModeTab.SEARCH);
            } else {
                super.keyPressed(c, i);
            }
        } else {
            if (this.scrolling) {
                this.scrolling = false;
                this.searchField.setText("");
            }

            if (!this.moveHoveredSlotToHotbar(i)) {
                if (this.searchField.keyPressed(c, i)) {
                    this.search();
                } else {
                    super.keyPressed(c, i);
                }
            }
        }
    }

    private void search() {
        CreativeInventoryScreen.CreativePlayerMenu creativePlayerMenu = (CreativeInventoryScreen.CreativePlayerMenu)this.menu;
        creativePlayerMenu.items.clear();

        for (Item item : Item.REGISTRY) {
            if (item != null && item.getCreativeModeTab() != null) {
                item.addToCreativeMenu(item, null, creativePlayerMenu.items);
            }
        }

        for (Enchantment enchantment : Enchantment.REGISTRY) {
            if (enchantment != null && enchantment.category != null) {
                Items.ENCHANTED_BOOK.addToCreativeMenu(enchantment, creativePlayerMenu.items);
            }
        }

        Iterator<ItemStack> iterator = creativePlayerMenu.items.iterator();
        String string = this.searchField.getText().toLowerCase(Locale.ROOT);

        while (iterator.hasNext()) {
            ItemStack itemStack = iterator.next();
            boolean bl = false;

            for (String string2 : itemStack.getTooltip(this.minecraft.player, this.minecraft.options.advancedItemTooltips)) {
                if (Formatting.strip(string2).toLowerCase(Locale.ROOT).contains(string)) {
                    bl = true;
                    break;
                }
            }

            if (!bl) {
                iterator.remove();
            }
        }

        this.scrollPosition = 0.0F;
        creativePlayerMenu.scrollItems(0.0F);
    }

    @Override
    protected void renderLabels(int i, int j) {
        CreativeModeTab creativeModeTab = CreativeModeTab.ALL[selectedTab];
        if (creativeModeTab.hasTooltips()) {
            GlStateManager.disableBlend();
            this.textRenderer.draw(I18n.translate(creativeModeTab.getDisplayName()), 8, 6, 4210752);
        }
    }

    @Override
    protected void mouseClicked(int i, int j, int k) {
        if (k == 0) {
            int l = i - this.x;
            int m = j - this.y;

            for (CreativeModeTab creativeModeTab : CreativeModeTab.ALL) {
                if (this.isInRow(creativeModeTab, l, m)) {
                    return;
                }
            }
        }

        super.mouseClicked(i, j, k);
    }

    @Override
    protected void mouseReleased(int i, int j, int k) {
        if (k == 0) {
            int l = i - this.x;
            int m = j - this.y;

            for (CreativeModeTab creativeModeTab : CreativeModeTab.ALL) {
                if (this.isInRow(creativeModeTab, l, m)) {
                    this.setSelectedTab(creativeModeTab);
                    return;
                }
            }
        }

        super.mouseReleased(i, j, k);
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
            for (int j = 0; j < 9; j++) {
                Hotbar hotbar = this.minecraft.hotbarManager.get(j);
                if (hotbar != null && !hotbar.isEmpty()) {
                    creativePlayerMenu.items.addAll(hotbar);
                } else {
                    for (int k = 0; k < 9; k++) {
                        if (k == j) {
                            ItemStack itemStack = new ItemStack(Items.PAPER);
                            itemStack.getOrCreateNbt("CustomCreativeLock");
                            String string = GameOptions.getKeyName(this.minecraft.options.hotbarKeyBindings[j].getKeyCode());
                            itemStack.setHoverName(new TranslatableText("inventory.hotbarInfo", string).getString());
                            creativePlayerMenu.items.add(itemStack);
                        } else {
                            creativePlayerMenu.items.add(ItemStack.EMPTY);
                        }
                    }
                }
            }
        } else {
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
                this.searchField.setText("");
                this.search();
            } else {
                this.searchField.setVisible(false);
                this.searchField.setFocusUnlocked(true);
                this.searchField.setFocused(false);
            }
        }

        this.scrollPosition = 0.0F;
        creativePlayerMenu.scrollItems(0.0F);
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        int i = Mouse.getEventDWheel();
        if (i != 0 && this.hasScrollbar()) {
            int j = (((CreativeInventoryScreen.CreativePlayerMenu)this.menu).items.size() + 9 - 1) / 9 - 5;
            if (i > 0) {
                i = 1;
            }

            if (i < 0) {
                i = -1;
            }

            this.scrollPosition = (float)(this.scrollPosition - (double)i / j);
            this.scrollPosition = MathHelper.clamp(this.scrollPosition, 0.0F, 1.0F);
            ((CreativeInventoryScreen.CreativePlayerMenu)this.menu).scrollItems(this.scrollPosition);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        boolean bl = Mouse.isButtonDown(0);
        int k = this.x;
        int l = this.y;
        int m = k + 175;
        int n = l + 18;
        int o = m + 14;
        int p = n + 112;
        if (!this.isMouseButtonDown && bl && i >= m && j >= n && i < o && j < p) {
            this.hasScrollBar = this.hasScrollbar();
        }

        if (!bl) {
            this.hasScrollBar = false;
        }

        this.isMouseButtonDown = bl;
        if (this.hasScrollBar) {
            this.scrollPosition = (j - n - 7.5F) / (p - n - 15.0F);
            this.scrollPosition = MathHelper.clamp(this.scrollPosition, 0.0F, 1.0F);
            ((CreativeInventoryScreen.CreativePlayerMenu)this.menu).scrollItems(this.scrollPosition);
        }

        super.render(i, j, f);

        for (CreativeModeTab creativeModeTab : CreativeModeTab.ALL) {
            if (this.renderTabTooltipIfHovered(creativeModeTab, i, j)) {
                break;
            }
        }

        if (this.slot != null && selectedTab == CreativeModeTab.INVENTORY.getId() && this.isMouseInRegion(this.slot.x, this.slot.y, 16, 16, i, j)) {
            this.renderTooltip(I18n.translate("inventory.binSlot"), i, j);
        }

        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableLighting();
    }

    @Override
    protected void renderTooltip(ItemStack itemStack, int i, int j) {
        if (selectedTab == CreativeModeTab.SEARCH.getId()) {
            List<String> list = itemStack.getTooltip(this.minecraft.player, this.minecraft.options.advancedItemTooltips);
            CreativeModeTab creativeModeTab = itemStack.getItem().getCreativeModeTab();
            if (creativeModeTab == null && itemStack.getItem() == Items.ENCHANTED_BOOK) {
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

            if (creativeModeTab != null) {
                list.add(1, "" + Formatting.BOLD + Formatting.BLUE + I18n.translate(creativeModeTab.getDisplayName()));
            }

            for (int k = 0; k < list.size(); k++) {
                if (k == 0) {
                    list.set(k, itemStack.getRarity().formatting + list.get(k));
                } else {
                    list.set(k, Formatting.GRAY + list.get(k));
                }
            }

            this.renderTooltip(list, i, j);
        } else {
            super.renderTooltip(itemStack, i, j);
        }
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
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
        this.searchField.render();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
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

    protected boolean isInRow(CreativeModeTab creativeModeTab, int i, int j) {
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

        return i >= l && i <= l + 28 && j >= m && j <= m + 32;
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

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.id == 0) {
            this.minecraft.openScreen(new AchievementsScreen(this, this.minecraft.player.getStats()));
        }

        if (buttonWidget.id == 1) {
            this.minecraft.openScreen(new StatsScreen(this, this.minecraft.player.getStats()));
        }
    }

    public int getSelectedTab() {
        return selectedTab;
    }

    public static void saveOrLoadToolbar(Minecraft minecraft, int i) {
        LocalClientPlayerEntity localClientPlayerEntity = minecraft.player;
        HotbarManager hotbarManager = minecraft.hotbarManager;
        Hotbar hotbar = hotbarManager.get(i);
        if (Screen.isShiftDown()) {
            for (int j = 0; j < PlayerInventory.getHotbarSize(); j++) {
                ItemStack itemStack = hotbar.get(j).copy();
                localClientPlayerEntity.inventory.setItem(j, itemStack);
                minecraft.interactionManager.addItemToCreativeMenu(itemStack, 36 + j);
            }

            localClientPlayerEntity.playerMenu.updateListeners();
        }

        if (Screen.isControlDown()) {
            for (int k = 0; k < PlayerInventory.getHotbarSize(); k++) {
                hotbar.set(k, localClientPlayerEntity.inventory.getItem(k).copy());
            }

            String string = GameOptions.getKeyName(minecraft.options.hotbarKeyBindings[i].getKeyCode());
            minecraft.gui.setOverlayMessage(new TranslatableText("inventory.hotbarSaved", string), false);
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
    static class CreativePlayerMenu extends InventoryMenu {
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
        protected void clickSlot(int i, int j, boolean bl, PlayerEntity playerEntity) {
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

