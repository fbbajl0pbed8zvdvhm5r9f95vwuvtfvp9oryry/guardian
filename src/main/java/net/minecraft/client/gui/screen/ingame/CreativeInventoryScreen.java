package net.minecraft.client.gui.screen.ingame;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.CreativeSlot;
import net.minecraft.client.class_416;
import net.minecraft.client.gui.CreativeInventoryListener;
import net.minecraft.client.gui.screen.AchievementsScreen;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class CreativeInventoryScreen extends InventoryScreen {
    private static final Identifier ITEM_GROUPS = new Identifier("textures/gui/container/creative_inventory/tabs.png");
    private static SimpleInventory inventory = new SimpleInventory("tmp", true, 45);
    private static int selectedTab = ItemGroup.BUILDING_BLOCKS.getIndex();
    private float scrollPosition;
    private boolean hasScrollbar;
    private boolean clicking;
    private TextFieldWidget searchField;
    private List slots;
    private Slot deleteItemSlot;
    private boolean scrolling;
    private CreativeInventoryListener listener;

    public CreativeInventoryScreen(PlayerEntity var1) {
        super(new class_416(var1));
        var1.openScreenHandler = this.screenHandler;
        this.field_22539 = true;
        this.backgroundHeight = 136;
        this.backgroundWidth = 195;
    }

    @Override
    public void method_21936() {
        if (!this.field_22534.interactionManager.hasCreativeInventory()) {
            this.field_22534.setScreen(new SurvivalInventoryScreen(this.field_22534.field_3805));
        }
    }

    @Override
    protected void onMouseClick(Slot var1, int var2, int var3, int var4) {
        this.scrolling = true;
        boolean var5 = var4 == 1;
        var4 = var2 == -999 && var4 == 0 ? 4 : var4;
        if (var1 == null && selectedTab != ItemGroup.INVENTORY.getIndex() && var4 != 5) {
            PlayerInventory var15 = this.field_22534.field_3805.inventory;
            if (var15.getCursorStack() != null) {
                if (var3 == 0) {
                    this.field_22534.field_3805.dropItem(var15.getCursorStack(), true);
                    this.field_22534.interactionManager.dropCreativeStack(var15.getCursorStack());
                    var15.setCursorStack(null);
                }

                if (var3 == 1) {
                    ItemStack var17 = var15.getCursorStack().split(1);
                    this.field_22534.field_3805.dropItem(var17, true);
                    this.field_22534.interactionManager.dropCreativeStack(var17);
                    if (var15.getCursorStack().count == 0) {
                        var15.setCursorStack(null);
                    }
                }
            }
        } else if (var1 == this.deleteItemSlot && var5) {
            for (int var14 = 0; var14 < this.field_22534.field_3805.playerScreenHandler.getStacks().size(); var14++) {
                this.field_22534.interactionManager.clickCreativeStack(null, var14);
            }
        } else if (selectedTab == ItemGroup.INVENTORY.getIndex()) {
            if (var1 == this.deleteItemSlot) {
                this.field_22534.field_3805.inventory.setCursorStack(null);
            } else if (var4 == 4 && var1 != null && var1.hasStack()) {
                ItemStack var6 = var1.takeStack(var3 == 0 ? 1 : var1.getStack().getMaxCount());
                this.field_22534.field_3805.dropItem(var6, true);
                this.field_22534.interactionManager.dropCreativeStack(var6);
            } else if (var4 == 4 && this.field_22534.field_3805.inventory.getCursorStack() != null) {
                this.field_22534.field_3805.dropItem(this.field_22534.field_3805.inventory.getCursorStack(), true);
                this.field_22534.interactionManager.dropCreativeStack(this.field_22534.field_3805.inventory.getCursorStack());
                this.field_22534.field_3805.inventory.setCursorStack(null);
            } else {
                this.field_22534
                    .field_3805
                    .playerScreenHandler
                    .onSlotClick(var1 == null ? var2 : CreativeSlot.method_1154((CreativeSlot)var1).id, var3, var4, this.field_22534.field_3805);
                this.field_22534.field_3805.playerScreenHandler.sendContentUpdates();
            }
        } else if (var4 != 5 && var1.inventory == inventory) {
            PlayerInventory var13 = this.field_22534.field_3805.inventory;
            ItemStack var7 = var13.getCursorStack();
            ItemStack var8 = var1.getStack();
            if (var4 == 2) {
                if (var8 != null && var3 >= 0 && var3 < 9) {
                    ItemStack var19 = var8.copy();
                    var19.count = var19.getMaxCount();
                    this.field_22534.field_3805.inventory.setInvStack(var3, var19);
                    this.field_22534.field_3805.playerScreenHandler.sendContentUpdates();
                }

                return;
            }

            if (var4 == 3) {
                if (var13.getCursorStack() == null && var1.hasStack()) {
                    ItemStack var18 = var1.getStack().copy();
                    var18.count = var18.getMaxCount();
                    var13.setCursorStack(var18);
                }

                return;
            }

            if (var4 == 4) {
                if (var8 != null) {
                    ItemStack var9 = var8.copy();
                    var9.count = var3 == 0 ? 1 : var9.getMaxCount();
                    this.field_22534.field_3805.dropItem(var9, true);
                    this.field_22534.interactionManager.dropCreativeStack(var9);
                }

                return;
            }

            if (var7 != null && var8 != null && var7.equalsIgnoreNbt(var8)) {
                if (var3 == 0) {
                    if (var5) {
                        var7.count = var7.getMaxCount();
                    } else if (var7.count < var7.getMaxCount()) {
                        var7.count++;
                    }
                } else if (var7.count <= 1) {
                    var13.setCursorStack(null);
                } else {
                    var7.count--;
                }
            } else if (var8 != null && var7 == null) {
                var13.setCursorStack(ItemStack.copyOf(var8));
                var7 = var13.getCursorStack();
                if (var5) {
                    var7.count = var7.getMaxCount();
                }
            } else {
                var13.setCursorStack(null);
            }
        } else {
            this.screenHandler.onSlotClick(var1 == null ? var2 : var1.id, var3, var4, this.field_22534.field_3805);
            if (ScreenHandler.unpackButtonId(var3) == 2) {
                for (int var11 = 0; var11 < 9; var11++) {
                    this.field_22534.interactionManager.clickCreativeStack(this.screenHandler.getSlot(45 + var11).getStack(), 36 + var11);
                }
            } else if (var1 != null) {
                ItemStack var12 = this.screenHandler.getSlot(var1.id).getStack();
                this.field_22534.interactionManager.clickCreativeStack(var12, var1.id - this.screenHandler.slots.size() + 9 + 36);
            }
        }
    }

    @Override
    public void method_21947() {
        if (this.field_22534.interactionManager.hasCreativeInventory()) {
            super.method_21947();
            this.field_22537.clear();
            Keyboard.enableRepeatEvents(true);
            this.searchField = new TextFieldWidget(this.field_22540, this.x + 82, this.y + 6, 89, this.field_22540.fontHeight);
            this.searchField.setMaxLength(15);
            this.searchField.setHasBorder(false);
            this.searchField.setVisible(false);
            this.searchField.setEditableColor(16777215);
            int var1 = selectedTab;
            selectedTab = -1;
            this.setSelectedTab(ItemGroup.itemGroups[var1]);
            this.listener = new CreativeInventoryListener(this.field_22534);
            this.field_22534.field_3805.playerScreenHandler.addListener(this.listener);
        } else {
            this.field_22534.setScreen(new SurvivalInventoryScreen(this.field_22534.field_3805));
        }
    }

    @Override
    public void method_21933() {
        super.method_21933();
        if (this.field_22534.field_3805 != null && this.field_22534.field_3805.inventory != null) {
            this.field_22534.field_3805.playerScreenHandler.removeListener(this.listener);
        }

        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (selectedTab != ItemGroup.SEARCH.getIndex()) {
            if (GameOptions.isPressed(this.field_22534.options.chatKey)) {
                this.setSelectedTab(ItemGroup.SEARCH);
            } else {
                super.method_21924(var1, var2);
            }
        } else {
            if (this.scrolling) {
                this.scrolling = false;
                this.searchField.setText("");
            }

            if (!this.handleHotbarKeyPressed(var2)) {
                if (this.searchField.keyPressed(var1, var2)) {
                    this.search();
                } else {
                    super.method_21924(var1, var2);
                }
            }
        }
    }

    private void search() {
        class_416 var1 = (class_416)this.screenHandler;
        var1.field_1384.clear();

        for (Item var3 : Item.REGISTRY) {
            if (var3 != null && var3.getItemGroup() != null) {
                var3.appendItemStacks(var3, null, var1.field_1384);
            }
        }

        for (Enchantment var5 : Enchantment.ALL_ENCHANTMENTS) {
            if (var5 != null && var5.target != null) {
                Items.ENCHANTED_BOOK.getEnchantments(var5, var1.field_1384);
            }
        }

        Iterator var9 = var1.field_1384.iterator();
        String var11 = this.searchField.getText().toLowerCase();

        while (var9.hasNext()) {
            ItemStack var12 = (ItemStack)var9.next();
            boolean var13 = false;

            for (String var7 : var12.getTooltip(this.field_22534.field_3805, this.field_22534.options.advancedItemTooltips)) {
                if (var7.toLowerCase().contains(var11)) {
                    var13 = true;
                    break;
                }
            }

            if (!var13) {
                var9.remove();
            }
        }

        this.scrollPosition = 0.0F;
        var1.method_1152(0.0F);
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        ItemGroup var3 = ItemGroup.itemGroups[selectedTab];
        if (var3.hasTooltip()) {
            GL11.glDisable(3042);
            this.field_22540.draw(I18n.translate(var3.getTranslationKey()), 8, 6, 4210752);
        }
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        if (var3 == 0) {
            int var4 = var1 - this.x;
            int var5 = var2 - this.y;

            for (ItemGroup var9 : ItemGroup.itemGroups) {
                if (this.isClickInTab(var9, var4, var5)) {
                    return;
                }
            }
        }

        super.method_21926(var1, var2, var3);
    }

    @Override
    protected void method_21935(int var1, int var2, int var3) {
        if (var3 == 0) {
            int var4 = var1 - this.x;
            int var5 = var2 - this.y;

            for (ItemGroup var9 : ItemGroup.itemGroups) {
                if (this.isClickInTab(var9, var4, var5)) {
                    this.setSelectedTab(var9);
                    return;
                }
            }
        }

        super.method_21935(var1, var2, var3);
    }

    private boolean hasScrollbar() {
        return selectedTab != ItemGroup.INVENTORY.getIndex()
            && ItemGroup.itemGroups[selectedTab].hasScrollbar()
            && ((class_416)this.screenHandler).method_1153();
    }

    private void setSelectedTab(ItemGroup var1) {
        int var2 = selectedTab;
        selectedTab = var1.getIndex();
        class_416 var3 = (class_416)this.screenHandler;
        this.cursorDragSlots.clear();
        var3.field_1384.clear();
        var1.showItems(var3.field_1384);
        if (var1 == ItemGroup.INVENTORY) {
            ScreenHandler var4 = this.field_22534.field_3805.playerScreenHandler;
            if (this.slots == null) {
                this.slots = var3.slots;
            }

            var3.slots = new ArrayList();

            for (int var5 = 0; var5 < var4.slots.size(); var5++) {
                CreativeSlot var6 = new CreativeSlot(this, (Slot)var4.slots.get(var5), var5);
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

            this.deleteItemSlot = new Slot(inventory, 0, 173, 112);
            var3.slots.add(this.deleteItemSlot);
        } else if (var2 == ItemGroup.INVENTORY.getIndex()) {
            var3.slots = this.slots;
            this.slots = null;
        }

        if (this.searchField != null) {
            if (var1 == ItemGroup.SEARCH) {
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
        var3.method_1152(0.0F);
    }

    @Override
    public void method_21938() {
        super.method_21938();
        int var1 = Mouse.getEventDWheel();
        if (var1 != 0 && this.hasScrollbar()) {
            int var2 = ((class_416)this.screenHandler).field_1384.size() / 9 - 5 + 1;
            if (var1 > 0) {
                var1 = 1;
            }

            if (var1 < 0) {
                var1 = -1;
            }

            this.scrollPosition = (float)(this.scrollPosition - (double)var1 / var2);
            if (this.scrollPosition < 0.0F) {
                this.scrollPosition = 0.0F;
            }

            if (this.scrollPosition > 1.0F) {
                this.scrollPosition = 1.0F;
            }

            ((class_416)this.screenHandler).method_1152(this.scrollPosition);
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        boolean var4 = Mouse.isButtonDown(0);
        int var5 = this.x;
        int var6 = this.y;
        int var7 = var5 + 175;
        int var8 = var6 + 18;
        int var9 = var7 + 14;
        int var10 = var8 + 112;
        if (!this.clicking && var4 && var1 >= var7 && var2 >= var8 && var1 < var9 && var2 < var10) {
            this.hasScrollbar = this.hasScrollbar();
        }

        if (!var4) {
            this.hasScrollbar = false;
        }

        this.clicking = var4;
        if (this.hasScrollbar) {
            this.scrollPosition = (var2 - var8 - 7.5F) / (var10 - var8 - 15.0F);
            if (this.scrollPosition < 0.0F) {
                this.scrollPosition = 0.0F;
            }

            if (this.scrollPosition > 1.0F) {
                this.scrollPosition = 1.0F;
            }

            ((class_416)this.screenHandler).method_1152(this.scrollPosition);
        }

        super.method_21925(var1, var2, var3);

        for (ItemGroup var14 : ItemGroup.itemGroups) {
            if (this.renderTabTooltipIfHovered(var14, var1, var2)) {
                break;
            }
        }

        if (this.deleteItemSlot != null
            && selectedTab == ItemGroup.INVENTORY.getIndex()
            && this.isPointWithinBounds(this.deleteItemSlot.x, this.deleteItemSlot.y, 16, 16, var1, var2)) {
            this.method_21931(I18n.translate("inventory.binSlot"), var1, var2);
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(2896);
    }

    @Override
    protected void method_21928(ItemStack var1, int var2, int var3) {
        if (selectedTab == ItemGroup.SEARCH.getIndex()) {
            List var4 = var1.getTooltip(this.field_22534.field_3805, this.field_22534.options.advancedItemTooltips);
            ItemGroup var5 = var1.getItem().getItemGroup();
            if (var5 == null && var1.getItem() == Items.ENCHANTED_BOOK) {
                Map var6 = EnchantmentHelper.get(var1);
                if (var6.size() == 1) {
                    Enchantment var7 = Enchantment.ALL_ENCHANTMENTS[var6.keySet().iterator().next()];

                    for (ItemGroup var11 : ItemGroup.itemGroups) {
                        if (var11.containsEnchantments(var7.target)) {
                            var5 = var11;
                            break;
                        }
                    }
                }
            }

            if (var5 != null) {
                var4.add(1, "" + Formatting.BOLD + Formatting.BLUE + I18n.translate(var5.getTranslationKey()));
            }

            for (int var12 = 0; var12 < var4.size(); var12++) {
                if (var12 == 0) {
                    var4.set(var12, var1.getRarity().formatting + (String)var4.get(var12));
                } else {
                    var4.set(var12, Formatting.GRAY + (String)var4.get(var12));
                }
            }

            this.method_21932(var4, var2, var3);
        } else {
            super.method_21928(var1, var2, var3);
        }
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        DiffuseLighting.enable();
        ItemGroup var4 = ItemGroup.itemGroups[selectedTab];

        for (ItemGroup var8 : ItemGroup.itemGroups) {
            this.field_22534.getTextureManager().bindTexture(ITEM_GROUPS);
            if (var8.getIndex() != selectedTab) {
                this.renderTabIcon(var8);
            }
        }

        this.field_22534.getTextureManager().bindTexture(new Identifier("textures/gui/container/creative_inventory/tab_" + var4.getTexture()));
        this.method_21883(this.x, this.y, 0, 0, this.backgroundWidth, this.backgroundHeight);
        this.searchField.render();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        int var9 = this.x + 175;
        int var10 = this.y + 18;
        int var11 = var10 + 112;
        this.field_22534.getTextureManager().bindTexture(ITEM_GROUPS);
        if (var4.hasScrollbar()) {
            this.method_21883(var9, var10 + (int)((var11 - var10 - 17) * this.scrollPosition), 232 + (this.hasScrollbar() ? 0 : 12), 0, 12, 15);
        }

        this.renderTabIcon(var4);
        if (var4 == ItemGroup.INVENTORY) {
            SurvivalInventoryScreen.renderEntity(this.x + 43, this.y + 45, 20, this.x + 43 - var2, this.y + 45 - 30 - var3, this.field_22534.field_3805);
        }
    }

    protected boolean isClickInTab(ItemGroup var1, int var2, int var3) {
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

    protected boolean renderTabTooltipIfHovered(ItemGroup var1, int var2, int var3) {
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

        if (this.isPointWithinBounds(var5 + 3, var6 + 3, 23, 27, var2, var3)) {
            this.method_21931(I18n.translate(var1.getTranslationKey()), var2, var3);
            return true;
        } else {
            return false;
        }
    }

    protected void renderTabIcon(ItemGroup var1) {
        boolean var2 = var1.getIndex() == selectedTab;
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

        GL11.glDisable(2896);
        this.method_21883(var7, var8, var5, var6, 28, var9);
        this.field_22506 = 100.0F;
        field_22533.zOffset = 100.0F;
        var7 += 6;
        var8 += 8 + (var3 ? 1 : -1);
        GL11.glEnable(2896);
        GL11.glEnable(32826);
        ItemStack var10 = var1.getIcon();
        field_22533.method_6920(this.field_22540, this.field_22534.getTextureManager(), var10, var7, var8);
        field_22533.method_1549(this.field_22540, this.field_22534.getTextureManager(), var10, var7, var8);
        GL11.glDisable(2896);
        field_22533.zOffset = 0.0F;
        this.field_22506 = 0.0F;
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.id == 0) {
            this.field_22534.setScreen(new AchievementsScreen(this, this.field_22534.field_3805.method_6844()));
        }

        if (var1.id == 1) {
            this.field_22534.setScreen(new StatsScreen(this, this.field_22534.field_3805.method_6844()));
        }
    }

    public int getSelectedTab() {
        return selectedTab;
    }
}

