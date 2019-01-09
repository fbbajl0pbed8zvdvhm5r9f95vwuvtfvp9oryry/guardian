package net.minecraft.client.gui.screen.inventory.menu;

import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Lighting;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.ActionType;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_0984390;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public abstract class InventoryMenuScreen<T extends InventoryMenu> extends Screen implements C_0984390<T> {
    public static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/inventory.png");
    protected int backgroundWidth = 176;
    protected int backgroundHeight = 166;
    protected final T menu;
    protected final PlayerInventory f_0748300;
    protected final Text f_5314249;
    protected int x;
    protected int y;
    protected InventorySlot hoveredSlot;
    private InventorySlot touchDragSlotStart;
    private boolean touchIsRightClickDrag;
    private ItemStack touchDraggedItem = ItemStack.EMPTY;
    private int touchDropX;
    private int touchDropY;
    private InventorySlot touchDropOriginSlot;
    private long touchDropTime;
    private ItemStack touchDropReturningItem = ItemStack.EMPTY;
    private InventorySlot draggedInvSlot;
    private long touchDropTimer;
    protected final Set<InventorySlot> draggedInvSlots = Sets.newHashSet();
    protected boolean isDraggingItem;
    private int clickDragMode;
    private int clickDragButton;
    private boolean cancelNextMouseRelease;
    private int draggedItemRemainder;
    private long lastButtonClickTime;
    private InventorySlot clickedInvSlot;
    private int lastClickedButton;
    private boolean isDoubleClicking;
    private ItemStack shiftClickedItem = ItemStack.EMPTY;

    public InventoryMenuScreen(T inventoryMenu, PlayerInventory playerInventory, Text text) {
        this.menu = inventoryMenu;
        this.f_0748300 = playerInventory;
        this.f_5314249 = text;
        this.cancelNextMouseRelease = true;
    }

    @Override
    protected void init() {
        super.init();
        this.x = (this.width - this.backgroundWidth) / 2;
        this.y = (this.height - this.backgroundHeight) / 2;
    }

    @Override
    public void render(int i, int j, float f) {
        int k = this.x;
        int l = this.y;
        this.renderMenuBackground(f, i, j);
        GlStateManager.disableRescaleNormal();
        Lighting.turnOff();
        GlStateManager.disableLighting();
        GlStateManager.disableDepthTest();
        super.render(i, j, f);
        Lighting.turnOnGui();
        GlStateManager.pushMatrix();
        GlStateManager.translatef(k, l, 0.0F);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableRescaleNormal();
        this.hoveredSlot = null;
        int m = 240;
        int n = 240;
        GLX.glMultiTexCoord2f(GLX.GL_TEXTURE1, 240.0F, 240.0F);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);

        for (int o = 0; o < this.menu.slots.size(); o++) {
            InventorySlot inventorySlot = this.menu.slots.get(o);
            if (inventorySlot.isActive()) {
                this.renderSlot(inventorySlot);
            }

            if (this.isMouseOverSlot(inventorySlot, i, j) && inventorySlot.isActive()) {
                this.hoveredSlot = inventorySlot;
                GlStateManager.disableLighting();
                GlStateManager.disableDepthTest();
                int p = inventorySlot.x;
                int q = inventorySlot.y;
                GlStateManager.colorMask(true, true, true, false);
                this.fillGradient(p, q, p + 16, q + 16, -2130706433, -2130706433);
                GlStateManager.colorMask(true, true, true, true);
                GlStateManager.enableLighting();
                GlStateManager.enableDepthTest();
            }
        }

        Lighting.turnOff();
        this.renderLabels(i, j);
        Lighting.turnOnGui();
        PlayerInventory playerInventory = this.minecraft.player.inventory;
        ItemStack itemStack = this.touchDraggedItem.isEmpty() ? playerInventory.getCursorItem() : this.touchDraggedItem;
        if (!itemStack.isEmpty()) {
            int r = 8;
            int s = this.touchDraggedItem.isEmpty() ? 8 : 16;
            String string = null;
            if (!this.touchDraggedItem.isEmpty() && this.touchIsRightClickDrag) {
                itemStack = itemStack.copy();
                itemStack.setSize(MathHelper.ceil(itemStack.getSize() / 2.0F));
            } else if (this.isDraggingItem && this.draggedInvSlots.size() > 1) {
                itemStack = itemStack.copy();
                itemStack.setSize(this.draggedItemRemainder);
                if (itemStack.isEmpty()) {
                    string = "" + Formatting.YELLOW + "0";
                }
            }

            this.drawItem(itemStack, i - k - 8, j - l - s, string);
        }

        if (!this.touchDropReturningItem.isEmpty()) {
            float g = (float)(Utils.getTimeMillis() - this.touchDropTime) / 100.0F;
            if (g >= 1.0F) {
                g = 1.0F;
                this.touchDropReturningItem = ItemStack.EMPTY;
            }

            int t = this.touchDropOriginSlot.x - this.touchDropX;
            int u = this.touchDropOriginSlot.y - this.touchDropY;
            int v = this.touchDropX + (int)(t * g);
            int w = this.touchDropY + (int)(u * g);
            this.drawItem(this.touchDropReturningItem, v, w, null);
        }

        GlStateManager.popMatrix();
        GlStateManager.enableLighting();
        GlStateManager.enableDepthTest();
        Lighting.turnOn();
    }

    protected void renderTooltip(int i, int j) {
        if (this.minecraft.player.inventory.getCursorItem().isEmpty() && this.hoveredSlot != null && this.hoveredSlot.hasItem()) {
            this.renderTooltip(this.hoveredSlot.getItem(), i, j);
        }
    }

    private void drawItem(ItemStack itemStack, int i, int j, String string) {
        GlStateManager.translatef(0.0F, 0.0F, 32.0F);
        this.drawOffset = 200.0F;
        this.itemRenderer.zOffset = 200.0F;
        this.itemRenderer.renderGuiItem(itemStack, i, j);
        this.itemRenderer.renderGuiItemDecorations(this.textRenderer, itemStack, i, j - (this.touchDraggedItem.isEmpty() ? 0 : 8), string);
        this.drawOffset = 0.0F;
        this.itemRenderer.zOffset = 0.0F;
    }

    protected void renderLabels(int i, int j) {
    }

    protected abstract void renderMenuBackground(float f, int i, int j);

    private void renderSlot(InventorySlot inventorySlot) {
        int i = inventorySlot.x;
        int j = inventorySlot.y;
        ItemStack itemStack = inventorySlot.getItem();
        boolean bl = false;
        boolean bl2 = inventorySlot == this.touchDragSlotStart && !this.touchDraggedItem.isEmpty() && !this.touchIsRightClickDrag;
        ItemStack itemStack2 = this.minecraft.player.inventory.getCursorItem();
        String string = null;
        if (inventorySlot == this.touchDragSlotStart && !this.touchDraggedItem.isEmpty() && this.touchIsRightClickDrag && !itemStack.isEmpty()) {
            itemStack = itemStack.copy();
            itemStack.setSize(itemStack.getSize() / 2);
        } else if (this.isDraggingItem && this.draggedInvSlots.contains(inventorySlot) && !itemStack2.isEmpty()) {
            if (this.draggedInvSlots.size() == 1) {
                return;
            }

            if (InventoryMenu.canClickDragInto(inventorySlot, itemStack2, true) && this.menu.canClickDragInto(inventorySlot)) {
                itemStack = itemStack2.copy();
                bl = true;
                InventoryMenu.updateClickDragStackSize(
                    this.draggedInvSlots, this.clickDragMode, itemStack, inventorySlot.getItem().isEmpty() ? 0 : inventorySlot.getItem().getSize()
                );
                int k = Math.min(itemStack.getMaxSize(), inventorySlot.getMaxStackSize(itemStack));
                if (itemStack.getSize() > k) {
                    string = Formatting.YELLOW.toString() + k;
                    itemStack.setSize(k);
                }
            } else {
                this.draggedInvSlots.remove(inventorySlot);
                this.updateDraggedStackRemainder();
            }
        }

        this.drawOffset = 100.0F;
        this.itemRenderer.zOffset = 100.0F;
        if (itemStack.isEmpty() && inventorySlot.isActive()) {
            String string2 = inventorySlot.getTexture();
            if (string2 != null) {
                TextureAtlasSprite textureAtlasSprite = this.minecraft.getBlocksAtlas().getSprite(string2);
                GlStateManager.disableLighting();
                this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
                this.drawSprite(i, j, textureAtlasSprite, 16, 16);
                GlStateManager.enableLighting();
                bl2 = true;
            }
        }

        if (!bl2) {
            if (bl) {
                fill(i, j, i + 16, j + 16, -2130706433);
            }

            GlStateManager.enableDepthTest();
            this.itemRenderer.renderGuiItem(this.minecraft.player, itemStack, i, j);
            this.itemRenderer.renderGuiItemDecorations(this.textRenderer, itemStack, i, j, string);
        }

        this.itemRenderer.zOffset = 0.0F;
        this.drawOffset = 0.0F;
    }

    private void updateDraggedStackRemainder() {
        ItemStack itemStack = this.minecraft.player.inventory.getCursorItem();
        if (!itemStack.isEmpty() && this.isDraggingItem) {
            if (this.clickDragMode == 2) {
                this.draggedItemRemainder = itemStack.getMaxSize();
            } else {
                this.draggedItemRemainder = itemStack.getSize();

                for (InventorySlot inventorySlot : this.draggedInvSlots) {
                    ItemStack itemStack2 = itemStack.copy();
                    ItemStack itemStack3 = inventorySlot.getItem();
                    int i = itemStack3.isEmpty() ? 0 : itemStack3.getSize();
                    InventoryMenu.updateClickDragStackSize(this.draggedInvSlots, this.clickDragMode, itemStack2, i);
                    int j = Math.min(itemStack2.getMaxSize(), inventorySlot.getMaxStackSize(itemStack2));
                    if (itemStack2.getSize() > j) {
                        itemStack2.setSize(j);
                    }

                    this.draggedItemRemainder = this.draggedItemRemainder - (itemStack2.getSize() - i);
                }
            }
        }
    }

    private InventorySlot getSlot(double d, double e) {
        for (int i = 0; i < this.menu.slots.size(); i++) {
            InventorySlot inventorySlot = this.menu.slots.get(i);
            if (this.isMouseOverSlot(inventorySlot, d, e) && inventorySlot.isActive()) {
                return inventorySlot;
            }
        }

        return null;
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (super.mouseClicked(d, e, i)) {
            return true;
        }

        boolean bl = this.minecraft.options.pickItemKey.matchesMouse(i);
        InventorySlot inventorySlot = this.getSlot(d, e);
        long l = Utils.getTimeMillis();
        this.isDoubleClicking = this.clickedInvSlot == inventorySlot && l - this.lastButtonClickTime < 250L && this.lastClickedButton == i;
        this.cancelNextMouseRelease = false;
        if (i == 0 || i == 1 || bl) {
            int j = this.x;
            int k = this.y;
            boolean bl2 = this.hasClickedOutside(d, e, j, k, i);
            int m = -1;
            if (inventorySlot != null) {
                m = inventorySlot.index;
            }

            if (bl2) {
                m = -999;
            }

            if (this.minecraft.options.touchscreen && bl2 && this.minecraft.player.inventory.getCursorItem().isEmpty()) {
                this.minecraft.openScreen(null);
                return true;
            }

            if (m != -1) {
                if (this.minecraft.options.touchscreen) {
                    if (inventorySlot != null && inventorySlot.hasItem()) {
                        this.touchDragSlotStart = inventorySlot;
                        this.touchDraggedItem = ItemStack.EMPTY;
                        this.touchIsRightClickDrag = i == 1;
                    } else {
                        this.touchDragSlotStart = null;
                    }
                } else if (!this.isDraggingItem) {
                    if (this.minecraft.player.inventory.getCursorItem().isEmpty()) {
                        if (this.minecraft.options.pickItemKey.matchesMouse(i)) {
                            this.clickSlot(inventorySlot, m, i, ActionType.CLONE);
                        } else {
                            boolean bl3 = m != -999
                                && (
                                    InputConstants.getKey(Minecraft.getInstance().window.getWindow(), 340)
                                        || InputConstants.getKey(Minecraft.getInstance().window.getWindow(), 344)
                                );
                            ActionType actionType = ActionType.PICKUP;
                            if (bl3) {
                                this.shiftClickedItem = inventorySlot != null && inventorySlot.hasItem() ? inventorySlot.getItem().copy() : ItemStack.EMPTY;
                                actionType = ActionType.QUICK_MOVE;
                            } else if (m == -999) {
                                actionType = ActionType.THROW;
                            }

                            this.clickSlot(inventorySlot, m, i, actionType);
                        }

                        this.cancelNextMouseRelease = true;
                    } else {
                        this.isDraggingItem = true;
                        this.clickDragButton = i;
                        this.draggedInvSlots.clear();
                        if (i == 0) {
                            this.clickDragMode = 0;
                        } else if (i == 1) {
                            this.clickDragMode = 1;
                        } else if (this.minecraft.options.pickItemKey.matchesMouse(i)) {
                            this.clickDragMode = 2;
                        }
                    }
                }
            }
        }

        this.clickedInvSlot = inventorySlot;
        this.lastButtonClickTime = l;
        this.lastClickedButton = i;
        return true;
    }

    protected boolean hasClickedOutside(double d, double e, int i, int j, int k) {
        return d < i || e < j || d >= i + this.backgroundWidth || e >= j + this.backgroundHeight;
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        InventorySlot inventorySlot = this.getSlot(d, e);
        ItemStack itemStack = this.minecraft.player.inventory.getCursorItem();
        if (this.touchDragSlotStart != null && this.minecraft.options.touchscreen) {
            if (i == 0 || i == 1) {
                if (this.touchDraggedItem.isEmpty()) {
                    if (inventorySlot != this.touchDragSlotStart && !this.touchDragSlotStart.getItem().isEmpty()) {
                        this.touchDraggedItem = this.touchDragSlotStart.getItem().copy();
                    }
                } else if (this.touchDraggedItem.getSize() > 1
                    && inventorySlot != null
                    && InventoryMenu.canClickDragInto(inventorySlot, this.touchDraggedItem, false)) {
                    long l = Utils.getTimeMillis();
                    if (this.draggedInvSlot == inventorySlot) {
                        if (l - this.touchDropTimer > 500L) {
                            this.clickSlot(this.touchDragSlotStart, this.touchDragSlotStart.index, 0, ActionType.PICKUP);
                            this.clickSlot(inventorySlot, inventorySlot.index, 1, ActionType.PICKUP);
                            this.clickSlot(this.touchDragSlotStart, this.touchDragSlotStart.index, 0, ActionType.PICKUP);
                            this.touchDropTimer = l + 750L;
                            this.touchDraggedItem.decrease(1);
                        }
                    } else {
                        this.draggedInvSlot = inventorySlot;
                        this.touchDropTimer = l;
                    }
                }
            }
        } else if (this.isDraggingItem
            && inventorySlot != null
            && !itemStack.isEmpty()
            && (itemStack.getSize() > this.draggedInvSlots.size() || this.clickDragMode == 2)
            && InventoryMenu.canClickDragInto(inventorySlot, itemStack, true)
            && inventorySlot.isItemAllowed(itemStack)
            && this.menu.canClickDragInto(inventorySlot)) {
            this.draggedInvSlots.add(inventorySlot);
            this.updateDraggedStackRemainder();
        }

        return true;
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        InventorySlot inventorySlot = this.getSlot(d, e);
        int j = this.x;
        int k = this.y;
        boolean bl = this.hasClickedOutside(d, e, j, k, i);
        int l = -1;
        if (inventorySlot != null) {
            l = inventorySlot.index;
        }

        if (bl) {
            l = -999;
        }

        if (this.isDoubleClicking && inventorySlot != null && i == 0 && this.menu.canRemoveForPickupAll(ItemStack.EMPTY, inventorySlot)) {
            if (isShiftDown()) {
                if (!this.shiftClickedItem.isEmpty()) {
                    for (InventorySlot inventorySlot2 : this.menu.slots) {
                        if (inventorySlot2 != null
                            && inventorySlot2.canPickUp(this.minecraft.player)
                            && inventorySlot2.hasItem()
                            && inventorySlot2.inventory == inventorySlot.inventory
                            && InventoryMenu.canClickDragInto(inventorySlot2, this.shiftClickedItem, true)) {
                            this.clickSlot(inventorySlot2, inventorySlot2.index, i, ActionType.QUICK_MOVE);
                        }
                    }
                }
            } else {
                this.clickSlot(inventorySlot, l, i, ActionType.PICKUP_ALL);
            }

            this.isDoubleClicking = false;
            this.lastButtonClickTime = 0L;
        } else {
            if (this.isDraggingItem && this.clickDragButton != i) {
                this.isDraggingItem = false;
                this.draggedInvSlots.clear();
                this.cancelNextMouseRelease = true;
                return true;
            }

            if (this.cancelNextMouseRelease) {
                this.cancelNextMouseRelease = false;
                return true;
            }

            if (this.touchDragSlotStart != null && this.minecraft.options.touchscreen) {
                if (i == 0 || i == 1) {
                    if (this.touchDraggedItem.isEmpty() && inventorySlot != this.touchDragSlotStart) {
                        this.touchDraggedItem = this.touchDragSlotStart.getItem();
                    }

                    boolean bl2 = InventoryMenu.canClickDragInto(inventorySlot, this.touchDraggedItem, false);
                    if (l != -1 && !this.touchDraggedItem.isEmpty() && bl2) {
                        this.clickSlot(this.touchDragSlotStart, this.touchDragSlotStart.index, i, ActionType.PICKUP);
                        this.clickSlot(inventorySlot, l, 0, ActionType.PICKUP);
                        if (this.minecraft.player.inventory.getCursorItem().isEmpty()) {
                            this.touchDropReturningItem = ItemStack.EMPTY;
                        } else {
                            this.clickSlot(this.touchDragSlotStart, this.touchDragSlotStart.index, i, ActionType.PICKUP);
                            this.touchDropX = MathHelper.floor(d - j);
                            this.touchDropY = MathHelper.floor(e - k);
                            this.touchDropOriginSlot = this.touchDragSlotStart;
                            this.touchDropReturningItem = this.touchDraggedItem;
                            this.touchDropTime = Utils.getTimeMillis();
                        }
                    } else if (!this.touchDraggedItem.isEmpty()) {
                        this.touchDropX = MathHelper.floor(d - j);
                        this.touchDropY = MathHelper.floor(e - k);
                        this.touchDropOriginSlot = this.touchDragSlotStart;
                        this.touchDropReturningItem = this.touchDraggedItem;
                        this.touchDropTime = Utils.getTimeMillis();
                    }

                    this.touchDraggedItem = ItemStack.EMPTY;
                    this.touchDragSlotStart = null;
                }
            } else if (this.isDraggingItem && !this.draggedInvSlots.isEmpty()) {
                this.clickSlot(null, -999, InventoryMenu.packClickData(0, this.clickDragMode), ActionType.QUICK_CRAFT);

                for (InventorySlot inventorySlot3 : this.draggedInvSlots) {
                    this.clickSlot(inventorySlot3, inventorySlot3.index, InventoryMenu.packClickData(1, this.clickDragMode), ActionType.QUICK_CRAFT);
                }

                this.clickSlot(null, -999, InventoryMenu.packClickData(2, this.clickDragMode), ActionType.QUICK_CRAFT);
            } else if (!this.minecraft.player.inventory.getCursorItem().isEmpty()) {
                if (this.minecraft.options.pickItemKey.matchesMouse(i)) {
                    this.clickSlot(inventorySlot, l, i, ActionType.CLONE);
                } else {
                    boolean bl3 = l != -999
                        && (
                            InputConstants.getKey(Minecraft.getInstance().window.getWindow(), 340)
                                || InputConstants.getKey(Minecraft.getInstance().window.getWindow(), 344)
                        );
                    if (bl3) {
                        this.shiftClickedItem = inventorySlot != null && inventorySlot.hasItem() ? inventorySlot.getItem().copy() : ItemStack.EMPTY;
                    }

                    this.clickSlot(inventorySlot, l, i, bl3 ? ActionType.QUICK_MOVE : ActionType.PICKUP);
                }
            }
        }

        if (this.minecraft.player.inventory.getCursorItem().isEmpty()) {
            this.lastButtonClickTime = 0L;
        }

        this.isDraggingItem = false;
        return true;
    }

    private boolean isMouseOverSlot(InventorySlot inventorySlot, double d, double e) {
        return this.isMouseInRegion(inventorySlot.x, inventorySlot.y, 16, 16, d, e);
    }

    protected boolean isMouseInRegion(int i, int j, int k, int l, double d, double e) {
        int m = this.x;
        int n = this.y;
        d -= m;
        e -= n;
        return d >= i - 1 && d < i + k + 1 && e >= j - 1 && e < j + l + 1;
    }

    protected void clickSlot(InventorySlot inventorySlot, int i, int j, ActionType actionType) {
        if (inventorySlot != null) {
            i = inventorySlot.index;
        }

        this.minecraft.interactionManager.clickSlot(this.menu.networkId, i, j, actionType, this.minecraft.player);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (super.keyPressed(i, j, k)) {
            return true;
        }

        if (i == 256 || this.minecraft.options.inventoryKey.matches(i, j)) {
            this.minecraft.player.closeMenu();
        }

        this.moveHoveredSlotToHotbar(i, j);
        if (this.hoveredSlot != null && this.hoveredSlot.hasItem()) {
            if (this.minecraft.options.pickItemKey.matches(i, j)) {
                this.clickSlot(this.hoveredSlot, this.hoveredSlot.index, 0, ActionType.CLONE);
            } else if (this.minecraft.options.dropKey.matches(i, j)) {
                this.clickSlot(this.hoveredSlot, this.hoveredSlot.index, isControlDown() ? 1 : 0, ActionType.THROW);
            }
        }

        return true;
    }

    protected boolean moveHoveredSlotToHotbar(int i, int j) {
        if (this.minecraft.player.inventory.getCursorItem().isEmpty() && this.hoveredSlot != null) {
            for (int k = 0; k < 9; k++) {
                if (this.minecraft.options.hotbarKeyBindings[k].matches(i, j)) {
                    this.clickSlot(this.hoveredSlot, this.hoveredSlot.index, k, ActionType.SWAP);
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public void removed() {
        if (this.minecraft.player != null) {
            this.menu.close(this.minecraft.player);
        }
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.minecraft.player.isAlive() || this.minecraft.player.removed) {
            this.minecraft.player.closeMenu();
        }
    }

    @Override
    public T m_6059588() {
        return this.menu;
    }
}

