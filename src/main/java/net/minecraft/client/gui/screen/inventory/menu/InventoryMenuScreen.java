package net.minecraft.client.gui.screen.inventory.menu;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.entity.mob.player.PlayerInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class InventoryMenuScreen extends Screen {
    protected static ItemRenderer itemRenderer = new ItemRenderer();
    protected int backgroundWidth = 176;
    protected int backgroundHeight = 166;
    public InventoryMenu menu;
    protected int x;
    protected int y;
    private InventorySlot hoveredSlot;
    private InventorySlot touchDragSlotStart = null;
    private boolean touchIsRightClickDrag = false;
    private ItemStack touchDraggedItem = null;
    private int touchDropX = 0;
    private int touchDropY = 0;
    private InventorySlot touchDropOriginSlot = null;
    private long touchDropTime = 0L;
    private ItemStack touchDropReturningItem = null;
    private InventorySlot draggedInvSlot = null;
    private long touchDropTimer = 0L;
    protected final Set draggedInvSlots = new HashSet();
    protected boolean isDraggingItem;
    private int clickDragMode = 0;
    private int clickDragButton = 0;
    private boolean cancelNextMouseRelease = false;
    private int draggedItemRemainder;
    private long lastButtonClickTime = 0L;
    private InventorySlot clickedInvSlot = null;
    private int lastClickedButton = 0;
    private boolean isDoubleClicking;
    private ItemStack shiftClickedItem = null;

    public InventoryMenuScreen(InventoryMenu var1) {
        this.menu = var1;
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
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        int var4 = this.x;
        int var5 = this.y;
        this.renderMenuBackground(var3, var1, var2);
        GL11.glDisable(32826);
        Lighting.turnOff();
        GL11.glDisable(2896);
        GL11.glDisable(2929);
        super.render(var1, var2, var3);
        Lighting.turnOnGui();
        GL11.glPushMatrix();
        GL11.glTranslatef(var4, var5, 0.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(32826);
        this.hoveredSlot = null;
        short var6 = 240;
        short var7 = 240;
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var6 / 1.0F, var7 / 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        for (int var13 = 0; var13 < this.menu.slots.size(); var13++) {
            InventorySlot var15 = (InventorySlot)this.menu.slots.get(var13);
            this.renderSlot(var15);
            if (this.isMouseOverSlot(var15, var1, var2)) {
                this.hoveredSlot = var15;
                GL11.glDisable(2896);
                GL11.glDisable(2929);
                int var8 = var15.x;
                int var9 = var15.y;
                this.fillGradient(var8, var9, var8 + 16, var9 + 16, -2130706433, -2130706433);
                GL11.glEnable(2896);
                GL11.glEnable(2929);
            }
        }

        this.renderLabels(var1, var2);
        PlayerInventory var14 = this.minecraft.player.inventory;
        ItemStack var16 = this.touchDraggedItem == null ? var14.getCursorItem() : this.touchDraggedItem;
        if (var16 != null) {
            byte var17 = 8;
            int var20 = this.touchDraggedItem == null ? 8 : 16;
            String var10 = null;
            if (this.touchDraggedItem != null && this.touchIsRightClickDrag) {
                var16 = var16.copy();
                var16.size = MathHelper.ceil(var16.size / 2.0F);
            } else if (this.isDraggingItem && this.draggedInvSlots.size() > 1) {
                var16 = var16.copy();
                var16.size = this.draggedItemRemainder;
                if (var16.size == 0) {
                    var10 = "" + Formatting.YELLOW + "0";
                }
            }

            this.drawItem(var16, var1 - var4 - var17, var2 - var5 - var20, var10);
        }

        if (this.touchDropReturningItem != null) {
            float var18 = (float)(Minecraft.getTime() - this.touchDropTime) / 100.0F;
            if (var18 >= 1.0F) {
                var18 = 1.0F;
                this.touchDropReturningItem = null;
            }

            int var21 = this.touchDropOriginSlot.x - this.touchDropX;
            int var22 = this.touchDropOriginSlot.y - this.touchDropY;
            int var11 = this.touchDropX + (int)(var21 * var18);
            int var12 = this.touchDropY + (int)(var22 * var18);
            this.drawItem(this.touchDropReturningItem, var11, var12, null);
        }

        if (var14.getCursorItem() == null && this.hoveredSlot != null && this.hoveredSlot.hasItem()) {
            ItemStack var19 = this.hoveredSlot.getItem();
            this.renderTooltip(var19, var1 - var4 + 8, var2 - var5 + 8);
        }

        GL11.glPopMatrix();
        GL11.glEnable(2896);
        GL11.glEnable(2929);
        Lighting.turnOn();
    }

    private void drawItem(ItemStack var1, int var2, int var3, String var4) {
        GL11.glTranslatef(0.0F, 0.0F, 32.0F);
        this.drawOffset = 200.0F;
        itemRenderer.zOffset = 200.0F;
        itemRenderer.renderGuiItemWithEnchantmentGlint(this.textRenderer, this.minecraft.textureManager, var1, var2, var3);
        itemRenderer.renderGuiItemDecoration(this.textRenderer, this.minecraft.textureManager, var1, var2, var3 - (this.touchDraggedItem == null ? 0 : 8), var4);
        this.drawOffset = 0.0F;
        itemRenderer.zOffset = 0.0F;
    }

    protected void renderTooltip(ItemStack var1, int var2, int var3) {
        GL11.glDisable(32826);
        Lighting.turnOff();
        GL11.glDisable(2896);
        GL11.glDisable(2929);
        List var4 = var1.getTooltip(this.minecraft.player, this.minecraft.options.advancedItemTooltips);
        if (!var4.isEmpty()) {
            int var5 = 0;

            for (int var6 = 0; var6 < var4.size(); var6++) {
                int var7 = this.textRenderer.getWidth((String)var4.get(var6));
                if (var7 > var5) {
                    var5 = var7;
                }
            }

            int var15 = var2 + 12;
            int var16 = var3 - 12;
            int var8 = var5;
            int var9 = 8;
            if (var4.size() > 1) {
                var9 += 2 + (var4.size() - 1) * 10;
            }

            if (this.y + var16 + var9 + 6 > this.height) {
                var16 = this.height - var9 - this.y - 6;
            }

            this.drawOffset = 300.0F;
            itemRenderer.zOffset = 300.0F;
            int var10 = -267386864;
            this.fillGradient(var15 - 3, var16 - 4, var15 + var8 + 3, var16 - 3, var10, var10);
            this.fillGradient(var15 - 3, var16 + var9 + 3, var15 + var8 + 3, var16 + var9 + 4, var10, var10);
            this.fillGradient(var15 - 3, var16 - 3, var15 + var8 + 3, var16 + var9 + 3, var10, var10);
            this.fillGradient(var15 - 4, var16 - 3, var15 - 3, var16 + var9 + 3, var10, var10);
            this.fillGradient(var15 + var8 + 3, var16 - 3, var15 + var8 + 4, var16 + var9 + 3, var10, var10);
            int var11 = 1347420415;
            int var12 = (var11 & 16711422) >> 1 | var11 & 0xFF000000;
            this.fillGradient(var15 - 3, var16 - 3 + 1, var15 - 3 + 1, var16 + var9 + 3 - 1, var11, var12);
            this.fillGradient(var15 + var8 + 2, var16 - 3 + 1, var15 + var8 + 3, var16 + var9 + 3 - 1, var11, var12);
            this.fillGradient(var15 - 3, var16 - 3, var15 + var8 + 3, var16 - 3 + 1, var11, var11);
            this.fillGradient(var15 - 3, var16 + var9 + 2, var15 + var8 + 3, var16 + var9 + 3, var12, var12);

            for (int var13 = 0; var13 < var4.size(); var13++) {
                String var14 = (String)var4.get(var13);
                if (var13 == 0) {
                    var14 = "§" + Integer.toHexString(var1.getRarity().formatting) + var14;
                } else {
                    var14 = Formatting.GRAY + var14;
                }

                this.textRenderer.drawWithShadow(var14, var15, var16, -1);
                if (var13 == 0) {
                    var16 += 2;
                }

                var16 += 10;
            }

            this.drawOffset = 0.0F;
            itemRenderer.zOffset = 0.0F;
        }
    }

    protected void renderTooltip(String var1, int var2, int var3) {
        GL11.glDisable(32826);
        Lighting.turnOff();
        GL11.glDisable(2896);
        GL11.glDisable(2929);
        int var4 = this.textRenderer.getWidth(var1);
        int var5 = var2 + 12;
        int var6 = var3 - 12;
        int var7 = var4;
        byte var8 = 8;
        this.drawOffset = 300.0F;
        itemRenderer.zOffset = 300.0F;
        int var9 = -267386864;
        this.fillGradient(var5 - 3, var6 - 4, var5 + var7 + 3, var6 - 3, var9, var9);
        this.fillGradient(var5 - 3, var6 + var8 + 3, var5 + var7 + 3, var6 + var8 + 4, var9, var9);
        this.fillGradient(var5 - 3, var6 - 3, var5 + var7 + 3, var6 + var8 + 3, var9, var9);
        this.fillGradient(var5 - 4, var6 - 3, var5 - 3, var6 + var8 + 3, var9, var9);
        this.fillGradient(var5 + var7 + 3, var6 - 3, var5 + var7 + 4, var6 + var8 + 3, var9, var9);
        int var10 = 1347420415;
        int var11 = (var10 & 16711422) >> 1 | var10 & 0xFF000000;
        this.fillGradient(var5 - 3, var6 - 3 + 1, var5 - 3 + 1, var6 + var8 + 3 - 1, var10, var11);
        this.fillGradient(var5 + var7 + 2, var6 - 3 + 1, var5 + var7 + 3, var6 + var8 + 3 - 1, var10, var11);
        this.fillGradient(var5 - 3, var6 - 3, var5 + var7 + 3, var6 - 3 + 1, var10, var10);
        this.fillGradient(var5 - 3, var6 + var8 + 2, var5 + var7 + 3, var6 + var8 + 3, var11, var11);
        this.textRenderer.drawWithShadow(var1, var5, var6, -1);
        this.drawOffset = 0.0F;
        itemRenderer.zOffset = 0.0F;
        GL11.glEnable(2896);
        GL11.glEnable(2929);
        Lighting.turnOn();
        GL11.glEnable(32826);
    }

    protected void renderLabels(int var1, int var2) {
    }

    protected abstract void renderMenuBackground(float f, int i, int j);

    private void renderSlot(InventorySlot var1) {
        int var2 = var1.x;
        int var3 = var1.y;
        ItemStack var4 = var1.getItem();
        boolean var5 = false;
        boolean var6 = var1 == this.touchDragSlotStart && this.touchDraggedItem != null && !this.touchIsRightClickDrag;
        ItemStack var7 = this.minecraft.player.inventory.getCursorItem();
        String var8 = null;
        if (var1 == this.touchDragSlotStart && this.touchDraggedItem != null && this.touchIsRightClickDrag && var4 != null) {
            var4 = var4.copy();
            var4.size /= 2;
        } else if (this.isDraggingItem && this.draggedInvSlots.contains(var1) && var7 != null) {
            if (this.draggedInvSlots.size() == 1) {
                return;
            }

            if (InventoryMenu.canClickDragInto(var1, var7, true) && this.menu.canClickDragInto(var1)) {
                var4 = var7.copy();
                var5 = true;
                InventoryMenu.updateClickDragStackSize(this.draggedInvSlots, this.clickDragMode, var4, var1.getItem() == null ? 0 : var1.getItem().size);
                if (var4.size > var4.getMaxSize()) {
                    var8 = Formatting.YELLOW + "" + var4.getMaxSize();
                    var4.size = var4.getMaxSize();
                }

                if (var4.size > var1.getMaxStackSize()) {
                    var8 = Formatting.YELLOW + "" + var1.getMaxStackSize();
                    var4.size = var1.getMaxStackSize();
                }
            } else {
                this.draggedInvSlots.remove(var1);
                this.updateDraggedStackRemainder();
            }
        }

        this.drawOffset = 100.0F;
        itemRenderer.zOffset = 100.0F;
        if (var4 == null) {
            Sprite var9 = var1.getTexture();
            if (var9 != null) {
                GL11.glDisable(2896);
                this.minecraft.textureManager.bind("/gui/items.png");
                this.drawSprite(var2, var3, var9, 16, 16);
                GL11.glEnable(2896);
                var6 = true;
            }
        }

        if (!var6) {
            if (var5) {
                fill(var2, var3, var2 + 16, var3 + 16, -2130706433);
            }

            GL11.glEnable(2929);
            itemRenderer.renderGuiItemWithEnchantmentGlint(this.textRenderer, this.minecraft.textureManager, var4, var2, var3);
            itemRenderer.renderGuiItemDecoration(this.textRenderer, this.minecraft.textureManager, var4, var2, var3, var8);
        }

        itemRenderer.zOffset = 0.0F;
        this.drawOffset = 0.0F;
    }

    private void updateDraggedStackRemainder() {
        ItemStack var1 = this.minecraft.player.inventory.getCursorItem();
        if (var1 != null && this.isDraggingItem) {
            this.draggedItemRemainder = var1.size;

            for (InventorySlot var3 : this.draggedInvSlots) {
                ItemStack var4 = var1.copy();
                int var5 = var3.getItem() == null ? 0 : var3.getItem().size;
                InventoryMenu.updateClickDragStackSize(this.draggedInvSlots, this.clickDragMode, var4, var5);
                if (var4.size > var4.getMaxSize()) {
                    var4.size = var4.getMaxSize();
                }

                if (var4.size > var3.getMaxStackSize()) {
                    var4.size = var3.getMaxStackSize();
                }

                this.draggedItemRemainder = this.draggedItemRemainder - (var4.size - var5);
            }
        }
    }

    private InventorySlot getSlot(int var1, int var2) {
        for (int var3 = 0; var3 < this.menu.slots.size(); var3++) {
            InventorySlot var4 = (InventorySlot)this.menu.slots.get(var3);
            if (this.isMouseOverSlot(var4, var1, var2)) {
                return var4;
            }
        }

        return null;
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        boolean var4 = var3 == this.minecraft.options.pickItemKey.keyCode + 100;
        InventorySlot var5 = this.getSlot(var1, var2);
        long var6 = Minecraft.getTime();
        this.isDoubleClicking = this.clickedInvSlot == var5 && var6 - this.lastButtonClickTime < 250L && this.lastClickedButton == var3;
        this.cancelNextMouseRelease = false;
        if (var3 == 0 || var3 == 1 || var4) {
            int var8 = this.x;
            int var9 = this.y;
            boolean var10 = var1 < var8 || var2 < var9 || var1 >= var8 + this.backgroundWidth || var2 >= var9 + this.backgroundHeight;
            int var11 = -1;
            if (var5 != null) {
                var11 = var5.index;
            }

            if (var10) {
                var11 = -999;
            }

            if (this.minecraft.options.touchscreen && var10 && this.minecraft.player.inventory.getCursorItem() == null) {
                this.minecraft.openScreen(null);
                return;
            }

            if (var11 != -1) {
                if (this.minecraft.options.touchscreen) {
                    if (var5 != null && var5.hasItem()) {
                        this.touchDragSlotStart = var5;
                        this.touchDraggedItem = null;
                        this.touchIsRightClickDrag = var3 == 1;
                    } else {
                        this.touchDragSlotStart = null;
                    }
                } else if (!this.isDraggingItem) {
                    if (this.minecraft.player.inventory.getCursorItem() == null) {
                        if (var3 == this.minecraft.options.pickItemKey.keyCode + 100) {
                            this.clickSlot(var5, var11, var3, 3);
                        } else {
                            boolean var12 = var11 != -999 && (Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54));
                            byte var13 = 0;
                            if (var12) {
                                this.shiftClickedItem = var5 != null && var5.hasItem() ? var5.getItem() : null;
                                var13 = 1;
                            } else if (var11 == -999) {
                                var13 = 4;
                            }

                            this.clickSlot(var5, var11, var3, var13);
                        }

                        this.cancelNextMouseRelease = true;
                    } else {
                        this.isDraggingItem = true;
                        this.clickDragButton = var3;
                        this.draggedInvSlots.clear();
                        if (var3 == 0) {
                            this.clickDragMode = 0;
                        } else if (var3 == 1) {
                            this.clickDragMode = 1;
                        }
                    }
                }
            }
        }

        this.clickedInvSlot = var5;
        this.lastButtonClickTime = var6;
        this.lastClickedButton = var3;
    }

    @Override
    protected void mouseDragged(int var1, int var2, int var3, long var4) {
        InventorySlot var6 = this.getSlot(var1, var2);
        ItemStack var7 = this.minecraft.player.inventory.getCursorItem();
        if (this.touchDragSlotStart != null && this.minecraft.options.touchscreen) {
            if (var3 == 0 || var3 == 1) {
                if (this.touchDraggedItem == null) {
                    if (var6 != this.touchDragSlotStart) {
                        this.touchDraggedItem = this.touchDragSlotStart.getItem().copy();
                    }
                } else if (this.touchDraggedItem.size > 1 && var6 != null && InventoryMenu.canClickDragInto(var6, this.touchDraggedItem, false)) {
                    long var8 = Minecraft.getTime();
                    if (this.draggedInvSlot == var6) {
                        if (var8 - this.touchDropTimer > 500L) {
                            this.clickSlot(this.touchDragSlotStart, this.touchDragSlotStart.index, 0, 0);
                            this.clickSlot(var6, var6.index, 1, 0);
                            this.clickSlot(this.touchDragSlotStart, this.touchDragSlotStart.index, 0, 0);
                            this.touchDropTimer = var8 + 750L;
                            this.touchDraggedItem.size--;
                        }
                    } else {
                        this.draggedInvSlot = var6;
                        this.touchDropTimer = var8;
                    }
                }
            }
        } else if (this.isDraggingItem
            && var6 != null
            && var7 != null
            && var7.size > this.draggedInvSlots.size()
            && InventoryMenu.canClickDragInto(var6, var7, true)
            && var6.isItemAllowed(var7)
            && this.menu.canClickDragInto(var6)) {
            this.draggedInvSlots.add(var6);
            this.updateDraggedStackRemainder();
        }
    }

    @Override
    protected void mouseReleased(int var1, int var2, int var3) {
        InventorySlot var4 = this.getSlot(var1, var2);
        int var5 = this.x;
        int var6 = this.y;
        boolean var7 = var1 < var5 || var2 < var6 || var1 >= var5 + this.backgroundWidth || var2 >= var6 + this.backgroundHeight;
        int var8 = -1;
        if (var4 != null) {
            var8 = var4.index;
        }

        if (var7) {
            var8 = -999;
        }

        if (this.isDoubleClicking && var4 != null && var3 == 0 && this.menu.canRemoveForPickupAll(null, var4)) {
            if (isShiftDown()) {
                if (var4 != null && var4.inventory != null && this.shiftClickedItem != null) {
                    for (InventorySlot var14 : this.menu.slots) {
                        if (var14 != null
                            && var14.canPickUp(this.minecraft.player)
                            && var14.hasItem()
                            && var14.inventory == var4.inventory
                            && InventoryMenu.canClickDragInto(var14, this.shiftClickedItem, true)) {
                            this.clickSlot(var14, var14.index, var3, 1);
                        }
                    }
                }
            } else {
                this.clickSlot(var4, var8, var3, 6);
            }

            this.isDoubleClicking = false;
            this.lastButtonClickTime = 0L;
        } else {
            if (this.isDraggingItem && this.clickDragButton != var3) {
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
                if (var3 == 0 || var3 == 1) {
                    if (this.touchDraggedItem == null && var4 != this.touchDragSlotStart) {
                        this.touchDraggedItem = this.touchDragSlotStart.getItem();
                    }

                    boolean var12 = InventoryMenu.canClickDragInto(var4, this.touchDraggedItem, false);
                    if (var8 != -1 && this.touchDraggedItem != null && var12) {
                        this.clickSlot(this.touchDragSlotStart, this.touchDragSlotStart.index, var3, 0);
                        this.clickSlot(var4, var8, 0, 0);
                        if (this.minecraft.player.inventory.getCursorItem() != null) {
                            this.clickSlot(this.touchDragSlotStart, this.touchDragSlotStart.index, var3, 0);
                            this.touchDropX = var1 - var5;
                            this.touchDropY = var2 - var6;
                            this.touchDropOriginSlot = this.touchDragSlotStart;
                            this.touchDropReturningItem = this.touchDraggedItem;
                            this.touchDropTime = Minecraft.getTime();
                        } else {
                            this.touchDropReturningItem = null;
                        }
                    } else if (this.touchDraggedItem != null) {
                        this.touchDropX = var1 - var5;
                        this.touchDropY = var2 - var6;
                        this.touchDropOriginSlot = this.touchDragSlotStart;
                        this.touchDropReturningItem = this.touchDraggedItem;
                        this.touchDropTime = Minecraft.getTime();
                    }

                    this.touchDraggedItem = null;
                    this.touchDragSlotStart = null;
                }
            } else if (this.isDraggingItem && !this.draggedInvSlots.isEmpty()) {
                this.clickSlot(null, -999, InventoryMenu.packClickData(0, this.clickDragMode), 5);

                for (InventorySlot var10 : this.draggedInvSlots) {
                    this.clickSlot(var10, var10.index, InventoryMenu.packClickData(1, this.clickDragMode), 5);
                }

                this.clickSlot(null, -999, InventoryMenu.packClickData(2, this.clickDragMode), 5);
            } else if (this.minecraft.player.inventory.getCursorItem() != null) {
                if (var3 == this.minecraft.options.pickItemKey.keyCode + 100) {
                    this.clickSlot(var4, var8, var3, 3);
                } else {
                    boolean var9 = var8 != -999 && (Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54));
                    if (var9) {
                        this.shiftClickedItem = var4 != null && var4.hasItem() ? var4.getItem() : null;
                    }

                    this.clickSlot(var4, var8, var3, var9 ? 1 : 0);
                }
            }
        }

        if (this.minecraft.player.inventory.getCursorItem() == null) {
            this.lastButtonClickTime = 0L;
        }

        this.isDraggingItem = false;
    }

    private boolean isMouseOverSlot(InventorySlot var1, int var2, int var3) {
        return this.isMouseInRegion(var1.x, var1.y, 16, 16, var2, var3);
    }

    protected boolean isMouseInRegion(int var1, int var2, int var3, int var4, int var5, int var6) {
        int var7 = this.x;
        int var8 = this.y;
        var5 -= var7;
        var6 -= var8;
        return var5 >= var1 - 1 && var5 < var1 + var3 + 1 && var6 >= var2 - 1 && var6 < var2 + var4 + 1;
    }

    protected void clickSlot(InventorySlot var1, int var2, int var3, int var4) {
        if (var1 != null) {
            var2 = var1.index;
        }

        this.minecraft.interactionManager.clickSlot(this.menu.networkId, var2, var3, var4, this.minecraft.player);
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (var2 == 1 || var2 == this.minecraft.options.inventoryKey.keyCode) {
            this.minecraft.player.closeMenu();
        }

        this.moveHoveredSlotToHotbar(var2);
        if (this.hoveredSlot != null && this.hoveredSlot.hasItem()) {
            if (var2 == this.minecraft.options.pickItemKey.keyCode) {
                this.clickSlot(this.hoveredSlot, this.hoveredSlot.index, 0, 3);
            } else if (var2 == this.minecraft.options.dropKey.keyCode) {
                this.clickSlot(this.hoveredSlot, this.hoveredSlot.index, isControlDown() ? 1 : 0, 4);
            }
        }
    }

    protected boolean moveHoveredSlotToHotbar(int var1) {
        if (this.minecraft.player.inventory.getCursorItem() == null && this.hoveredSlot != null) {
            for (int var2 = 0; var2 < 9; var2++) {
                if (var1 == 2 + var2) {
                    this.clickSlot(this.hoveredSlot, this.hoveredSlot.index, var2, 2);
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

