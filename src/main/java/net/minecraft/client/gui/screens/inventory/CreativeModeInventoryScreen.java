package net.minecraft.client.gui.screens.inventory;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.HotbarManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.inventory.Hotbar;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.searchtree.SearchRegistry;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.Tag;
import net.minecraft.tags.TagCollection;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

@Environment(EnvType.CLIENT)
public class CreativeModeInventoryScreen extends EffectRenderingInventoryScreen<CreativeModeInventoryScreen.ItemPickerMenu> {
    /**
     * The location of the creative inventory tabs texture
     */
    private static final ResourceLocation CREATIVE_TABS_LOCATION = new ResourceLocation("textures/gui/container/creative_inventory/tabs.png");
    private static final String GUI_CREATIVE_TAB_PREFIX = "textures/gui/container/creative_inventory/tab_";
    private static final String CUSTOM_SLOT_LOCK = "CustomCreativeLock";
    private static final int NUM_ROWS = 5;
    private static final int NUM_COLS = 9;
    private static final int TAB_WIDTH = 28;
    private static final int TAB_HEIGHT = 32;
    private static final int SCROLLER_WIDTH = 12;
    private static final int SCROLLER_HEIGHT = 15;
    static final SimpleContainer CONTAINER = new SimpleContainer(45);
    private static final Component TRASH_SLOT_TOOLTIP = new TranslatableComponent("inventory.binSlot");
    private static final int TEXT_COLOR = 16777215;
    /**
     * Currently selected creative inventory tab index.
     */
    private static int selectedTab = CreativeModeTab.TAB_BUILDING_BLOCKS.getId();
    /**
     * Amount scrolled in Creative mode inventory (0 = top, 1 = bottom)
     */
    private float scrollOffs;
    /**
     * True if the scrollbar is being dragged
     */
    private boolean scrolling;
    private EditBox searchBox;
    @Nullable
    private List<Slot> originalSlots;
    @Nullable
    private Slot destroyItemSlot;
    private CreativeInventoryListener listener;
    private boolean ignoreTextInput;
    private boolean hasClickedOutside;
    private final Map<ResourceLocation, Tag<Item>> visibleTags = Maps.newTreeMap();

    public CreativeModeInventoryScreen(Player player) {
        super(new CreativeModeInventoryScreen.ItemPickerMenu(player), player.getInventory(), TextComponent.EMPTY);
        player.containerMenu = this.menu;
        this.passEvents = true;
        this.imageHeight = 136;
        this.imageWidth = 195;
    }

    @Override
    public void containerTick() {
        super.containerTick();
        if (!this.minecraft.gameMode.hasInfiniteItems()) {
            this.minecraft.setScreen(new InventoryScreen(this.minecraft.player));
        } else if (this.searchBox != null) {
            this.searchBox.tick();
        }
    }

    /**
     * Called when the mouse is clicked over a slot or outside the gui.
     */
    @Override
    protected void slotClicked(@Nullable Slot slot, int slotId, int mouseButton, ClickType type) {
        if (this.isCreativeSlot(slot)) {
            this.searchBox.moveCursorToEnd();
            this.searchBox.setHighlightPos(0);
        }

        boolean bl = type == ClickType.QUICK_MOVE;
        type = slotId == -999 && type == ClickType.PICKUP ? ClickType.THROW : type;
        if (slot == null && selectedTab != CreativeModeTab.TAB_INVENTORY.getId() && type != ClickType.QUICK_CRAFT) {
            if (!this.menu.getCarried().isEmpty() && this.hasClickedOutside) {
                if (mouseButton == 0) {
                    this.minecraft.player.drop(this.menu.getCarried(), true);
                    this.minecraft.gameMode.handleCreativeModeItemDrop(this.menu.getCarried());
                    this.menu.setCarried(ItemStack.EMPTY);
                }

                if (mouseButton == 1) {
                    ItemStack itemStack11 = this.menu.getCarried().split(1);
                    this.minecraft.player.drop(itemStack11, true);
                    this.minecraft.gameMode.handleCreativeModeItemDrop(itemStack11);
                }
            }
        } else {
            if (slot != null && !slot.mayPickup(this.minecraft.player)) {
                return;
            }

            if (slot == this.destroyItemSlot && bl) {
                for (int i = 0; i < this.minecraft.player.inventoryMenu.getItems().size(); i++) {
                    this.minecraft.gameMode.handleCreativeModeItemAdd(ItemStack.EMPTY, i);
                }
            } else if (selectedTab == CreativeModeTab.TAB_INVENTORY.getId()) {
                if (slot == this.destroyItemSlot) {
                    this.menu.setCarried(ItemStack.EMPTY);
                } else if (type == ClickType.THROW && slot != null && slot.hasItem()) {
                    ItemStack itemStack = slot.remove(mouseButton == 0 ? 1 : slot.getItem().getMaxStackSize());
                    ItemStack itemStack2 = slot.getItem();
                    this.minecraft.player.drop(itemStack, true);
                    this.minecraft.gameMode.handleCreativeModeItemDrop(itemStack);
                    this.minecraft.gameMode.handleCreativeModeItemAdd(itemStack2, ((CreativeModeInventoryScreen.SlotWrapper)slot).target.index);
                } else if (type == ClickType.THROW && !this.menu.getCarried().isEmpty()) {
                    this.minecraft.player.drop(this.menu.getCarried(), true);
                    this.minecraft.gameMode.handleCreativeModeItemDrop(this.menu.getCarried());
                    this.menu.setCarried(ItemStack.EMPTY);
                } else {
                    this.minecraft
                        .player
                        .inventoryMenu
                        .clicked(slot == null ? slotId : ((CreativeModeInventoryScreen.SlotWrapper)slot).target.index, mouseButton, type, this.minecraft.player);
                    this.minecraft.player.inventoryMenu.broadcastChanges();
                }
            } else if (type != ClickType.QUICK_CRAFT && slot.container == CONTAINER) {
                ItemStack itemStack3 = this.menu.getCarried();
                ItemStack itemStack4 = slot.getItem();
                if (type == ClickType.SWAP) {
                    if (!itemStack4.isEmpty()) {
                        ItemStack itemStack5 = itemStack4.copy();
                        itemStack5.setCount(itemStack5.getMaxStackSize());
                        this.minecraft.player.getInventory().setItem(mouseButton, itemStack5);
                        this.minecraft.player.inventoryMenu.broadcastChanges();
                    }

                    return;
                }

                if (type == ClickType.CLONE) {
                    if (this.menu.getCarried().isEmpty() && slot.hasItem()) {
                        ItemStack itemStack6 = slot.getItem().copy();
                        itemStack6.setCount(itemStack6.getMaxStackSize());
                        this.menu.setCarried(itemStack6);
                    }

                    return;
                }

                if (type == ClickType.THROW) {
                    if (!itemStack4.isEmpty()) {
                        ItemStack itemStack7 = itemStack4.copy();
                        itemStack7.setCount(mouseButton == 0 ? 1 : itemStack7.getMaxStackSize());
                        this.minecraft.player.drop(itemStack7, true);
                        this.minecraft.gameMode.handleCreativeModeItemDrop(itemStack7);
                    }

                    return;
                }

                if (!itemStack3.isEmpty() && !itemStack4.isEmpty() && itemStack3.sameItem(itemStack4) && ItemStack.tagMatches(itemStack3, itemStack4)) {
                    if (mouseButton == 0) {
                        if (bl) {
                            itemStack3.setCount(itemStack3.getMaxStackSize());
                        } else if (itemStack3.getCount() < itemStack3.getMaxStackSize()) {
                            itemStack3.grow(1);
                        }
                    } else {
                        itemStack3.shrink(1);
                    }
                } else if (!itemStack4.isEmpty() && itemStack3.isEmpty()) {
                    this.menu.setCarried(itemStack4.copy());
                    itemStack3 = this.menu.getCarried();
                    if (bl) {
                        itemStack3.setCount(itemStack3.getMaxStackSize());
                    }
                } else if (mouseButton == 0) {
                    this.menu.setCarried(ItemStack.EMPTY);
                } else {
                    this.menu.getCarried().shrink(1);
                }
            } else if (this.menu != null) {
                ItemStack itemStack8 = slot == null ? ItemStack.EMPTY : this.menu.getSlot(slot.index).getItem();
                this.menu.clicked(slot == null ? slotId : slot.index, mouseButton, type, this.minecraft.player);
                if (AbstractContainerMenu.getQuickcraftHeader(mouseButton) == 2) {
                    for (int j = 0; j < 9; j++) {
                        this.minecraft.gameMode.handleCreativeModeItemAdd(this.menu.getSlot(45 + j).getItem(), 36 + j);
                    }
                } else if (slot != null) {
                    ItemStack itemStack9 = this.menu.getSlot(slot.index).getItem();
                    this.minecraft.gameMode.handleCreativeModeItemAdd(itemStack9, slot.index - this.menu.slots.size() + 9 + 36);
                    int k = 45 + mouseButton;
                    if (type == ClickType.SWAP) {
                        this.minecraft.gameMode.handleCreativeModeItemAdd(itemStack8, k - this.menu.slots.size() + 9 + 36);
                    } else if (type == ClickType.THROW && !itemStack8.isEmpty()) {
                        ItemStack itemStack10 = itemStack8.copy();
                        itemStack10.setCount(mouseButton == 0 ? 1 : itemStack10.getMaxStackSize());
                        this.minecraft.player.drop(itemStack10, true);
                        this.minecraft.gameMode.handleCreativeModeItemDrop(itemStack10);
                    }

                    this.minecraft.player.inventoryMenu.broadcastChanges();
                }
            }
        }
    }

    private boolean isCreativeSlot(@Nullable Slot slot) {
        return slot != null && slot.container == CONTAINER;
    }

    @Override
    protected void checkEffectRendering() {
        int i = this.leftPos;
        super.checkEffectRendering();
        if (this.searchBox != null && this.leftPos != i) {
            this.searchBox.setX(this.leftPos + 82);
        }
    }

    @Override
    protected void init() {
        if (this.minecraft.gameMode.hasInfiniteItems()) {
            super.init();
            this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
            this.searchBox = new EditBox(this.font, this.leftPos + 82, this.topPos + 6, 80, 9, new TranslatableComponent("itemGroup.search"));
            this.searchBox.setMaxLength(50);
            this.searchBox.setBordered(false);
            this.searchBox.setVisible(false);
            this.searchBox.setTextColor(16777215);
            this.addWidget(this.searchBox);
            int i = selectedTab;
            selectedTab = -1;
            this.selectTab(CreativeModeTab.TABS[i]);
            this.minecraft.player.inventoryMenu.removeSlotListener(this.listener);
            this.listener = new CreativeInventoryListener(this.minecraft);
            this.minecraft.player.inventoryMenu.addSlotListener(this.listener);
        } else {
            this.minecraft.setScreen(new InventoryScreen(this.minecraft.player));
        }
    }

    @Override
    public void resize(Minecraft minecraft, int width, int height) {
        String string = this.searchBox.getValue();
        this.init(minecraft, width, height);
        this.searchBox.setValue(string);
        if (!this.searchBox.getValue().isEmpty()) {
            this.refreshSearchResults();
        }
    }

    @Override
    public void removed() {
        super.removed();
        if (this.minecraft.player != null && this.minecraft.player.getInventory() != null) {
            this.minecraft.player.inventoryMenu.removeSlotListener(this.listener);
        }

        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (this.ignoreTextInput) {
            return false;
        }

        if (selectedTab != CreativeModeTab.TAB_SEARCH.getId()) {
            return false;
        }

        String string = this.searchBox.getValue();
        if (this.searchBox.charTyped(codePoint, modifiers)) {
            if (!Objects.equals(string, this.searchBox.getValue())) {
                this.refreshSearchResults();
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        this.ignoreTextInput = false;
        if (selectedTab != CreativeModeTab.TAB_SEARCH.getId()) {
            if (this.minecraft.options.keyChat.matches(keyCode, scanCode)) {
                this.ignoreTextInput = true;
                this.selectTab(CreativeModeTab.TAB_SEARCH);
                return true;
            } else {
                return super.keyPressed(keyCode, scanCode, modifiers);
            }
        } else {
            boolean bl = !this.isCreativeSlot(this.hoveredSlot) || this.hoveredSlot.hasItem();
            boolean bl2 = InputConstants.getKey(keyCode, scanCode).getNumericKeyValue().isPresent();
            if (bl && bl2 && this.checkHotbarKeyPressed(keyCode, scanCode)) {
                this.ignoreTextInput = true;
                return true;
            }

            String string = this.searchBox.getValue();
            if (this.searchBox.keyPressed(keyCode, scanCode, modifiers)) {
                if (!Objects.equals(string, this.searchBox.getValue())) {
                    this.refreshSearchResults();
                }

                return true;
            } else {
                return this.searchBox.isFocused() && this.searchBox.isVisible() && keyCode != 256 ? true : super.keyPressed(keyCode, scanCode, modifiers);
            }
        }
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        this.ignoreTextInput = false;
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    private void refreshSearchResults() {
        this.menu.items.clear();
        this.visibleTags.clear();
        String string = this.searchBox.getValue();
        if (string.isEmpty()) {
            for (Item item : Registry.ITEM) {
                item.fillItemCategory(CreativeModeTab.TAB_SEARCH, this.menu.items);
            }
        } else {
            SearchTree<ItemStack> searchTree;
            if (string.startsWith("#")) {
                string = string.substring(1);
                searchTree = this.minecraft.getSearchTree(SearchRegistry.CREATIVE_TAGS);
                this.updateVisibleTags(string);
            } else {
                searchTree = this.minecraft.getSearchTree(SearchRegistry.CREATIVE_NAMES);
            }

            this.menu.items.addAll(searchTree.search(string.toLowerCase(Locale.ROOT)));
        }

        this.scrollOffs = 0.0F;
        this.menu.scrollTo(0.0F);
    }

    private void updateVisibleTags(String search) {
        int i = search.indexOf(58);
        Predicate<ResourceLocation> predicate;
        if (i == -1) {
            predicate = resourceLocation -> resourceLocation.getPath().contains(search);
        } else {
            String string = search.substring(0, i).trim();
            String string2 = search.substring(i + 1).trim();
            predicate = resourceLocation -> resourceLocation.getNamespace().contains(string) && resourceLocation.getPath().contains(string2);
        }

        TagCollection<Item> tagCollection = ItemTags.getAllTags();
        tagCollection.getAvailableTags()
            .stream()
            .filter(predicate)
            .forEach(resourceLocation -> this.visibleTags.put(resourceLocation, tagCollection.getTag(resourceLocation)));
    }

    @Override
    protected void renderLabels(PoseStack poseStack, int x, int y) {
        CreativeModeTab creativeModeTab = CreativeModeTab.TABS[selectedTab];
        if (creativeModeTab.showTitle()) {
            RenderSystem.disableBlend();
            this.font.draw(poseStack, creativeModeTab.getDisplayName(), 8.0F, 6.0F, 4210752);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            double d = mouseX - this.leftPos;
            double e = mouseY - this.topPos;

            for (CreativeModeTab creativeModeTab : CreativeModeTab.TABS) {
                if (this.checkTabClicked(creativeModeTab, d, e)) {
                    return true;
                }
            }

            if (selectedTab != CreativeModeTab.TAB_INVENTORY.getId() && this.insideScrollbar(mouseX, mouseY)) {
                this.scrolling = this.canScroll();
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            double d = mouseX - this.leftPos;
            double e = mouseY - this.topPos;
            this.scrolling = false;

            for (CreativeModeTab creativeModeTab : CreativeModeTab.TABS) {
                if (this.checkTabClicked(creativeModeTab, d, e)) {
                    this.selectTab(creativeModeTab);
                    return true;
                }
            }
        }

        return super.mouseReleased(mouseX, mouseY, button);
    }

    /**
     * returns (if you are not on the inventoryTab) and (the flag isn't set) and (you have more than 1 page of items)
     */
    private boolean canScroll() {
        return selectedTab != CreativeModeTab.TAB_INVENTORY.getId() && CreativeModeTab.TABS[selectedTab].canScroll() && this.menu.canScroll();
    }

    /**
     * Sets the current creative tab, restructuring the GUI as needed.
     */
    private void selectTab(CreativeModeTab tab) {
        int i = selectedTab;
        selectedTab = tab.getId();
        this.quickCraftSlots.clear();
        this.menu.items.clear();
        if (tab == CreativeModeTab.TAB_HOTBAR) {
            HotbarManager hotbarManager = this.minecraft.getHotbarManager();

            for (int j = 0; j < 9; j++) {
                Hotbar hotbar = hotbarManager.get(j);
                if (hotbar.isEmpty()) {
                    for (int k = 0; k < 9; k++) {
                        if (k == j) {
                            ItemStack itemStack = new ItemStack(Items.PAPER);
                            itemStack.getOrCreateTagElement("CustomCreativeLock");
                            Component component = this.minecraft.options.keyHotbarSlots[j].getTranslatedKeyMessage();
                            Component component2 = this.minecraft.options.keySaveHotbarActivator.getTranslatedKeyMessage();
                            itemStack.setHoverName(new TranslatableComponent("inventory.hotbarInfo", component2, component));
                            this.menu.items.add(itemStack);
                        } else {
                            this.menu.items.add(ItemStack.EMPTY);
                        }
                    }
                } else {
                    this.menu.items.addAll(hotbar);
                }
            }
        } else if (tab != CreativeModeTab.TAB_SEARCH) {
            tab.fillItemList(this.menu.items);
        }

        if (tab == CreativeModeTab.TAB_INVENTORY) {
            AbstractContainerMenu abstractContainerMenu = this.minecraft.player.inventoryMenu;
            if (this.originalSlots == null) {
                this.originalSlots = ImmutableList.copyOf(this.menu.slots);
            }

            this.menu.slots.clear();

            for (int l = 0; l < abstractContainerMenu.slots.size(); l++) {
                int p;
                int q;
                if (l >= 5 && l < 9) {
                    int m = l - 5;
                    int n = m / 2;
                    int o = m % 2;
                    p = 54 + n * 54;
                    q = 6 + o * 27;
                } else if (l >= 0 && l < 5) {
                    p = -2000;
                    q = -2000;
                } else if (l == 45) {
                    p = 35;
                    q = 20;
                } else {
                    int v = l - 9;
                    int w = v % 9;
                    int x = v / 9;
                    p = 9 + w * 18;
                    if (l >= 36) {
                        q = 112;
                    } else {
                        q = 54 + x * 18;
                    }
                }

                Slot slot = new CreativeModeInventoryScreen.SlotWrapper(abstractContainerMenu.slots.get(l), l, p, q);
                this.menu.slots.add(slot);
            }

            this.destroyItemSlot = new Slot(CONTAINER, 0, 173, 112);
            this.menu.slots.add(this.destroyItemSlot);
        } else if (i == CreativeModeTab.TAB_INVENTORY.getId()) {
            this.menu.slots.clear();
            this.menu.slots.addAll(this.originalSlots);
            this.originalSlots = null;
        }

        if (this.searchBox != null) {
            if (tab == CreativeModeTab.TAB_SEARCH) {
                this.searchBox.setVisible(true);
                this.searchBox.setCanLoseFocus(false);
                this.searchBox.setFocus(true);
                if (i != tab.getId()) {
                    this.searchBox.setValue("");
                }

                this.refreshSearchResults();
            } else {
                this.searchBox.setVisible(false);
                this.searchBox.setCanLoseFocus(true);
                this.searchBox.setFocus(false);
                this.searchBox.setValue("");
            }
        }

        this.scrollOffs = 0.0F;
        this.menu.scrollTo(0.0F);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (!this.canScroll()) {
            return false;
        }

        int i = (this.menu.items.size() + 9 - 1) / 9 - 5;
        this.scrollOffs = (float)(this.scrollOffs - delta / i);
        this.scrollOffs = Mth.clamp(this.scrollOffs, 0.0F, 1.0F);
        this.menu.scrollTo(this.scrollOffs);
        return true;
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        boolean bl = mouseX < guiLeft || mouseY < guiTop || mouseX >= guiLeft + this.imageWidth || mouseY >= guiTop + this.imageHeight;
        this.hasClickedOutside = bl && !this.checkTabClicked(CreativeModeTab.TABS[selectedTab], mouseX, mouseY);
        return this.hasClickedOutside;
    }

    protected boolean insideScrollbar(double mouseX, double mouseY) {
        int i = this.leftPos;
        int j = this.topPos;
        int k = i + 175;
        int l = j + 18;
        int m = k + 14;
        int n = l + 112;
        return mouseX >= k && mouseY >= l && mouseX < m && mouseY < n;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.scrolling) {
            int i = this.topPos + 18;
            int j = i + 112;
            this.scrollOffs = ((float)mouseY - i - 7.5F) / (j - i - 15.0F);
            this.scrollOffs = Mth.clamp(this.scrollOffs, 0.0F, 1.0F);
            this.menu.scrollTo(this.scrollOffs);
            return true;
        } else {
            return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        }
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        super.render(poseStack, mouseX, mouseY, partialTick);

        for (CreativeModeTab creativeModeTab : CreativeModeTab.TABS) {
            if (this.checkTabHovering(poseStack, creativeModeTab, mouseX, mouseY)) {
                break;
            }
        }

        if (this.destroyItemSlot != null
            && selectedTab == CreativeModeTab.TAB_INVENTORY.getId()
            && this.isHovering(this.destroyItemSlot.x, this.destroyItemSlot.y, 16, 16, mouseX, mouseY)) {
            this.renderTooltip(poseStack, TRASH_SLOT_TOOLTIP, mouseX, mouseY);
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        this.renderTooltip(poseStack, mouseX, mouseY);
    }

    @Override
    protected void renderTooltip(PoseStack poseStack, ItemStack itemStack, int mouseX, int mouseY) {
        if (selectedTab == CreativeModeTab.TAB_SEARCH.getId()) {
            List<Component> list = itemStack.getTooltipLines(
                this.minecraft.player, this.minecraft.options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL
            );
            List<Component> list2 = Lists.newArrayList(list);
            Item item = itemStack.getItem();
            CreativeModeTab creativeModeTab = item.getItemCategory();
            if (creativeModeTab == null && itemStack.is(Items.ENCHANTED_BOOK)) {
                Map<Enchantment, Integer> map = EnchantmentHelper.getEnchantments(itemStack);
                if (map.size() == 1) {
                    Enchantment enchantment = map.keySet().iterator().next();

                    for (CreativeModeTab creativeModeTab2 : CreativeModeTab.TABS) {
                        if (creativeModeTab2.hasEnchantmentCategory(enchantment.category)) {
                            creativeModeTab = creativeModeTab2;
                            break;
                        }
                    }
                }
            }

            this.visibleTags.forEach((resourceLocation, tag) -> {
                if (itemStack.is((Tag<Item>)tag)) {
                    list2.add(1, new TextComponent("#" + resourceLocation).withStyle(ChatFormatting.DARK_PURPLE));
                }
            });
            if (creativeModeTab != null) {
                list2.add(1, creativeModeTab.getDisplayName().copy().withStyle(ChatFormatting.BLUE));
            }

            this.renderTooltip(poseStack, list2, itemStack.getTooltipImage(), mouseX, mouseY);
        } else {
            super.renderTooltip(poseStack, itemStack, mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(PoseStack poseStack, float partialTick, int x, int y) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        CreativeModeTab creativeModeTab = CreativeModeTab.TABS[selectedTab];

        for (CreativeModeTab creativeModeTab2 : CreativeModeTab.TABS) {
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderTexture(0, CREATIVE_TABS_LOCATION);
            if (creativeModeTab2.getId() != selectedTab) {
                this.renderTabButton(poseStack, creativeModeTab2);
            }
        }

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, new ResourceLocation("textures/gui/container/creative_inventory/tab_" + creativeModeTab.getBackgroundSuffix()));
        this.blit(poseStack, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        this.searchBox.render(poseStack, x, y, partialTick);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        int i = this.leftPos + 175;
        int j = this.topPos + 18;
        int k = j + 112;
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, CREATIVE_TABS_LOCATION);
        if (creativeModeTab.canScroll()) {
            this.blit(poseStack, i, j + (int)((k - j - 17) * this.scrollOffs), 232 + (this.canScroll() ? 0 : 12), 0, 12, 15);
        }

        this.renderTabButton(poseStack, creativeModeTab);
        if (creativeModeTab == CreativeModeTab.TAB_INVENTORY) {
            InventoryScreen.renderEntityInInventory(
                this.leftPos + 88, this.topPos + 45, 20, this.leftPos + 88 - x, this.topPos + 45 - 30 - y, this.minecraft.player
            );
        }
    }

    protected boolean checkTabClicked(CreativeModeTab creativeModeTab, double relativeMouseX, double relativeMouseY) {
        int i = creativeModeTab.getColumn();
        int j = 28 * i;
        int k = 0;
        if (creativeModeTab.isAlignedRight()) {
            j = this.imageWidth - 28 * (6 - i) + 2;
        } else if (i > 0) {
            j += i;
        }

        if (creativeModeTab.isTopRow()) {
            k -= 32;
        } else {
            k += this.imageHeight;
        }

        return relativeMouseX >= j && relativeMouseX <= j + 28 && relativeMouseY >= k && relativeMouseY <= k + 32;
    }

    protected boolean checkTabHovering(PoseStack poseStack, CreativeModeTab creativeModeTab, int mouseX, int mouseY) {
        int i = creativeModeTab.getColumn();
        int j = 28 * i;
        int k = 0;
        if (creativeModeTab.isAlignedRight()) {
            j = this.imageWidth - 28 * (6 - i) + 2;
        } else if (i > 0) {
            j += i;
        }

        if (creativeModeTab.isTopRow()) {
            k -= 32;
        } else {
            k += this.imageHeight;
        }

        if (this.isHovering(j + 3, k + 3, 23, 27, mouseX, mouseY)) {
            this.renderTooltip(poseStack, creativeModeTab.getDisplayName(), mouseX, mouseY);
            return true;
        } else {
            return false;
        }
    }

    protected void renderTabButton(PoseStack poseStack, CreativeModeTab creativeModeTab) {
        boolean bl = creativeModeTab.getId() == selectedTab;
        boolean bl2 = creativeModeTab.isTopRow();
        int i = creativeModeTab.getColumn();
        int j = i * 28;
        int k = 0;
        int l = this.leftPos + 28 * i;
        int m = this.topPos;
        int n = 32;
        if (bl) {
            k += 32;
        }

        if (creativeModeTab.isAlignedRight()) {
            l = this.leftPos + this.imageWidth - 28 * (6 - i);
        } else if (i > 0) {
            l += i;
        }

        if (bl2) {
            m -= 28;
        } else {
            k += 64;
            m += this.imageHeight - 4;
        }

        this.blit(poseStack, l, m, j, k, 28, 32);
        this.itemRenderer.blitOffset = 100.0F;
        l += 6;
        m += 8 + (bl2 ? 1 : -1);
        ItemStack itemStack = creativeModeTab.getIconItem();
        this.itemRenderer.renderAndDecorateItem(itemStack, l, m);
        this.itemRenderer.renderGuiItemDecorations(this.font, itemStack, l, m);
        this.itemRenderer.blitOffset = 0.0F;
    }

    /**
     * Returns the index of the currently selected tab.
     */
    public int getSelectedTab() {
        return selectedTab;
    }

    public static void handleHotbarLoadOrSave(Minecraft client, int index, boolean load, boolean save) {
        LocalPlayer localPlayer = client.player;
        HotbarManager hotbarManager = client.getHotbarManager();
        Hotbar hotbar = hotbarManager.get(index);
        if (load) {
            for (int i = 0; i < Inventory.getSelectionSize(); i++) {
                ItemStack itemStack = hotbar.get(i).copy();
                localPlayer.getInventory().setItem(i, itemStack);
                client.gameMode.handleCreativeModeItemAdd(itemStack, 36 + i);
            }

            localPlayer.inventoryMenu.broadcastChanges();
        } else if (save) {
            for (int j = 0; j < Inventory.getSelectionSize(); j++) {
                hotbar.set(j, localPlayer.getInventory().getItem(j).copy());
            }

            Component component = client.options.keyHotbarSlots[index].getTranslatedKeyMessage();
            Component component2 = client.options.keyLoadHotbarActivator.getTranslatedKeyMessage();
            client.gui.setOverlayMessage(new TranslatableComponent("inventory.hotbarSaved", component2, component), false);
            hotbarManager.save();
        }
    }

    @Environment(EnvType.CLIENT)
    static class CustomCreativeSlot extends Slot {
        public CustomCreativeSlot(Container container, int i, int j, int k) {
            super(container, i, j, k);
        }

        /**
         * Return whether this slot's stack can be taken from this slot.
         */
        @Override
        public boolean mayPickup(Player player) {
            return super.mayPickup(player) && this.hasItem() ? this.getItem().getTagElement("CustomCreativeLock") == null : !this.hasItem();
        }
    }

    @Environment(EnvType.CLIENT)
    public static class ItemPickerMenu extends AbstractContainerMenu {
        /**
         * The list of items in this container.
         */
        public final NonNullList<ItemStack> items = NonNullList.create();
        private final AbstractContainerMenu inventoryMenu;

        public ItemPickerMenu(Player player) {
            super(null, 0);
            this.inventoryMenu = player.inventoryMenu;
            Inventory inventory = player.getInventory();

            for (int i = 0; i < 5; i++) {
                for (int j = 0; j < 9; j++) {
                    this.addSlot(new CreativeModeInventoryScreen.CustomCreativeSlot(CreativeModeInventoryScreen.CONTAINER, i * 9 + j, 9 + j * 18, 18 + i * 18));
                }
            }

            for (int k = 0; k < 9; k++) {
                this.addSlot(new Slot(inventory, k, 9 + k * 18, 112));
            }

            this.scrollTo(0.0F);
        }

        /**
         * Determines whether supplied player can use this container
         */
        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        /**
         * Updates the gui slot's ItemStacks based on scroll position.
         */
        public void scrollTo(float pos) {
            int i = (this.items.size() + 9 - 1) / 9 - 5;
            int j = (int)(pos * i + 0.5);
            if (j < 0) {
                j = 0;
            }

            for (int k = 0; k < 5; k++) {
                for (int l = 0; l < 9; l++) {
                    int m = l + (k + j) * 9;
                    if (m >= 0 && m < this.items.size()) {
                        CreativeModeInventoryScreen.CONTAINER.setItem(l + k * 9, this.items.get(m));
                    } else {
                        CreativeModeInventoryScreen.CONTAINER.setItem(l + k * 9, ItemStack.EMPTY);
                    }
                }
            }
        }

        public boolean canScroll() {
            return this.items.size() > 45;
        }

        /**
         * Handle when the stack in slot {@code index} is shift-clicked. Normally this moves the stack between the player inventory and the other inventory(s).
         */
        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            if (index >= this.slots.size() - 9 && index < this.slots.size()) {
                Slot slot = this.slots.get(index);
                if (slot != null && slot.hasItem()) {
                    slot.set(ItemStack.EMPTY);
                }
            }

            return ItemStack.EMPTY;
        }

        /**
         * Called to determine if the current slot is valid for the stack merging (double-click) code. The stack passed in is null for the initial slot that was double-clicked.
         */
        @Override
        public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
            return slot.container != CreativeModeInventoryScreen.CONTAINER;
        }

        /**
         * Returns true if the player can "drag-spilt" items into this slot. Returns true by default. Called to check if the slot can be added to a list of Slots to split the held ItemStack across.
         */
        @Override
        public boolean canDragTo(Slot slot) {
            return slot.container != CreativeModeInventoryScreen.CONTAINER;
        }

        @Override
        public ItemStack getCarried() {
            return this.inventoryMenu.getCarried();
        }

        @Override
        public void setCarried(ItemStack stack) {
            this.inventoryMenu.setCarried(stack);
        }
    }

    @Environment(EnvType.CLIENT)
    static class SlotWrapper extends Slot {
        final Slot target;

        public SlotWrapper(Slot slot, int index, int x, int y) {
            super(slot.container, index, x, y);
            this.target = slot;
        }

        @Override
        public void onTake(Player player, ItemStack stack) {
            this.target.onTake(player, stack);
        }

        /**
         * Check if the stack is allowed to be placed in this slot, used for armor slots as well as furnace fuel.
         */
        @Override
        public boolean mayPlace(ItemStack stack) {
            return this.target.mayPlace(stack);
        }

        /**
         * Helper fnct to get the stack in the slot.
         */
        @Override
        public ItemStack getItem() {
            return this.target.getItem();
        }

        /**
         * Returns if this slot contains a stack.
         */
        @Override
        public boolean hasItem() {
            return this.target.hasItem();
        }

        /**
         * Helper method to put a stack in the slot.
         */
        @Override
        public void set(ItemStack stack) {
            this.target.set(stack);
        }

        /**
         * Called when the stack in a Slot changes
         */
        @Override
        public void setChanged() {
            this.target.setChanged();
        }

        /**
         * Returns the maximum stack size for a given slot (usually the same as getInventoryStackLimit(), but 1 in the case of armor slots)
         */
        @Override
        public int getMaxStackSize() {
            return this.target.getMaxStackSize();
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return this.target.getMaxStackSize(stack);
        }

        @Nullable
        @Override
        public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
            return this.target.getNoItemIcon();
        }

        /**
         * Decrease the size of the stack in slot (first int arg) by the amount of the second int arg. Returns the new stack.
         */
        @Override
        public ItemStack remove(int amount) {
            return this.target.remove(amount);
        }

        /**
         * Actualy only call when we want to render the white square effect over the slots. Return always True, except for the armor slot of the Donkey/Mule (we can't interact with the Undead and Skeleton horses)
         */
        @Override
        public boolean isActive() {
            return this.target.isActive();
        }

        /**
         * Return whether this slot's stack can be taken from this slot.
         */
        @Override
        public boolean mayPickup(Player player) {
            return this.target.mayPickup(player);
        }
    }
}

