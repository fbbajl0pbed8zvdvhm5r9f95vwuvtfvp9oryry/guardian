package net.minecraft.client.gui.screen.inventory.menu;

import com.google.common.collect.Sets;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.ActionType;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public abstract class InventoryMenuScreen extends Screen {
    public static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/inventory.png");
    protected int backgroundWidth = 176;
    protected int backgroundHeight = 166;
    public InventoryMenu menu;
    protected int x;
    protected int y;
    private InventorySlot hoveredSlot;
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

    public InventoryMenuScreen(InventoryMenu inventoryMenu) {
        this.menu = inventoryMenu;
        this.cancelNextMouseRelease = true;
    }

    @Override
    public void init() {
        super.init();
        this.minecraft.player.menu = this.menu;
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
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, 240.0F, 240.0F);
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
            float g = (float)(Minecraft.getTime() - this.touchDropTime) / 100.0F;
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

    private InventorySlot getSlot(int i, int j) {
        for (int k = 0; k < this.menu.slots.size(); k++) {
            InventorySlot inventorySlot = this.menu.slots.get(k);
            if (this.isMouseOverSlot(inventorySlot, i, j) && inventorySlot.isActive()) {
                return inventorySlot;
            }
        }

        return null;
    }

    @Override
    protected void mouseClicked(int i, int j, int k) {
        super.mouseClicked(i, j, k);
        boolean bl = k == this.minecraft.options.pickItemKey.getKeyCode() + 100;
        InventorySlot inventorySlot = this.getSlot(i, j);
        long l = Minecraft.getTime();
        this.isDoubleClicking = this.clickedInvSlot == inventorySlot && l - this.lastButtonClickTime < 250L && this.lastClickedButton == k;
        this.cancelNextMouseRelease = false;
        if (k == 0 || k == 1 || bl) {
            int m = this.x;
            int n = this.y;
            boolean bl2 = this.hasClickedOutside(i, j, m, n);
            int o = -1;
            if (inventorySlot != null) {
                o = inventorySlot.index;
            }

            if (bl2) {
                o = -999;
            }

            if (this.minecraft.options.touchscreen && bl2 && this.minecraft.player.inventory.getCursorItem().isEmpty()) {
                this.minecraft.openScreen(null);
                return;
            }

            if (o != -1) {
                if (this.minecraft.options.touchscreen) {
                    if (inventorySlot != null && inventorySlot.hasItem()) {
                        this.touchDragSlotStart = inventorySlot;
                        this.touchDraggedItem = ItemStack.EMPTY;
                        this.touchIsRightClickDrag = k == 1;
                    } else {
                        this.touchDragSlotStart = null;
                    }
                } else if (!this.isDraggingItem) {
                    if (this.minecraft.player.inventory.getCursorItem().isEmpty()) {
                        if (k == this.minecraft.options.pickItemKey.getKeyCode() + 100) {
                            this.clickSlot(inventorySlot, o, k, ActionType.CLONE);
                        } else {
                            boolean bl3 = o != -999 && (Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54));
                            ActionType actionType = ActionType.PICKUP;
                            if (bl3) {
                                this.shiftClickedItem = inventorySlot != null && inventorySlot.hasItem() ? inventorySlot.getItem().copy() : ItemStack.EMPTY;
                                actionType = ActionType.QUICK_MOVE;
                            } else if (o == -999) {
                                actionType = ActionType.THROW;
                            }

                            this.clickSlot(inventorySlot, o, k, actionType);
                        }

                        this.cancelNextMouseRelease = true;
                    } else {
                        this.isDraggingItem = true;
                        this.clickDragButton = k;
                        this.draggedInvSlots.clear();
                        if (k == 0) {
                            this.clickDragMode = 0;
                        } else if (k == 1) {
                            this.clickDragMode = 1;
                        } else if (k == this.minecraft.options.pickItemKey.getKeyCode() + 100) {
                            this.clickDragMode = 2;
                        }
                    }
                }
            }
        }

        this.clickedInvSlot = inventorySlot;
        this.lastButtonClickTime = l;
        this.lastClickedButton = k;
    }

    protected boolean hasClickedOutside(int i, int j, int k, int l) {
        return i < k || j < l || i >= k + this.backgroundWidth || j >= l + this.backgroundHeight;
    }

    @Override
    protected void mouseDragged(int i, int j, int k, long l) {
        InventorySlot inventorySlot = this.getSlot(i, j);
        ItemStack itemStack = this.minecraft.player.inventory.getCursorItem();
        if (this.touchDragSlotStart != null && this.minecraft.options.touchscreen) {
            if (k == 0 || k == 1) {
                if (this.touchDraggedItem.isEmpty()) {
                    if (inventorySlot != this.touchDragSlotStart && !this.touchDragSlotStart.getItem().isEmpty()) {
                        this.touchDraggedItem = this.touchDragSlotStart.getItem().copy();
                    }
                } else if (this.touchDraggedItem.getSize() > 1
                    && inventorySlot != null
                    && InventoryMenu.canClickDragInto(inventorySlot, this.touchDraggedItem, false)) {
                    long m = Minecraft.getTime();
                    if (this.draggedInvSlot == inventorySlot) {
                        if (m - this.touchDropTimer > 500L) {
                            this.clickSlot(this.touchDragSlotStart, this.touchDragSlotStart.index, 0, ActionType.PICKUP);
                            this.clickSlot(inventorySlot, inventorySlot.index, 1, ActionType.PICKUP);
                            this.clickSlot(this.touchDragSlotStart, this.touchDragSlotStart.index, 0, ActionType.PICKUP);
                            this.touchDropTimer = m + 750L;
                            this.touchDraggedItem.decrease(1);
                        }
                    } else {
                        this.draggedInvSlot = inventorySlot;
                        this.touchDropTimer = m;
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
    }

    @Override
    protected void mouseReleased(int i, int j, int k) {
        InventorySlot inventorySlot = this.getSlot(i, j);
        int l = this.x;
        int m = this.y;
        boolean bl = this.hasClickedOutside(i, j, l, m);
        int n = -1;
        if (inventorySlot != null) {
            n = inventorySlot.index;
        }

        if (bl) {
            n = -999;
        }

        if (this.isDoubleClicking && inventorySlot != null && k == 0 && this.menu.canRemoveForPickupAll(ItemStack.EMPTY, inventorySlot)) {
            if (isShiftDown()) {
                if (!this.shiftClickedItem.isEmpty()) {
                    for (InventorySlot inventorySlot2 : this.menu.slots) {
                        if (inventorySlot2 != null
                            && inventorySlot2.canPickUp(this.minecraft.player)
                            && inventorySlot2.hasItem()
                            && inventorySlot2.inventory == inventorySlot.inventory
                            && InventoryMenu.canClickDragInto(inventorySlot2, this.shiftClickedItem, true)) {
                            this.clickSlot(inventorySlot2, inventorySlot2.index, k, ActionType.QUICK_MOVE);
                        }
                    }
                }
            } else {
                this.clickSlot(inventorySlot, n, k, ActionType.PICKUP_ALL);
            }

            this.isDoubleClicking = false;
            this.lastButtonClickTime = 0L;
        } else {
            if (this.isDraggingItem && this.clickDragButton != k) {
                this.isDraggingItem = false;
                this.draggedInvSlots.clear();
                this.cancelNextMouseRelease = true;
                return;
            }

            if (this.cancelNextMouseRelease) {
                this.cancelNextMouseRelease = false;
                return;
            }

            if (this.touchDragSlotStart != null && this.minecraft.options.touchscreen) {
                if (k == 0 || k == 1) {
                    if (this.touchDraggedItem.isEmpty() && inventorySlot != this.touchDragSlotStart) {
                        this.touchDraggedItem = this.touchDragSlotStart.getItem();
                    }

                    boolean bl2 = InventoryMenu.canClickDragInto(inventorySlot, this.touchDraggedItem, false);
                    if (n != -1 && !this.touchDraggedItem.isEmpty() && bl2) {
                        this.clickSlot(this.touchDragSlotStart, this.touchDragSlotStart.index, k, ActionType.PICKUP);
                        this.clickSlot(inventorySlot, n, 0, ActionType.PICKUP);
                        if (this.minecraft.player.inventory.getCursorItem().isEmpty()) {
                            this.touchDropReturningItem = ItemStack.EMPTY;
                        } else {
                            this.clickSlot(this.touchDragSlotStart, this.touchDragSlotStart.index, k, ActionType.PICKUP);
                            this.touchDropX = i - l;
                            this.touchDropY = j - m;
                            this.touchDropOriginSlot = this.touchDragSlotStart;
                            this.touchDropReturningItem = this.touchDraggedItem;
                            this.touchDropTime = Minecraft.getTime();
                        }
                    } else if (!this.touchDraggedItem.isEmpty()) {
                        this.touchDropX = i - l;
                        this.touchDropY = j - m;
                        this.touchDropOriginSlot = this.touchDragSlotStart;
                        this.touchDropReturningItem = this.touchDraggedItem;
                        this.touchDropTime = Minecraft.getTime();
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
                if (k == this.minecraft.options.pickItemKey.getKeyCode() + 100) {
                    this.clickSlot(inventorySlot, n, k, ActionType.CLONE);
                } else {
                    boolean bl3 = n != -999 && (Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54));
                    if (bl3) {
                        this.shiftClickedItem = inventorySlot != null && inventorySlot.hasItem() ? inventorySlot.getItem().copy() : ItemStack.EMPTY;
                    }

                    this.clickSlot(inventorySlot, n, k, bl3 ? ActionType.QUICK_MOVE : ActionType.PICKUP);
                }
            }
        }

        if (this.minecraft.player.inventory.getCursorItem().isEmpty()) {
            this.lastButtonClickTime = 0L;
        }

        this.isDraggingItem = false;
    }

    private boolean isMouseOverSlot(InventorySlot inventorySlot, int i, int j) {
        return this.isMouseInRegion(inventorySlot.x, inventorySlot.y, 16, 16, i, j);
    }

    protected boolean isMouseInRegion(int i, int j, int k, int l, int m, int n) {
        int o = this.x;
        int p = this.y;
        m -= o;
        n -= p;
        return m >= i - 1 && m < i + k + 1 && n >= j - 1 && n < j + l + 1;
    }

    protected void clickSlot(InventorySlot inventorySlot, int i, int j, ActionType actionType) {
        if (inventorySlot != null) {
            i = inventorySlot.index;
        }

        this.minecraft.interactionManager.clickSlot(this.menu.networkId, i, j, actionType, this.minecraft.player);
    }

    @Override
    protected void keyPressed(char c, int i) {
        if (i == 1 || i == this.minecraft.options.inventoryKey.getKeyCode()) {
            this.minecraft.player.closeMenu();
        }

        this.moveHoveredSlotToHotbar(i);
        if (this.hoveredSlot != null && this.hoveredSlot.hasItem()) {
            if (i == this.minecraft.options.pickItemKey.getKeyCode()) {
                this.clickSlot(this.hoveredSlot, this.hoveredSlot.index, 0, ActionType.CLONE);
            } else if (i == this.minecraft.options.dropKey.getKeyCode()) {
                this.clickSlot(this.hoveredSlot, this.hoveredSlot.index, isControlDown() ? 1 : 0, ActionType.THROW);
            }
        }
    }

    protected boolean moveHoveredSlotToHotbar(int i) {
        if (this.minecraft.player.inventory.getCursorItem().isEmpty() && this.hoveredSlot != null) {
            for (int j = 0; j < 9; j++) {
                if (i == this.minecraft.options.hotbarKeyBindings[j].getKeyCode()) {
                    this.clickSlot(this.hoveredSlot, this.hoveredSlot.index, j, ActionType.SWAP);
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
}

