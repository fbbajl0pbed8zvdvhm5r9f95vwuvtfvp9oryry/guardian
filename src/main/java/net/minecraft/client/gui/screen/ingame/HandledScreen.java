package net.minecraft.client.gui.screen.ingame;

import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public abstract class HandledScreen extends Screen {
    protected static final Identifier INVENTORY_TEXTURE = new Identifier("textures/gui/container/inventory.png");
    protected int backgroundWidth = 176;
    protected int backgroundHeight = 166;
    public ScreenHandler screenHandler;
    protected int x;
    protected int y;
    private Slot focusedSlot;
    private Slot touchDragSlotStart;
    private boolean touchIsRightClickDrag;
    private ItemStack touchDragStack;
    private int touchDropX;
    private int touchDropY;
    private Slot touchDropOriginSlot;
    private long touchDropTime;
    private ItemStack touchDropReturningStack;
    private Slot touchHoveredSlot;
    private long touchDropTimer;
    protected final Set cursorDragSlots = Sets.newHashSet();
    protected boolean isCursorDragging;
    private int heldButtonType;
    private int heldButtonCode;
    private boolean cancelNextRelease;
    private int draggedStackRemainder;
    private long lastButtonClickTime;
    private Slot lastClickedSlot;
    private int lastClickedButton;
    private boolean isDoubleClicking;
    private ItemStack quickMovingStack;

    public HandledScreen(ScreenHandler var1) {
        this.screenHandler = var1;
        this.cancelNextRelease = true;
    }

    @Override
    public void init() {
        super.init();
        this.client.player.openScreenHandler = this.screenHandler;
        this.x = (this.width - this.backgroundWidth) / 2;
        this.y = (this.height - this.backgroundHeight) / 2;
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        int var4 = this.x;
        int var5 = this.y;
        this.drawBackground(var3, var1, var2);
        GlStateManager.disableRescaleNormal();
        DiffuseLighting.disable();
        GlStateManager.disableLighting();
        GlStateManager.disableDepthTest();
        super.render(var1, var2, var3);
        DiffuseLighting.enable();
        GlStateManager.pushMatrix();
        GlStateManager.translate(var4, var5, 0.0F);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableRescaleNormal();
        this.focusedSlot = null;
        short var6 = 240;
        short var7 = 240;
        GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var6 / 1.0F, var7 / 1.0F);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

        for (int var8 = 0; var8 < this.screenHandler.slots.size(); var8++) {
            Slot var9 = (Slot)this.screenHandler.slots.get(var8);
            this.drawSlot(var9);
            if (this.isPointOverSlot(var9, var1, var2) && var9.doDrawHoveringEffect()) {
                this.focusedSlot = var9;
                GlStateManager.disableLighting();
                GlStateManager.disableDepthTest();
                int var10 = var9.x;
                int var11 = var9.y;
                GlStateManager.colorMask(true, true, true, false);
                this.fillGradient(var10, var11, var10 + 16, var11 + 16, -2130706433, -2130706433);
                GlStateManager.colorMask(true, true, true, true);
                GlStateManager.enableLighting();
                GlStateManager.enableDepthTest();
            }
        }

        DiffuseLighting.disable();
        this.drawForeground(var1, var2);
        DiffuseLighting.enable();
        PlayerInventory var15 = this.client.player.inventory;
        ItemStack var16 = this.touchDragStack == null ? var15.getCursorStack() : this.touchDragStack;
        if (var16 != null) {
            byte var17 = 8;
            int var20 = this.touchDragStack == null ? 8 : 16;
            String var12 = null;
            if (this.touchDragStack != null && this.touchIsRightClickDrag) {
                var16 = var16.copy();
                var16.count = MathHelper.ceil(var16.count / 2.0F);
            } else if (this.isCursorDragging && this.cursorDragSlots.size() > 1) {
                var16 = var16.copy();
                var16.count = this.draggedStackRemainder;
                if (var16.count == 0) {
                    var12 = "" + Formatting.YELLOW + "0";
                }
            }

            this.drawItem(var16, var1 - var4 - var17, var2 - var5 - var20, var12);
        }

        if (this.touchDropReturningStack != null) {
            float var18 = (float)(MinecraftClient.getTime() - this.touchDropTime) / 100.0F;
            if (var18 >= 1.0F) {
                var18 = 1.0F;
                this.touchDropReturningStack = null;
            }

            int var21 = this.touchDropOriginSlot.x - this.touchDropX;
            int var22 = this.touchDropOriginSlot.y - this.touchDropY;
            int var13 = this.touchDropX + (int)(var21 * var18);
            int var14 = this.touchDropY + (int)(var22 * var18);
            this.drawItem(this.touchDropReturningStack, var13, var14, null);
        }

        GlStateManager.popMatrix();
        if (var15.getCursorStack() == null && this.focusedSlot != null && this.focusedSlot.hasStack()) {
            ItemStack var19 = this.focusedSlot.getStack();
            this.renderTooltip(var19, var1, var2);
        }

        GlStateManager.enableLighting();
        GlStateManager.enableDepthTest();
        DiffuseLighting.enableNormally();
    }

    private void drawItem(ItemStack var1, int var2, int var3, String var4) {
        GlStateManager.translate(0.0F, 0.0F, 32.0F);
        this.zOffset = 200.0F;
        this.itemRenderer.zOffset = 200.0F;
        this.itemRenderer.renderInGuiWithOverrides(var1, var2, var3);
        this.itemRenderer.renderGuiItemOverlay(this.textRenderer, var1, var2, var3 - (this.touchDragStack == null ? 0 : 8), var4);
        this.zOffset = 0.0F;
        this.itemRenderer.zOffset = 0.0F;
    }

    protected void drawForeground(int var1, int var2) {
    }

    protected abstract void drawBackground(float delta, int mouseX, int mouseY);

    private void drawSlot(Slot var1) {
        int var2 = var1.x;
        int var3 = var1.y;
        ItemStack var4 = var1.getStack();
        boolean var5 = false;
        boolean var6 = var1 == this.touchDragSlotStart && this.touchDragStack != null && !this.touchIsRightClickDrag;
        ItemStack var7 = this.client.player.inventory.getCursorStack();
        String var8 = null;
        if (var1 == this.touchDragSlotStart && this.touchDragStack != null && this.touchIsRightClickDrag && var4 != null) {
            var4 = var4.copy();
            var4.count /= 2;
        } else if (this.isCursorDragging && this.cursorDragSlots.contains(var1) && var7 != null) {
            if (this.cursorDragSlots.size() == 1) {
                return;
            }

            if (ScreenHandler.canInsertItemIntoSlot(var1, var7, true) && this.screenHandler.canInsertIntoSlot(var1)) {
                var4 = var7.copy();
                var5 = true;
                ScreenHandler.calculateStackSize(this.cursorDragSlots, this.heldButtonType, var4, var1.getStack() == null ? 0 : var1.getStack().count);
                if (var4.count > var4.getMaxCount()) {
                    var8 = Formatting.YELLOW + "" + var4.getMaxCount();
                    var4.count = var4.getMaxCount();
                }

                if (var4.count > var1.getMaxStackAmount(var4)) {
                    var8 = Formatting.YELLOW + "" + var1.getMaxStackAmount(var4);
                    var4.count = var1.getMaxStackAmount(var4);
                }
            } else {
                this.cursorDragSlots.remove(var1);
                this.calculateOffset();
            }
        }

        this.zOffset = 100.0F;
        this.itemRenderer.zOffset = 100.0F;
        if (var4 == null) {
            String var9 = var1.getBackgroundSprite();
            if (var9 != null) {
                Sprite var10 = this.client.getSpriteAtlasTexture().getSprite(var9);
                GlStateManager.disableLighting();
                this.client.getTextureManager().bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
                this.drawSprite(var2, var3, var10, 16, 16);
                GlStateManager.enableLighting();
                var6 = true;
            }
        }

        if (!var6) {
            if (var5) {
                fill(var2, var3, var2 + 16, var3 + 16, -2130706433);
            }

            GlStateManager.enableDepthTest();
            this.itemRenderer.renderInGuiWithOverrides(var4, var2, var3);
            this.itemRenderer.renderGuiItemOverlay(this.textRenderer, var4, var2, var3, var8);
        }

        this.itemRenderer.zOffset = 0.0F;
        this.zOffset = 0.0F;
    }

    private void calculateOffset() {
        ItemStack var1 = this.client.player.inventory.getCursorStack();
        if (var1 != null && this.isCursorDragging) {
            this.draggedStackRemainder = var1.count;

            for (Slot var3 : this.cursorDragSlots) {
                ItemStack var4 = var1.copy();
                int var5 = var3.getStack() == null ? 0 : var3.getStack().count;
                ScreenHandler.calculateStackSize(this.cursorDragSlots, this.heldButtonType, var4, var5);
                if (var4.count > var4.getMaxCount()) {
                    var4.count = var4.getMaxCount();
                }

                if (var4.count > var3.getMaxStackAmount(var4)) {
                    var4.count = var3.getMaxStackAmount(var4);
                }

                this.draggedStackRemainder = this.draggedStackRemainder - (var4.count - var5);
            }
        }
    }

    private Slot getSlotAt(int var1, int var2) {
        for (int var3 = 0; var3 < this.screenHandler.slots.size(); var3++) {
            Slot var4 = (Slot)this.screenHandler.slots.get(var3);
            if (this.isPointOverSlot(var4, var1, var2)) {
                return var4;
            }
        }

        return null;
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        boolean var4 = var3 == this.client.options.pickItemKey.getCode() + 100;
        Slot var5 = this.getSlotAt(var1, var2);
        long var6 = MinecraftClient.getTime();
        this.isDoubleClicking = this.lastClickedSlot == var5 && var6 - this.lastButtonClickTime < 250L && this.lastClickedButton == var3;
        this.cancelNextRelease = false;
        if (var3 == 0 || var3 == 1 || var4) {
            int var8 = this.x;
            int var9 = this.y;
            boolean var10 = var1 < var8 || var2 < var9 || var1 >= var8 + this.backgroundWidth || var2 >= var9 + this.backgroundHeight;
            int var11 = -1;
            if (var5 != null) {
                var11 = var5.id;
            }

            if (var10) {
                var11 = -999;
            }

            if (this.client.options.touchscreen && var10 && this.client.player.inventory.getCursorStack() == null) {
                this.client.setScreen(null);
                return;
            }

            if (var11 != -1) {
                if (this.client.options.touchscreen) {
                    if (var5 != null && var5.hasStack()) {
                        this.touchDragSlotStart = var5;
                        this.touchDragStack = null;
                        this.touchIsRightClickDrag = var3 == 1;
                    } else {
                        this.touchDragSlotStart = null;
                    }
                } else if (!this.isCursorDragging) {
                    if (this.client.player.inventory.getCursorStack() == null) {
                        if (var3 == this.client.options.pickItemKey.getCode() + 100) {
                            this.onMouseClick(var5, var11, var3, 3);
                        } else {
                            boolean var12 = var11 != -999 && (Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54));
                            byte var13 = 0;
                            if (var12) {
                                this.quickMovingStack = var5 != null && var5.hasStack() ? var5.getStack() : null;
                                var13 = 1;
                            } else if (var11 == -999) {
                                var13 = 4;
                            }

                            this.onMouseClick(var5, var11, var3, var13);
                        }

                        this.cancelNextRelease = true;
                    } else {
                        this.isCursorDragging = true;
                        this.heldButtonCode = var3;
                        this.cursorDragSlots.clear();
                        if (var3 == 0) {
                            this.heldButtonType = 0;
                        } else if (var3 == 1) {
                            this.heldButtonType = 1;
                        } else if (var3 == this.client.options.pickItemKey.getCode() + 100) {
                            this.heldButtonType = 2;
                        }
                    }
                }
            }
        }

        this.lastClickedSlot = var5;
        this.lastButtonClickTime = var6;
        this.lastClickedButton = var3;
    }

    @Override
    protected void mouseDragged(int var1, int var2, int var3, long var4) {
        Slot var6 = this.getSlotAt(var1, var2);
        ItemStack var7 = this.client.player.inventory.getCursorStack();
        if (this.touchDragSlotStart != null && this.client.options.touchscreen) {
            if (var3 == 0 || var3 == 1) {
                if (this.touchDragStack == null) {
                    if (var6 != this.touchDragSlotStart) {
                        this.touchDragStack = this.touchDragSlotStart.getStack().copy();
                    }
                } else if (this.touchDragStack.count > 1 && var6 != null && ScreenHandler.canInsertItemIntoSlot(var6, this.touchDragStack, false)) {
                    long var8 = MinecraftClient.getTime();
                    if (this.touchHoveredSlot == var6) {
                        if (var8 - this.touchDropTimer > 500L) {
                            this.onMouseClick(this.touchDragSlotStart, this.touchDragSlotStart.id, 0, 0);
                            this.onMouseClick(var6, var6.id, 1, 0);
                            this.onMouseClick(this.touchDragSlotStart, this.touchDragSlotStart.id, 0, 0);
                            this.touchDropTimer = var8 + 750L;
                            this.touchDragStack.count--;
                        }
                    } else {
                        this.touchHoveredSlot = var6;
                        this.touchDropTimer = var8;
                    }
                }
            }
        } else if (this.isCursorDragging
            && var6 != null
            && var7 != null
            && var7.count > this.cursorDragSlots.size()
            && ScreenHandler.canInsertItemIntoSlot(var6, var7, true)
            && var6.canInsert(var7)
            && this.screenHandler.canInsertIntoSlot(var6)) {
            this.cursorDragSlots.add(var6);
            this.calculateOffset();
        }
    }

    @Override
    protected void mouseReleased(int var1, int var2, int var3) {
        Slot var4 = this.getSlotAt(var1, var2);
        int var5 = this.x;
        int var6 = this.y;
        boolean var7 = var1 < var5 || var2 < var6 || var1 >= var5 + this.backgroundWidth || var2 >= var6 + this.backgroundHeight;
        int var8 = -1;
        if (var4 != null) {
            var8 = var4.id;
        }

        if (var7) {
            var8 = -999;
        }

        if (this.isDoubleClicking && var4 != null && var3 == 0 && this.screenHandler.canInsertIntoSlot(null, var4)) {
            if (hasShiftDown()) {
                if (var4 != null && var4.inventory != null && this.quickMovingStack != null) {
                    for (Slot var14 : this.screenHandler.slots) {
                        if (var14 != null
                            && var14.canTakeItems(this.client.player)
                            && var14.hasStack()
                            && var14.inventory == var4.inventory
                            && ScreenHandler.canInsertItemIntoSlot(var14, this.quickMovingStack, true)) {
                            this.onMouseClick(var14, var14.id, var3, 1);
                        }
                    }
                }
            } else {
                this.onMouseClick(var4, var8, var3, 6);
            }

            this.isDoubleClicking = false;
            this.lastButtonClickTime = 0L;
        } else {
            if (this.isCursorDragging && this.heldButtonCode != var3) {
                this.isCursorDragging = false;
                this.cursorDragSlots.clear();
                this.cancelNextRelease = true;
                return;
            }

            if (this.cancelNextRelease) {
                this.cancelNextRelease = false;
                return;
            }

            if (this.touchDragSlotStart != null && this.client.options.touchscreen) {
                if (var3 == 0 || var3 == 1) {
                    if (this.touchDragStack == null && var4 != this.touchDragSlotStart) {
                        this.touchDragStack = this.touchDragSlotStart.getStack();
                    }

                    boolean var12 = ScreenHandler.canInsertItemIntoSlot(var4, this.touchDragStack, false);
                    if (var8 != -1 && this.touchDragStack != null && var12) {
                        this.onMouseClick(this.touchDragSlotStart, this.touchDragSlotStart.id, var3, 0);
                        this.onMouseClick(var4, var8, 0, 0);
                        if (this.client.player.inventory.getCursorStack() != null) {
                            this.onMouseClick(this.touchDragSlotStart, this.touchDragSlotStart.id, var3, 0);
                            this.touchDropX = var1 - var5;
                            this.touchDropY = var2 - var6;
                            this.touchDropOriginSlot = this.touchDragSlotStart;
                            this.touchDropReturningStack = this.touchDragStack;
                            this.touchDropTime = MinecraftClient.getTime();
                        } else {
                            this.touchDropReturningStack = null;
                        }
                    } else if (this.touchDragStack != null) {
                        this.touchDropX = var1 - var5;
                        this.touchDropY = var2 - var6;
                        this.touchDropOriginSlot = this.touchDragSlotStart;
                        this.touchDropReturningStack = this.touchDragStack;
                        this.touchDropTime = MinecraftClient.getTime();
                    }

                    this.touchDragStack = null;
                    this.touchDragSlotStart = null;
                }
            } else if (this.isCursorDragging && !this.cursorDragSlots.isEmpty()) {
                this.onMouseClick(null, -999, ScreenHandler.packClickData(0, this.heldButtonType), 5);

                for (Slot var10 : this.cursorDragSlots) {
                    this.onMouseClick(var10, var10.id, ScreenHandler.packClickData(1, this.heldButtonType), 5);
                }

                this.onMouseClick(null, -999, ScreenHandler.packClickData(2, this.heldButtonType), 5);
            } else if (this.client.player.inventory.getCursorStack() != null) {
                if (var3 == this.client.options.pickItemKey.getCode() + 100) {
                    this.onMouseClick(var4, var8, var3, 3);
                } else {
                    boolean var9 = var8 != -999 && (Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54));
                    if (var9) {
                        this.quickMovingStack = var4 != null && var4.hasStack() ? var4.getStack() : null;
                    }

                    this.onMouseClick(var4, var8, var3, var9 ? 1 : 0);
                }
            }
        }

        if (this.client.player.inventory.getCursorStack() == null) {
            this.lastButtonClickTime = 0L;
        }

        this.isCursorDragging = false;
    }

    private boolean isPointOverSlot(Slot var1, int var2, int var3) {
        return this.isPointWithinBounds(var1.x, var1.y, 16, 16, var2, var3);
    }

    protected boolean isPointWithinBounds(int var1, int var2, int var3, int var4, int var5, int var6) {
        int var7 = this.x;
        int var8 = this.y;
        var5 -= var7;
        var6 -= var8;
        return var5 >= var1 - 1 && var5 < var1 + var3 + 1 && var6 >= var2 - 1 && var6 < var2 + var4 + 1;
    }

    protected void onMouseClick(Slot var1, int var2, int var3, int var4) {
        if (var1 != null) {
            var2 = var1.id;
        }

        this.client.interactionManager.clickSlot(this.screenHandler.syncId, var2, var3, var4, this.client.player);
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (var2 == 1 || var2 == this.client.options.inventoryKey.getCode()) {
            this.client.player.closeHandledScreen();
        }

        this.handleHotbarKeyPressed(var2);
        if (this.focusedSlot != null && this.focusedSlot.hasStack()) {
            if (var2 == this.client.options.pickItemKey.getCode()) {
                this.onMouseClick(this.focusedSlot, this.focusedSlot.id, 0, 3);
            } else if (var2 == this.client.options.dropKey.getCode()) {
                this.onMouseClick(this.focusedSlot, this.focusedSlot.id, hasControlDown() ? 1 : 0, 4);
            }
        }
    }

    protected boolean handleHotbarKeyPressed(int var1) {
        if (this.client.player.inventory.getCursorStack() == null && this.focusedSlot != null) {
            for (int var2 = 0; var2 < 9; var2++) {
                if (var1 == this.client.options.hotbarKeys[var2].getCode()) {
                    this.onMouseClick(this.focusedSlot, this.focusedSlot.id, var2, 2);
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public void removed() {
        if (this.client.player != null) {
            this.screenHandler.close(this.client.player);
        }
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.client.player.isAlive() || this.client.player.removed) {
            this.client.player.closeHandledScreen();
        }
    }
}

