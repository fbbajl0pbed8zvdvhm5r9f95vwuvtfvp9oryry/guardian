package net.minecraft.client.gui.screens.inventory;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import java.util.Collection;
import java.util.Iterator;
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
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.inventory.Hotbar;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.searchtree.MutableSearchTree;
import net.minecraft.client.searchtree.SearchRegistry;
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
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

@Environment(EnvType.CLIENT)
public class CreativeModeInventoryScreen extends EffectRenderingInventoryScreen<ItemPickerMenu> {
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
    private static int selectedTab;
    private float scrollOffs;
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
        super(new ItemPickerMenu(player), player.getInventory(), TextComponent.EMPTY);
        player.containerMenu = this.menu;
        this.passEvents = true;
        this.imageHeight = 136;
        this.imageWidth = 195;
    }

    public void containerTick() {
        super.containerTick();
        if (!this.minecraft.gameMode.hasInfiniteItems()) {
            this.minecraft.setScreen(new InventoryScreen(this.minecraft.player));
        } else if (this.searchBox != null) {
            this.searchBox.tick();
        }

    }

    protected void slotClicked(@Nullable Slot slot, int i, int j, ClickType clickType) {
        if (this.isCreativeSlot(slot)) {
            this.searchBox.moveCursorToEnd();
            this.searchBox.setHighlightPos(0);
        }

        boolean bl = clickType == ClickType.QUICK_MOVE;
        clickType = i == -999 && clickType == ClickType.PICKUP ? ClickType.THROW : clickType;
        ItemStack itemStack3;
        if (slot == null && selectedTab != CreativeModeTab.TAB_INVENTORY.getId() && clickType != ClickType.QUICK_CRAFT) {
            if (!((ItemPickerMenu)this.menu).getCarried().isEmpty() && this.hasClickedOutside) {
                if (j == 0) {
                    this.minecraft.player.drop(((ItemPickerMenu)this.menu).getCarried(), true);
                    this.minecraft.gameMode.handleCreativeModeItemDrop(((ItemPickerMenu)this.menu).getCarried());
                    ((ItemPickerMenu)this.menu).setCarried(ItemStack.EMPTY);
                }

                if (j == 1) {
                    itemStack3 = ((ItemPickerMenu)this.menu).getCarried().split(1);
                    this.minecraft.player.drop(itemStack3, true);
                    this.minecraft.gameMode.handleCreativeModeItemDrop(itemStack3);
                }
            }
        } else {
            if (slot != null && !slot.mayPickup(this.minecraft.player)) {
                return;
            }

            if (slot == this.destroyItemSlot && bl) {
                for(int k = 0; k < this.minecraft.player.inventoryMenu.getItems().size(); ++k) {
                    this.minecraft.gameMode.handleCreativeModeItemAdd(ItemStack.EMPTY, k);
                }
            } else {
                ItemStack itemStack4;
                if (selectedTab == CreativeModeTab.TAB_INVENTORY.getId()) {
                    if (slot == this.destroyItemSlot) {
                        ((ItemPickerMenu)this.menu).setCarried(ItemStack.EMPTY);
                    } else if (clickType == ClickType.THROW && slot != null && slot.hasItem()) {
                        itemStack3 = slot.remove(j == 0 ? 1 : slot.getItem().getMaxStackSize());
                        itemStack4 = slot.getItem();
                        this.minecraft.player.drop(itemStack3, true);
                        this.minecraft.gameMode.handleCreativeModeItemDrop(itemStack3);
                        this.minecraft.gameMode.handleCreativeModeItemAdd(itemStack4, ((SlotWrapper)slot).target.index);
                    } else if (clickType == ClickType.THROW && !((ItemPickerMenu)this.menu).getCarried().isEmpty()) {
                        this.minecraft.player.drop(((ItemPickerMenu)this.menu).getCarried(), true);
                        this.minecraft.gameMode.handleCreativeModeItemDrop(((ItemPickerMenu)this.menu).getCarried());
                        ((ItemPickerMenu)this.menu).setCarried(ItemStack.EMPTY);
                    } else {
                        this.minecraft.player.inventoryMenu.clicked(slot == null ? i : ((SlotWrapper)slot).target.index, j, clickType, this.minecraft.player);
                        this.minecraft.player.inventoryMenu.broadcastChanges();
                    }
                } else if (clickType != ClickType.QUICK_CRAFT && slot.container == CONTAINER) {
                    itemStack3 = ((ItemPickerMenu)this.menu).getCarried();
                    itemStack4 = slot.getItem();
                    ItemStack itemStack7;
                    if (clickType == ClickType.SWAP) {
                        if (!itemStack4.isEmpty()) {
                            itemStack7 = itemStack4.copy();
                            itemStack7.setCount(itemStack7.getMaxStackSize());
                            this.minecraft.player.getInventory().setItem(j, itemStack7);
                            this.minecraft.player.inventoryMenu.broadcastChanges();
                        }

                        return;
                    }

                    if (clickType == ClickType.CLONE) {
                        if (((ItemPickerMenu)this.menu).getCarried().isEmpty() && slot.hasItem()) {
                            itemStack7 = slot.getItem().copy();
                            itemStack7.setCount(itemStack7.getMaxStackSize());
                            ((ItemPickerMenu)this.menu).setCarried(itemStack7);
                        }

                        return;
                    }

                    if (clickType == ClickType.THROW) {
                        if (!itemStack4.isEmpty()) {
                            itemStack7 = itemStack4.copy();
                            itemStack7.setCount(j == 0 ? 1 : itemStack7.getMaxStackSize());
                            this.minecraft.player.drop(itemStack7, true);
                            this.minecraft.gameMode.handleCreativeModeItemDrop(itemStack7);
                        }

                        return;
                    }

                    if (!itemStack3.isEmpty() && !itemStack4.isEmpty() && itemStack3.sameItem(itemStack4) && ItemStack.tagMatches(itemStack3, itemStack4)) {
                        if (j == 0) {
                            if (bl) {
                                itemStack3.setCount(itemStack3.getMaxStackSize());
                            } else if (itemStack3.getCount() < itemStack3.getMaxStackSize()) {
                                itemStack3.grow(1);
                            }
                        } else {
                            itemStack3.shrink(1);
                        }
                    } else if (!itemStack4.isEmpty() && itemStack3.isEmpty()) {
                        ((ItemPickerMenu)this.menu).setCarried(itemStack4.copy());
                        itemStack3 = ((ItemPickerMenu)this.menu).getCarried();
                        if (bl) {
                            itemStack3.setCount(itemStack3.getMaxStackSize());
                        }
                    } else if (j == 0) {
                        ((ItemPickerMenu)this.menu).setCarried(ItemStack.EMPTY);
                    } else {
                        ((ItemPickerMenu)this.menu).getCarried().shrink(1);
                    }
                } else if (this.menu != null) {
                    itemStack3 = slot == null ? ItemStack.EMPTY : ((ItemPickerMenu)this.menu).getSlot(slot.index).getItem();
                    ((ItemPickerMenu)this.menu).clicked(slot == null ? i : slot.index, j, clickType, this.minecraft.player);
                    if (AbstractContainerMenu.getQuickcraftHeader(j) == 2) {
                        for(int l = 0; l < 9; ++l) {
                            this.minecraft.gameMode.handleCreativeModeItemAdd(((ItemPickerMenu)this.menu).getSlot(45 + l).getItem(), 36 + l);
                        }
                    } else if (slot != null) {
                        itemStack4 = ((ItemPickerMenu)this.menu).getSlot(slot.index).getItem();
                        this.minecraft.gameMode.handleCreativeModeItemAdd(itemStack4, slot.index - ((ItemPickerMenu)this.menu).slots.size() + 9 + 36);
                        int m = 45 + j;
                        if (clickType == ClickType.SWAP) {
                            this.minecraft.gameMode.handleCreativeModeItemAdd(itemStack3, m - ((ItemPickerMenu)this.menu).slots.size() + 9 + 36);
                        } else if (clickType == ClickType.THROW && !itemStack3.isEmpty()) {
                            ItemStack itemStack10 = itemStack3.copy();
                            itemStack10.setCount(j == 0 ? 1 : itemStack10.getMaxStackSize());
                            this.minecraft.player.drop(itemStack10, true);
                            this.minecraft.gameMode.handleCreativeModeItemDrop(itemStack10);
                        }

                        this.minecraft.player.inventoryMenu.broadcastChanges();
                    }
                }
            }
        }

    }

    private boolean isCreativeSlot(@Nullable Slot slot) {
        return slot != null && slot.container == CONTAINER;
    }

    protected void checkEffectRendering() {
        int i = this.leftPos;
        super.checkEffectRendering();
        if (this.searchBox != null && this.leftPos != i) {
            this.searchBox.setX(this.leftPos + 82);
        }

    }

    protected void init() {
        if (this.minecraft.gameMode.hasInfiniteItems()) {
            super.init();
            this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
            Font var10003 = this.font;
            int var10004 = this.leftPos + 82;
            int var10005 = this.topPos + 6;
            Objects.requireNonNull(this.font);
            this.searchBox = new EditBox(var10003, var10004, var10005, 80, 9, new TranslatableComponent("itemGroup.search"));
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

    public void resize(Minecraft minecraft, int i, int j) {
        String string = this.searchBox.getValue();
        this.init(minecraft, i, j);
        this.searchBox.setValue(string);
        if (!this.searchBox.getValue().isEmpty()) {
            this.refreshSearchResults();
        }

    }

    public void removed() {
        super.removed();
        if (this.minecraft.player != null && this.minecraft.player.getInventory() != null) {
            this.minecraft.player.inventoryMenu.removeSlotListener(this.listener);
        }

        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
    }

    public boolean charTyped(char c, int i) {
        if (this.ignoreTextInput) {
            return false;
        } else if (selectedTab != CreativeModeTab.TAB_SEARCH.getId()) {
            return false;
        } else {
            String string = this.searchBox.getValue();
            if (this.searchBox.charTyped(c, i)) {
                if (!Objects.equals(string, this.searchBox.getValue())) {
                    this.refreshSearchResults();
                }

                return true;
            } else {
                return false;
            }
        }
    }

    public boolean keyPressed(int i, int j, int k) {
        this.ignoreTextInput = false;
        if (selectedTab != CreativeModeTab.TAB_SEARCH.getId()) {
            if (this.minecraft.options.keyChat.matches(i, j)) {
                this.ignoreTextInput = true;
                this.selectTab(CreativeModeTab.TAB_SEARCH);
                return true;
            } else {
                return super.keyPressed(i, j, k);
            }
        } else {
            boolean bl = !this.isCreativeSlot(this.hoveredSlot) || this.hoveredSlot.hasItem();
            boolean bl2 = InputConstants.getKey(i, j).getNumericKeyValue().isPresent();
            if (bl && bl2 && this.checkHotbarKeyPressed(i, j)) {
                this.ignoreTextInput = true;
                return true;
            } else {
                String string = this.searchBox.getValue();
                if (this.searchBox.keyPressed(i, j, k)) {
                    if (!Objects.equals(string, this.searchBox.getValue())) {
                        this.refreshSearchResults();
                    }

                    return true;
                } else {
                    return this.searchBox.isFocused() && this.searchBox.isVisible() && i != 256 ? true : super.keyPressed(i, j, k);
                }
            }
        }
    }

    public boolean keyReleased(int i, int j, int k) {
        this.ignoreTextInput = false;
        return super.keyReleased(i, j, k);
    }

    private void refreshSearchResults() {
        ((ItemPickerMenu)this.menu).items.clear();
        this.visibleTags.clear();
        String string = this.searchBox.getValue();
        if (string.isEmpty()) {
            Iterator var2 = Registry.ITEM.iterator();

            while(var2.hasNext()) {
                Item item = (Item)var2.next();
                item.fillItemCategory(CreativeModeTab.TAB_SEARCH, ((ItemPickerMenu)this.menu).items);
            }
        } else {
            MutableSearchTree searchTree2;
            if (string.startsWith("#")) {
                string = string.substring(1);
                searchTree2 = this.minecraft.getSearchTree(SearchRegistry.CREATIVE_TAGS);
                this.updateVisibleTags(string);
            } else {
                searchTree2 = this.minecraft.getSearchTree(SearchRegistry.CREATIVE_NAMES);
            }

            ((ItemPickerMenu)this.menu).items.addAll(searchTree2.search(string.toLowerCase(Locale.ROOT)));
        }

        this.scrollOffs = 0.0F;
        ((ItemPickerMenu)this.menu).scrollTo(0.0F);
    }

    private void updateVisibleTags(String string) {
        int i = string.indexOf(58);
        Predicate predicate2;
        if (i == -1) {
            predicate2 = (resourceLocation) -> {
                return resourceLocation.getPath().contains(string);
            };
        } else {
            String string2 = string.substring(0, i).trim();
            String string3 = string.substring(i + 1).trim();
            predicate2 = (resourceLocation) -> {
                return resourceLocation.getNamespace().contains(string2) && resourceLocation.getPath().contains(string3);
            };
        }

        TagCollection<Item> tagCollection = ItemTags.getAllTags();
        tagCollection.getAvailableTags().stream().filter(predicate2).forEach((resourceLocation) -> {
            this.visibleTags.put(resourceLocation, tagCollection.getTag(resourceLocation));
        });
    }

    protected void renderLabels(PoseStack poseStack, int i, int j) {
        CreativeModeTab creativeModeTab = CreativeModeTab.TABS[selectedTab];
        if (creativeModeTab.showTitle()) {
            RenderSystem.disableBlend();
            this.font.draw(poseStack, creativeModeTab.getDisplayName(), 8.0F, 6.0F, 4210752);
        }

    }

    public boolean mouseClicked(double d, double e, int i) {
        if (i == 0) {
            double f = d - (double)this.leftPos;
            double g = e - (double)this.topPos;
            CreativeModeTab[] var10 = CreativeModeTab.TABS;
            int var11 = var10.length;

            for(int var12 = 0; var12 < var11; ++var12) {
                CreativeModeTab creativeModeTab = var10[var12];
                if (this.checkTabClicked(creativeModeTab, f, g)) {
                    return true;
                }
            }

            if (selectedTab != CreativeModeTab.TAB_INVENTORY.getId() && this.insideScrollbar(d, e)) {
                this.scrolling = this.canScroll();
                return true;
            }
        }

        return super.mouseClicked(d, e, i);
    }

    public boolean mouseReleased(double d, double e, int i) {
        if (i == 0) {
            double f = d - (double)this.leftPos;
            double g = e - (double)this.topPos;
            this.scrolling = false;
            CreativeModeTab[] var10 = CreativeModeTab.TABS;
            int var11 = var10.length;

            for(int var12 = 0; var12 < var11; ++var12) {
                CreativeModeTab creativeModeTab = var10[var12];
                if (this.checkTabClicked(creativeModeTab, f, g)) {
                    this.selectTab(creativeModeTab);
                    return true;
                }
            }
        }

        return super.mouseReleased(d, e, i);
    }

    private boolean canScroll() {
        return selectedTab != CreativeModeTab.TAB_INVENTORY.getId() && CreativeModeTab.TABS[selectedTab].canScroll() && ((ItemPickerMenu)this.menu).canScroll();
    }

    private void selectTab(CreativeModeTab creativeModeTab) {
        int i = selectedTab;
        selectedTab = creativeModeTab.getId();
        this.quickCraftSlots.clear();
        ((ItemPickerMenu)this.menu).items.clear();
        int l;
        int ab;
        if (creativeModeTab == CreativeModeTab.TAB_HOTBAR) {
            HotbarManager hotbarManager = this.minecraft.getHotbarManager();

            for(l = 0; l < 9; ++l) {
                Hotbar hotbar = hotbarManager.get(l);
                if (hotbar.isEmpty()) {
                    for(ab = 0; ab < 9; ++ab) {
                        if (ab == l) {
                            ItemStack itemStack = new ItemStack(Items.PAPER);
                            itemStack.getOrCreateTagElement("CustomCreativeLock");
                            Component component = this.minecraft.options.keyHotbarSlots[l].getTranslatedKeyMessage();
                            Component component2 = this.minecraft.options.keySaveHotbarActivator.getTranslatedKeyMessage();
                            itemStack.setHoverName(new TranslatableComponent("inventory.hotbarInfo", new Object[]{component2, component}));
                            ((ItemPickerMenu)this.menu).items.add(itemStack);
                        } else {
                            ((ItemPickerMenu)this.menu).items.add(ItemStack.EMPTY);
                        }
                    }
                } else {
                    ((ItemPickerMenu)this.menu).items.addAll(hotbar);
                }
            }
        } else if (creativeModeTab != CreativeModeTab.TAB_SEARCH) {
            creativeModeTab.fillItemList(((ItemPickerMenu)this.menu).items);
        }

        if (creativeModeTab == CreativeModeTab.TAB_INVENTORY) {
            AbstractContainerMenu abstractContainerMenu = this.minecraft.player.inventoryMenu;
            if (this.originalSlots == null) {
                this.originalSlots = ImmutableList.copyOf((Collection)((ItemPickerMenu)this.menu).slots);
            }

            ((ItemPickerMenu)this.menu).slots.clear();

            for(l = 0; l < abstractContainerMenu.slots.size(); ++l) {
                int t;
                int v;
                int w;
                int x;
                if (l >= 5 && l < 9) {
                    v = l - 5;
                    w = v / 2;
                    x = v % 2;
                    t = 54 + w * 54;
                    ab = 6 + x * 27;
                } else if (l >= 0 && l < 5) {
                    t = -2000;
                    ab = -2000;
                } else if (l == 45) {
                    t = 35;
                    ab = 20;
                } else {
                    v = l - 9;
                    w = v % 9;
                    x = v / 9;
                    t = 9 + w * 18;
                    if (l >= 36) {
                        ab = 112;
                    } else {
                        ab = 54 + x * 18;
                    }
                }

                Slot slot = new SlotWrapper((Slot)abstractContainerMenu.slots.get(l), l, t, ab);
                ((ItemPickerMenu)this.menu).slots.add(slot);
            }

            this.destroyItemSlot = new Slot(CONTAINER, 0, 173, 112);
            ((ItemPickerMenu)this.menu).slots.add(this.destroyItemSlot);
        } else if (i == CreativeModeTab.TAB_INVENTORY.getId()) {
            ((ItemPickerMenu)this.menu).slots.clear();
            ((ItemPickerMenu)this.menu).slots.addAll(this.originalSlots);
            this.originalSlots = null;
        }

        if (this.searchBox != null) {
            if (creativeModeTab == CreativeModeTab.TAB_SEARCH) {
                this.searchBox.setVisible(true);
                this.searchBox.setCanLoseFocus(false);
                this.searchBox.setFocus(true);
                if (i != creativeModeTab.getId()) {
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
        ((ItemPickerMenu)this.menu).scrollTo(0.0F);
    }

    public boolean mouseScrolled(double d, double e, double f) {
        if (!this.canScroll()) {
            return false;
        } else {
            int i = (((ItemPickerMenu)this.menu).items.size() + 9 - 1) / 9 - 5;
            this.scrollOffs = (float)((double)this.scrollOffs - f / (double)i);
            this.scrollOffs = Mth.clamp(this.scrollOffs, 0.0F, 1.0F);
            ((ItemPickerMenu)this.menu).scrollTo(this.scrollOffs);
            return true;
        }
    }

    protected boolean hasClickedOutside(double d, double e, int i, int j, int k) {
        boolean bl = d < (double)i || e < (double)j || d >= (double)(i + this.imageWidth) || e >= (double)(j + this.imageHeight);
        this.hasClickedOutside = bl && !this.checkTabClicked(CreativeModeTab.TABS[selectedTab], d, e);
        return this.hasClickedOutside;
    }

    protected boolean insideScrollbar(double d, double e) {
        int i = this.leftPos;
        int j = this.topPos;
        int k = i + 175;
        int l = j + 18;
        int m = k + 14;
        int n = l + 112;
        return d >= (double)k && e >= (double)l && d < (double)m && e < (double)n;
    }

    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        if (this.scrolling) {
            int j = this.topPos + 18;
            int k = j + 112;
            this.scrollOffs = ((float)e - (float)j - 7.5F) / ((float)(k - j) - 15.0F);
            this.scrollOffs = Mth.clamp(this.scrollOffs, 0.0F, 1.0F);
            ((ItemPickerMenu)this.menu).scrollTo(this.scrollOffs);
            return true;
        } else {
            return super.mouseDragged(d, e, i, f, g);
        }
    }

    public void render(PoseStack poseStack, int i, int j, float f) {
        this.renderBackground(poseStack);
        super.render(poseStack, i, j, f);
        CreativeModeTab[] var5 = CreativeModeTab.TABS;
        int var6 = var5.length;

        for(int var7 = 0; var7 < var6; ++var7) {
            CreativeModeTab creativeModeTab = var5[var7];
            if (this.checkTabHovering(poseStack, creativeModeTab, i, j)) {
                break;
            }
        }

        if (this.destroyItemSlot != null && selectedTab == CreativeModeTab.TAB_INVENTORY.getId() && this.isHovering(this.destroyItemSlot.x, this.destroyItemSlot.y, 16, 16, (double)i, (double)j)) {
            this.renderTooltip(poseStack, TRASH_SLOT_TOOLTIP, i, j);
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        this.renderTooltip(poseStack, i, j);
    }

    protected void renderTooltip(PoseStack poseStack, ItemStack itemStack, int i, int j) {
        if (selectedTab == CreativeModeTab.TAB_SEARCH.getId()) {
            List<Component> list = itemStack.getTooltipLines(this.minecraft.player, this.minecraft.options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL);
            List<Component> list2 = Lists.newArrayList((Iterable)list);
            Item item = itemStack.getItem();
            CreativeModeTab creativeModeTab = item.getItemCategory();
            if (creativeModeTab == null && itemStack.is(Items.ENCHANTED_BOOK)) {
                Map<Enchantment, Integer> map = EnchantmentHelper.getEnchantments(itemStack);
                if (map.size() == 1) {
                    Enchantment enchantment = (Enchantment)map.keySet().iterator().next();
                    CreativeModeTab[] var11 = CreativeModeTab.TABS;
                    int var12 = var11.length;

                    for(int var13 = 0; var13 < var12; ++var13) {
                        CreativeModeTab creativeModeTab2 = var11[var13];
                        if (creativeModeTab2.hasEnchantmentCategory(enchantment.category)) {
                            creativeModeTab = creativeModeTab2;
                            break;
                        }
                    }
                }
            }

            this.visibleTags.forEach((resourceLocation, tag) -> {
                if (itemStack.is(tag)) {
                    list2.add(1, (new TextComponent("#" + resourceLocation)).withStyle(ChatFormatting.DARK_PURPLE));
                }

            });
            if (creativeModeTab != null) {
                list2.add(1, creativeModeTab.getDisplayName().copy().withStyle(ChatFormatting.BLUE));
            }

            this.renderTooltip(poseStack, list2, itemStack.getTooltipImage(), i, j);
        } else {
            super.renderTooltip(poseStack, itemStack, i, j);
        }

    }

    protected void renderBg(PoseStack poseStack, float f, int i, int j) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        CreativeModeTab creativeModeTab = CreativeModeTab.TABS[selectedTab];
        CreativeModeTab[] var6 = CreativeModeTab.TABS;
        int l = var6.length;

        int m;
        for(m = 0; m < l; ++m) {
            CreativeModeTab creativeModeTab2 = var6[m];
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderTexture(0, CREATIVE_TABS_LOCATION);
            if (creativeModeTab2.getId() != selectedTab) {
                this.renderTabButton(poseStack, creativeModeTab2);
            }
        }

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, new ResourceLocation("textures/gui/container/creative_inventory/tab_" + creativeModeTab.getBackgroundSuffix()));
        this.blit(poseStack, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        this.searchBox.render(poseStack, i, j, f);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        int k = this.leftPos + 175;
        l = this.topPos + 18;
        m = l + 112;
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, CREATIVE_TABS_LOCATION);
        if (creativeModeTab.canScroll()) {
            this.blit(poseStack, k, l + (int)((float)(m - l - 17) * this.scrollOffs), 232 + (this.canScroll() ? 0 : 12), 0, 12, 15);
        }

        this.renderTabButton(poseStack, creativeModeTab);
        if (creativeModeTab == CreativeModeTab.TAB_INVENTORY) {
            InventoryScreen.renderEntityInInventory(this.leftPos + 88, this.topPos + 45, 20, (float)(this.leftPos + 88 - i), (float)(this.topPos + 45 - 30 - j), this.minecraft.player);
        }

    }

    protected boolean checkTabClicked(CreativeModeTab creativeModeTab, double d, double e) {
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

        return d >= (double)j && d <= (double)(j + 28) && e >= (double)k && e <= (double)(k + 32);
    }

    protected boolean checkTabHovering(PoseStack poseStack, CreativeModeTab creativeModeTab, int i, int j) {
        int k = creativeModeTab.getColumn();
        int l = 28 * k;
        int m = 0;
        if (creativeModeTab.isAlignedRight()) {
            l = this.imageWidth - 28 * (6 - k) + 2;
        } else if (k > 0) {
            l += k;
        }

        if (creativeModeTab.isTopRow()) {
            m -= 32;
        } else {
            m += this.imageHeight;
        }

        if (this.isHovering(l + 3, m + 3, 23, 27, (double)i, (double)j)) {
            this.renderTooltip(poseStack, creativeModeTab.getDisplayName(), i, j);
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
        int n = true;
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

    public int getSelectedTab() {
        return selectedTab;
    }

    public static void handleHotbarLoadOrSave(Minecraft minecraft, int i, boolean bl, boolean bl2) {
        LocalPlayer localPlayer = minecraft.player;
        HotbarManager hotbarManager = minecraft.getHotbarManager();
        Hotbar hotbar = hotbarManager.get(i);
        int k;
        if (bl) {
            for(k = 0; k < Inventory.getSelectionSize(); ++k) {
                ItemStack itemStack = ((ItemStack)hotbar.get(k)).copy();
                localPlayer.getInventory().setItem(k, itemStack);
                minecraft.gameMode.handleCreativeModeItemAdd(itemStack, 36 + k);
            }

            localPlayer.inventoryMenu.broadcastChanges();
        } else if (bl2) {
            for(k = 0; k < Inventory.getSelectionSize(); ++k) {
                hotbar.set(k, localPlayer.getInventory().getItem(k).copy());
            }

            Component component = minecraft.options.keyHotbarSlots[i].getTranslatedKeyMessage();
            Component component2 = minecraft.options.keyLoadHotbarActivator.getTranslatedKeyMessage();
            minecraft.gui.setOverlayMessage(new TranslatableComponent("inventory.hotbarSaved", new Object[]{component2, component}), false);
            hotbarManager.save();
        }

    }

    static {
        selectedTab = CreativeModeTab.TAB_BUILDING_BLOCKS.getId();
    }

    @Environment(EnvType.CLIENT)
    public static class ItemPickerMenu extends AbstractContainerMenu {
        public final NonNullList<ItemStack> items = NonNullList.create();
        private final AbstractContainerMenu inventoryMenu;

        public ItemPickerMenu(Player player) {
            super((MenuType)null, 0);
            this.inventoryMenu = player.inventoryMenu;
            Inventory inventory = player.getInventory();

            int k;
            for(k = 0; k < 5; ++k) {
                for(int j = 0; j < 9; ++j) {
                    this.addSlot(new CustomCreativeSlot(CreativeModeInventoryScreen.CONTAINER, k * 9 + j, 9 + j * 18, 18 + k * 18));
                }
            }

            for(k = 0; k < 9; ++k) {
                this.addSlot(new Slot(inventory, k, 9 + k * 18, 112));
            }

            this.scrollTo(0.0F);
        }

        public boolean stillValid(Player player) {
            return true;
        }

        public void scrollTo(float f) {
            int i = (this.items.size() + 9 - 1) / 9 - 5;
            int j = (int)((double)(f * (float)i) + 0.5);
            if (j < 0) {
                j = 0;
            }

            for(int k = 0; k < 5; ++k) {
                for(int l = 0; l < 9; ++l) {
                    int m = l + (k + j) * 9;
                    if (m >= 0 && m < this.items.size()) {
                        CreativeModeInventoryScreen.CONTAINER.setItem(l + k * 9, (ItemStack)this.items.get(m));
                    } else {
                        CreativeModeInventoryScreen.CONTAINER.setItem(l + k * 9, ItemStack.EMPTY);
                    }
                }
            }

        }

        public boolean canScroll() {
            return this.items.size() > 45;
        }

        public ItemStack quickMoveStack(Player player, int i) {
            if (i >= this.slots.size() - 9 && i < this.slots.size()) {
                Slot slot = (Slot)this.slots.get(i);
                if (slot != null && slot.hasItem()) {
                    slot.set(ItemStack.EMPTY);
                }
            }

            return ItemStack.EMPTY;
        }

        public boolean canTakeItemForPickAll(ItemStack itemStack, Slot slot) {
            return slot.container != CreativeModeInventoryScreen.CONTAINER;
        }

        public boolean canDragTo(Slot slot) {
            return slot.container != CreativeModeInventoryScreen.CONTAINER;
        }

        public ItemStack getCarried() {
            return this.inventoryMenu.getCarried();
        }

        public void setCarried(ItemStack itemStack) {
            this.inventoryMenu.setCarried(itemStack);
        }
    }

    @Environment(EnvType.CLIENT)
    private static class SlotWrapper extends Slot {
        final Slot target;

        public SlotWrapper(Slot slot, int i, int j, int k) {
            super(slot.container, i, j, k);
            this.target = slot;
        }

        public void onTake(Player player, ItemStack itemStack) {
            this.target.onTake(player, itemStack);
        }

        public boolean mayPlace(ItemStack itemStack) {
            return this.target.mayPlace(itemStack);
        }

        public ItemStack getItem() {
            return this.target.getItem();
        }

        public boolean hasItem() {
            return this.target.hasItem();
        }

        public void set(ItemStack itemStack) {
            this.target.set(itemStack);
        }

        public void setChanged() {
            this.target.setChanged();
        }

        public int getMaxStackSize() {
            return this.target.getMaxStackSize();
        }

        public int getMaxStackSize(ItemStack itemStack) {
            return this.target.getMaxStackSize(itemStack);
        }

        @Nullable
        public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
            return this.target.getNoItemIcon();
        }

        public ItemStack remove(int i) {
            return this.target.remove(i);
        }

        public boolean isActive() {
            return this.target.isActive();
        }

        public boolean mayPickup(Player player) {
            return this.target.mayPickup(player);
        }
    }

    @Environment(EnvType.CLIENT)
    private static class CustomCreativeSlot extends Slot {
        public CustomCreativeSlot(Container container, int i, int j, int k) {
            super(container, i, j, k);
        }

        public boolean mayPickup(Player player) {
            if (super.mayPickup(player) && this.hasItem()) {
                return this.getItem().getTagElement("CustomCreativeLock") == null;
            } else {
                return !this.hasItem();
            }
        }
    }
}

