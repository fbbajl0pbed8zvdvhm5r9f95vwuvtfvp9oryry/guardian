package net.minecraft.client.gui.screen.inventory.menu;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
public class CreativeInventoryScreen extends PlayerInventoryScreen {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/creative_inventory/tabs.png");
    private static SimpleInventory INVENTORY = new SimpleInventory("tmp", true, 45);
    private static int selectedTab = CreativeModeTab.BUILDING_BLOCKS.getId();
    private float scrollPosition;
    private boolean hasScrollBar;
    private boolean isMouseButtonDown;
    private TextFieldWidget searchField;
    private List slots;
    private InventorySlot slot;
    private boolean scrolling;
    private CreativeInventoryListener listener;

    public CreativeInventoryScreen(PlayerEntity var1) {
        super(new CreativeInventoryScreen__CreativePlayerMenu(var1));
        var1.menu = this.menu;
        this.passEvents = true;
        this.backgroundHeight = 136;
        this.backgroundWidth = 195;
    }

    @Override
    public void tick() {
        if (!this.minecraft.interactionManager.hasCreativeInventory()) {
            this.minecraft.openScreen(new SurvivalInventoryScreen(this.minecraft.player));
        }

        this.checkStatusEffects();
    }

    @Override
    protected void clickSlot(InventorySlot var1, int var2, int var3, int var4) {
        this.scrolling = true;
        boolean var5 = var4 == 1;
        var4 = var2 == -999 && var4 == 0 ? 4 : var4;
        if (var1 == null && selectedTab != CreativeModeTab.INVENTORY.getId() && var4 != 5) {
            PlayerInventory var15 = this.minecraft.player.inventory;
            if (var15.getCursorItem() != null) {
                if (var3 == 0) {
                    this.minecraft.player.dropItem(var15.getCursorItem(), true);
                    this.minecraft.interactionManager.dropItemFromCreativeMenu(var15.getCursorItem());
                    var15.setCursorItem(null);
                }

                if (var3 == 1) {
                    ItemStack var17 = var15.getCursorItem().split(1);
                    this.minecraft.player.dropItem(var17, true);
                    this.minecraft.interactionManager.dropItemFromCreativeMenu(var17);
                    if (var15.getCursorItem().size == 0) {
                        var15.setCursorItem(null);
                    }
                }
            }
        } else if (var1 == this.slot && var5) {
            for (int var14 = 0; var14 < this.minecraft.player.playerMenu.getItems().size(); var14++) {
                this.minecraft.interactionManager.addItemToCreativeMenu(null, var14);
            }
        } else if (selectedTab == CreativeModeTab.INVENTORY.getId()) {
            if (var1 == this.slot) {
                this.minecraft.player.inventory.setCursorItem(null);
            } else if (var4 == 4 && var1 != null && var1.hasItem()) {
                ItemStack var6 = var1.removeItem(var3 == 0 ? 1 : var1.getItem().getMaxSize());
                this.minecraft.player.dropItem(var6, true);
                this.minecraft.interactionManager.dropItemFromCreativeMenu(var6);
            } else if (var4 == 4 && this.minecraft.player.inventory.getCursorItem() != null) {
                this.minecraft.player.dropItem(this.minecraft.player.inventory.getCursorItem(), true);
                this.minecraft.interactionManager.dropItemFromCreativeMenu(this.minecraft.player.inventory.getCursorItem());
                this.minecraft.player.inventory.setCursorItem(null);
            } else {
                this.minecraft
                    .player
                    .playerMenu
                    .onClickSlot(
                        var1 == null
                            ? var2
                            : CreativeInventoryScreen__CreativeInventorySlot.m_09131778((CreativeInventoryScreen__CreativeInventorySlot)var1).index,
                        var3,
                        var4,
                        this.minecraft.player
                    );
                this.minecraft.player.playerMenu.updateListeners();
            }
        } else if (var4 != 5 && var1.inventory == INVENTORY) {
            PlayerInventory var13 = this.minecraft.player.inventory;
            ItemStack var7 = var13.getCursorItem();
            ItemStack var8 = var1.getItem();
            if (var4 == 2) {
                if (var8 != null && var3 >= 0 && var3 < 9) {
                    ItemStack var19 = var8.copy();
                    var19.size = var19.getMaxSize();
                    this.minecraft.player.inventory.setItem(var3, var19);
                    this.minecraft.player.playerMenu.updateListeners();
                }

                return;
            }

            if (var4 == 3) {
                if (var13.getCursorItem() == null && var1.hasItem()) {
                    ItemStack var18 = var1.getItem().copy();
                    var18.size = var18.getMaxSize();
                    var13.setCursorItem(var18);
                }

                return;
            }

            if (var4 == 4) {
                if (var8 != null) {
                    ItemStack var9 = var8.copy();
                    var9.size = var3 == 0 ? 1 : var9.getMaxSize();
                    this.minecraft.player.dropItem(var9, true);
                    this.minecraft.interactionManager.dropItemFromCreativeMenu(var9);
                }

                return;
            }

            if (var7 != null && var8 != null && var7.matchesItem(var8)) {
                if (var3 == 0) {
                    if (var5) {
                        var7.size = var7.getMaxSize();
                    } else if (var7.size < var7.getMaxSize()) {
                        var7.size++;
                    }
                } else if (var7.size <= 1) {
                    var13.setCursorItem(null);
                } else {
                    var7.size--;
                }
            } else if (var8 != null && var7 == null) {
                var13.setCursorItem(ItemStack.copyOf(var8));
                var7 = var13.getCursorItem();
                if (var5) {
                    var7.size = var7.getMaxSize();
                }
            } else {
                var13.setCursorItem(null);
            }
        } else {
            this.menu.onClickSlot(var1 == null ? var2 : var1.index, var3, var4, this.minecraft.player);
            if (InventoryMenu.unpackClickDragStage(var3) == 2) {
                for (int var11 = 0; var11 < 9; var11++) {
                    this.minecraft.interactionManager.addItemToCreativeMenu(this.menu.getSlot(45 + var11).getItem(), 36 + var11);
                }
            } else if (var1 != null) {
                ItemStack var12 = this.menu.getSlot(var1.index).getItem();
                this.minecraft.interactionManager.addItemToCreativeMenu(var12, var1.index - this.menu.slots.size() + 9 + 36);
            }
        }
    }

    @Override
    protected void checkStatusEffects() {
        int var1 = this.x;
        super.checkStatusEffects();
        if (this.searchField != null && this.x != var1) {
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
            int var1 = selectedTab;
            selectedTab = -1;
            this.setSelectedTab(CreativeModeTab.ALL[var1]);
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
    protected void keyPressed(char var1, int var2) {
        if (selectedTab != CreativeModeTab.SEARCH.getId()) {
            if (GameOptions.isPressed(this.minecraft.options.chatKey)) {
                this.setSelectedTab(CreativeModeTab.SEARCH);
            } else {
                super.keyPressed(var1, var2);
            }
        } else {
            if (this.scrolling) {
                this.scrolling = false;
                this.searchField.setText("");
            }

            if (!this.moveHoveredSlotToHotbar(var2)) {
                if (this.searchField.keyPressed(var1, var2)) {
                    this.search();
                } else {
                    super.keyPressed(var1, var2);
                }
            }
        }
    }

    private void search() {
        CreativeInventoryScreen__CreativePlayerMenu var1 = (CreativeInventoryScreen__CreativePlayerMenu)this.menu;
        var1.items.clear();

        for (Item var3 : Item.REGISTRY) {
            if (var3 != null && var3.getCreativeModeTab() != null) {
                var3.addToCreativeMenu(var3, null, var1.items);
            }
        }

        for (Enchantment var5 : Enchantment.ALL) {
            if (var5 != null && var5.category != null) {
                Items.ENCHANTED_BOOK.addToCreativeMenu(var5, var1.items);
            }
        }

        Iterator var9 = var1.items.iterator();
        String var11 = this.searchField.getText().toLowerCase();

        while (var9.hasNext()) {
            ItemStack var12 = (ItemStack)var9.next();
            boolean var13 = false;

            for (String var7 : var12.getTooltip(this.minecraft.player, this.minecraft.options.advancedItemTooltips)) {
                if (Formatting.strip(var7).toLowerCase().contains(var11)) {
                    var13 = true;
                    break;
                }
            }

            if (!var13) {
                var9.remove();
            }
        }

        this.scrollPosition = 0.0F;
        var1.scrollItems(0.0F);
    }

    @Override
    protected void renderLabels(int var1, int var2) {
        CreativeModeTab var3 = CreativeModeTab.ALL[selectedTab];
        if (var3.hasTooltips()) {
            GlStateManager.disableBlend();
            this.textRenderer.draw(I18n.translate(var3.getDisplayName()), 8, 6, 4210752);
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        if (var3 == 0) {
            int var4 = var1 - this.x;
            int var5 = var2 - this.y;

            for (CreativeModeTab var9 : CreativeModeTab.ALL) {
                if (this.isInRow(var9, var4, var5)) {
                    return;
                }
            }
        }

        super.mouseClicked(var1, var2, var3);
    }

    @Override
    protected void mouseReleased(int var1, int var2, int var3) {
        if (var3 == 0) {
            int var4 = var1 - this.x;
            int var5 = var2 - this.y;

            for (CreativeModeTab var9 : CreativeModeTab.ALL) {
                if (this.isInRow(var9, var4, var5)) {
                    this.setSelectedTab(var9);
                    return;
                }
            }
        }

        super.mouseReleased(var1, var2, var3);
    }

    private boolean hasScrollbar() {
        return selectedTab != CreativeModeTab.INVENTORY.getId()
            && CreativeModeTab.ALL[selectedTab].hasScrollbar()
            && ((CreativeInventoryScreen__CreativePlayerMenu)this.menu).isMaxTabsReached();
    }

    private void setSelectedTab(CreativeModeTab var1) {
        int var2 = selectedTab;
        selectedTab = var1.getId();
        CreativeInventoryScreen__CreativePlayerMenu var3 = (CreativeInventoryScreen__CreativePlayerMenu)this.menu;
        this.draggedInvSlots.clear();
        var3.items.clear();
        var1.addItems(var3.items);
        if (var1 == CreativeModeTab.INVENTORY) {
            InventoryMenu var4 = this.minecraft.player.playerMenu;
            if (this.slots == null) {
                this.slots = var3.slots;
            }

            var3.slots = Lists.newArrayList();

            for (int var5 = 0; var5 < var4.slots.size(); var5++) {
                CreativeInventoryScreen__CreativeInventorySlot var6 = new CreativeInventoryScreen__CreativeInventorySlot(
                    this, (InventorySlot)var4.slots.get(var5), var5
                );
                var3.slots.add(var6);
                if (var5 >= 5 && var5 < 9) {
                    int var10 = var5 - 5;
                    int var11 = var10 / 2;
                    int var12 = var10 % 2;
                    var6.x = 9 + var11 * 54;
                    var6.y = 6 + var12 * 27;
                } else if (var5 >= 0 && var5 < 5) {
                    var6.y = -2000;
                    var6.x = -2000;
                } else if (var5 < var4.slots.size()) {
                    int var7 = var5 - 9;
                    int var8 = var7 % 9;
                    int var9 = var7 / 9;
                    var6.x = 9 + var8 * 18;
                    if (var5 >= 36) {
                        var6.y = 112;
                    } else {
                        var6.y = 54 + var9 * 18;
                    }
                }
            }

            this.slot = new InventorySlot(INVENTORY, 0, 173, 112);
            var3.slots.add(this.slot);
        } else if (var2 == CreativeModeTab.INVENTORY.getId()) {
            var3.slots = this.slots;
            this.slots = null;
        }

        if (this.searchField != null) {
            if (var1 == CreativeModeTab.SEARCH) {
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
        var3.scrollItems(0.0F);
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        int var1 = Mouse.getEventDWheel();
        if (var1 != 0 && this.hasScrollbar()) {
            int var2 = ((CreativeInventoryScreen__CreativePlayerMenu)this.menu).items.size() / 9 - 5;
            if (var1 > 0) {
                var1 = 1;
            }

            if (var1 < 0) {
                var1 = -1;
            }

            this.scrollPosition = (float)(this.scrollPosition - (double)var1 / var2);
            this.scrollPosition = MathHelper.clamp(this.scrollPosition, 0.0F, 1.0F);
            ((CreativeInventoryScreen__CreativePlayerMenu)this.menu).scrollItems(this.scrollPosition);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        boolean var4 = Mouse.isButtonDown(0);
        int var5 = this.x;
        int var6 = this.y;
        int var7 = var5 + 175;
        int var8 = var6 + 18;
        int var9 = var7 + 14;
        int var10 = var8 + 112;
        if (!this.isMouseButtonDown && var4 && var1 >= var7 && var2 >= var8 && var1 < var9 && var2 < var10) {
            this.hasScrollBar = this.hasScrollbar();
        }

        if (!var4) {
            this.hasScrollBar = false;
        }

        this.isMouseButtonDown = var4;
        if (this.hasScrollBar) {
            this.scrollPosition = (var2 - var8 - 7.5F) / (var10 - var8 - 15.0F);
            this.scrollPosition = MathHelper.clamp(this.scrollPosition, 0.0F, 1.0F);
            ((CreativeInventoryScreen__CreativePlayerMenu)this.menu).scrollItems(this.scrollPosition);
        }

        super.render(var1, var2, var3);

        for (CreativeModeTab var14 : CreativeModeTab.ALL) {
            if (this.renderTabTooltipIfHovered(var14, var1, var2)) {
                break;
            }
        }

        if (this.slot != null && selectedTab == CreativeModeTab.INVENTORY.getId() && this.isMouseInRegion(this.slot.x, this.slot.y, 16, 16, var1, var2)) {
            this.renderTooltip(I18n.translate("inventory.binSlot"), var1, var2);
        }

        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableLighting();
    }

    @Override
    protected void renderTooltip(ItemStack var1, int var2, int var3) {
        if (selectedTab == CreativeModeTab.SEARCH.getId()) {
            List var4 = var1.getTooltip(this.minecraft.player, this.minecraft.options.advancedItemTooltips);
            CreativeModeTab var5 = var1.getItem().getCreativeModeTab();
            if (var5 == null && var1.getItem() == Items.ENCHANTED_BOOK) {
                Map var6 = EnchantmentHelper.getEnchantments(var1);
                if (var6.size() == 1) {
                    Enchantment var7 = Enchantment.byId((Integer)var6.keySet().iterator().next());

                    for (CreativeModeTab var11 : CreativeModeTab.ALL) {
                        if (var11.hasEchantmentCategory(var7.category)) {
                            var5 = var11;
                            break;
                        }
                    }
                }
            }

            if (var5 != null) {
                var4.add(1, "" + Formatting.BOLD + Formatting.BLUE + I18n.translate(var5.getDisplayName()));
            }

            for (int var12 = 0; var12 < var4.size(); var12++) {
                if (var12 == 0) {
                    var4.set(var12, var1.getRarity().formatting + (String)var4.get(var12));
                } else {
                    var4.set(var12, Formatting.GRAY + (String)var4.get(var12));
                }
            }

            this.renderTooltip(var4, var2, var3);
        } else {
            super.renderTooltip(var1, var2, var3);
        }
    }

    @Override
    protected void renderMenuBackground(float var1, int var2, int var3) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        Lighting.turnOnGui();
        CreativeModeTab var4 = CreativeModeTab.ALL[selectedTab];

        for (CreativeModeTab var8 : CreativeModeTab.ALL) {
            this.minecraft.getTextureManager().bind(MENU_LOCATION);
            if (var8.getId() != selectedTab) {
                this.renderTabIcon(var8);
            }
        }

        this.minecraft.getTextureManager().bind(new Identifier("textures/gui/container/creative_inventory/tab_" + var4.getTexture()));
        this.drawTexture(this.x, this.y, 0, 0, this.backgroundWidth, this.backgroundHeight);
        this.searchField.render();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        int var9 = this.x + 175;
        int var10 = this.y + 18;
        int var11 = var10 + 112;
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        if (var4.hasScrollbar()) {
            this.drawTexture(var9, var10 + (int)((var11 - var10 - 17) * this.scrollPosition), 232 + (this.hasScrollbar() ? 0 : 12), 0, 12, 15);
        }

        this.renderTabIcon(var4);
        if (var4 == CreativeModeTab.INVENTORY) {
            SurvivalInventoryScreen.renderEntity(this.x + 43, this.y + 45, 20, this.x + 43 - var2, this.y + 45 - 30 - var3, this.minecraft.player);
        }
    }

    protected boolean isInRow(CreativeModeTab var1, int var2, int var3) {
        int var4 = var1.getColumn();
        int var5 = 28 * var4;
        int var6 = 0;
        if (var4 == 5) {
            var5 = this.backgroundWidth - 28 + 2;
        } else if (var4 > 0) {
            var5 += var4;
        }

        if (var1.isTopRow()) {
            var6 -= 32;
        } else {
            var6 += this.backgroundHeight;
        }

        return var2 >= var5 && var2 <= var5 + 28 && var3 >= var6 && var3 <= var6 + 32;
    }

    protected boolean renderTabTooltipIfHovered(CreativeModeTab var1, int var2, int var3) {
        int var4 = var1.getColumn();
        int var5 = 28 * var4;
        int var6 = 0;
        if (var4 == 5) {
            var5 = this.backgroundWidth - 28 + 2;
        } else if (var4 > 0) {
            var5 += var4;
        }

        if (var1.isTopRow()) {
            var6 -= 32;
        } else {
            var6 += this.backgroundHeight;
        }

        if (this.isMouseInRegion(var5 + 3, var6 + 3, 23, 27, var2, var3)) {
            this.renderTooltip(I18n.translate(var1.getDisplayName()), var2, var3);
            return true;
        } else {
            return false;
        }
    }

    protected void renderTabIcon(CreativeModeTab var1) {
        boolean var2 = var1.getId() == selectedTab;
        boolean var3 = var1.isTopRow();
        int var4 = var1.getColumn();
        int var5 = var4 * 28;
        byte var6 = 0;
        int var7 = this.x + 28 * var4;
        int var8 = this.y;
        byte var9 = 32;
        if (var2) {
            var6 += 32;
        }

        if (var4 == 5) {
            var7 = this.x + this.backgroundWidth - 28;
        } else if (var4 > 0) {
            var7 += var4;
        }

        if (var3) {
            var8 -= 28;
        } else {
            var6 += 64;
            var8 += this.backgroundHeight - 4;
        }

        GlStateManager.disableLighting();
        this.drawTexture(var7, var8, var5, var6, 28, var9);
        this.drawOffset = 100.0F;
        this.itemRenderer.zOffset = 100.0F;
        var7 += 6;
        var8 += 8 + (var3 ? 1 : -1);
        GlStateManager.enableLighting();
        GlStateManager.enableRescaleNormal();
        ItemStack var10 = var1.getIcon();
        this.itemRenderer.renderGuiItem(var10, var7, var8);
        this.itemRenderer.renderGuiItemDecoration(this.textRenderer, var10, var7, var8);
        GlStateManager.disableLighting();
        this.itemRenderer.zOffset = 0.0F;
        this.drawOffset = 0.0F;
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 0) {
            this.minecraft.openScreen(new AchievementsScreen(this, this.minecraft.player.getStats()));
        }

        if (var1.id == 1) {
            this.minecraft.openScreen(new StatsScreen(this, this.minecraft.player.getStats()));
        }
    }

    public int getSelectedTab() {
        return selectedTab;
    }
}

