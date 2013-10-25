package net.minecraft.client.gui.screen.ingame;

import com.mojang.blaze3d.platform.GLX;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Texture;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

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
    protected final Set cursorDragSlots = new HashSet();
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
    public void method_21947() {
        super.method_21947();
        this.field_22534.field_3805.openScreenHandler = this.screenHandler;
        this.x = (this.field_22535 - this.backgroundWidth) / 2;
        this.y = (this.field_22536 - this.backgroundHeight) / 2;
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        int var4 = this.x;
        int var5 = this.y;
        this.drawBackground(var3, var1, var2);
        GL11.glDisable(32826);
        DiffuseLighting.disable();
        GL11.glDisable(2896);
        GL11.glDisable(2929);
        super.method_21925(var1, var2, var3);
        DiffuseLighting.enable();
        GL11.glPushMatrix();
        GL11.glTranslatef(var4, var5, 0.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(32826);
        this.focusedSlot = null;
        short var6 = 240;
        short var7 = 240;
        GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var6 / 1.0F, var7 / 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        for (int var8 = 0; var8 < this.screenHandler.slots.size(); var8++) {
            Slot var9 = (Slot)this.screenHandler.slots.get(var8);
            this.drawSlot(var9);
            if (this.isPointOverSlot(var9, var1, var2) && var9.doDrawHoveringEffect()) {
                this.focusedSlot = var9;
                GL11.glDisable(2896);
                GL11.glDisable(2929);
                int var10 = var9.x;
                int var11 = var9.y;
                GL11.glColorMask(true, true, true, false);
                this.method_21879(var10, var11, var10 + 16, var11 + 16, -2130706433, -2130706433);
                GL11.glColorMask(true, true, true, true);
                GL11.glEnable(2896);
                GL11.glEnable(2929);
            }
        }

        this.drawForeground(var1, var2);
        PlayerInventory var15 = this.field_22534.field_3805.inventory;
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

        GL11.glPopMatrix();
        if (var15.getCursorStack() == null && this.focusedSlot != null && this.focusedSlot.hasStack()) {
            ItemStack var19 = this.focusedSlot.getStack();
            this.method_21928(var19, var1, var2);
        }

        GL11.glEnable(2896);
        GL11.glEnable(2929);
        DiffuseLighting.enableNormally();
    }

    private void drawItem(ItemStack var1, int var2, int var3, String var4) {
        GL11.glTranslatef(0.0F, 0.0F, 32.0F);
        this.field_22506 = 200.0F;
        field_22533.zOffset = 200.0F;
        field_22533.method_6920(this.field_22540, this.field_22534.getTextureManager(), var1, var2, var3);
        field_22533.method_5178(this.field_22540, this.field_22534.getTextureManager(), var1, var2, var3 - (this.touchDragStack == null ? 0 : 8), var4);
        this.field_22506 = 0.0F;
        field_22533.zOffset = 0.0F;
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
        ItemStack var7 = this.field_22534.field_3805.inventory.getCursorStack();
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

                if (var4.count > var1.getMaxStackAmount()) {
                    var8 = Formatting.YELLOW + "" + var1.getMaxStackAmount();
                    var4.count = var1.getMaxStackAmount();
                }
            } else {
                this.cursorDragSlots.remove(var1);
                this.calculateOffset();
            }
        }

        this.field_22506 = 100.0F;
        field_22533.zOffset = 100.0F;
        if (var4 == null) {
            Texture var9 = var1.method_3297();
            if (var9 != null) {
                GL11.glDisable(2896);
                this.field_22534.getTextureManager().bindTexture(SpriteAtlasTexture.field_6557);
                this.method_21880(var2, var3, var9, 16, 16);
                GL11.glEnable(2896);
                var6 = true;
            }
        }

        if (!var6) {
            if (var5) {
                method_21878(var2, var3, var2 + 16, var3 + 16, -2130706433);
            }

            GL11.glEnable(2929);
            field_22533.method_6920(this.field_22540, this.field_22534.getTextureManager(), var4, var2, var3);
            field_22533.method_5178(this.field_22540, this.field_22534.getTextureManager(), var4, var2, var3, var8);
        }

        field_22533.zOffset = 0.0F;
        this.field_22506 = 0.0F;
    }

    private void calculateOffset() {
        ItemStack var1 = this.field_22534.field_3805.inventory.getCursorStack();
        if (var1 != null && this.isCursorDragging) {
            this.draggedStackRemainder = var1.count;

            for (Slot var3 : this.cursorDragSlots) {
                ItemStack var4 = var1.copy();
                int var5 = var3.getStack() == null ? 0 : var3.getStack().count;
                ScreenHandler.calculateStackSize(this.cursorDragSlots, this.heldButtonType, var4, var5);
                if (var4.count > var4.getMaxCount()) {
                    var4.count = var4.getMaxCount();
                }

                if (var4.count > var3.getMaxStackAmount()) {
                    var4.count = var3.getMaxStackAmount();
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
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
        boolean var4 = var3 == this.field_22534.options.pickItemKey.getCode() + 100;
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

            if (this.field_22534.options.touchscreen && var10 && this.field_22534.field_3805.inventory.getCursorStack() == null) {
                this.field_22534.setScreen(null);
                return;
            }

            if (var11 != -1) {
                if (this.field_22534.options.touchscreen) {
                    if (var5 != null && var5.hasStack()) {
                        this.touchDragSlotStart = var5;
                        this.touchDragStack = null;
                        this.touchIsRightClickDrag = var3 == 1;
                    } else {
                        this.touchDragSlotStart = null;
                    }
                } else if (!this.isCursorDragging) {
                    if (this.field_22534.field_3805.inventory.getCursorStack() == null) {
                        if (var3 == this.field_22534.options.pickItemKey.getCode() + 100) {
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
    protected void method_21927(int var1, int var2, int var3, long var4) {
        Slot var6 = this.getSlotAt(var1, var2);
        ItemStack var7 = this.field_22534.field_3805.inventory.getCursorStack();
        if (this.touchDragSlotStart != null && this.field_22534.options.touchscreen) {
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
    protected void method_21935(int var1, int var2, int var3) {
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
            if (method_21945()) {
                if (var4 != null && var4.inventory != null && this.quickMovingStack != null) {
                    for (Slot var14 : this.screenHandler.slots) {
                        if (var14 != null
                            && var14.canTakeItems(this.field_22534.field_3805)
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

            if (this.touchDragSlotStart != null && this.field_22534.options.touchscreen) {
                if (var3 == 0 || var3 == 1) {
                    if (this.touchDragStack == null && var4 != this.touchDragSlotStart) {
                        this.touchDragStack = this.touchDragSlotStart.getStack();
                    }

                    boolean var12 = ScreenHandler.canInsertItemIntoSlot(var4, this.touchDragStack, false);
                    if (var8 != -1 && this.touchDragStack != null && var12) {
                        this.onMouseClick(this.touchDragSlotStart, this.touchDragSlotStart.id, var3, 0);
                        this.onMouseClick(var4, var8, 0, 0);
                        if (this.field_22534.field_3805.inventory.getCursorStack() != null) {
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
            } else if (this.field_22534.field_3805.inventory.getCursorStack() != null) {
                if (var3 == this.field_22534.options.pickItemKey.getCode() + 100) {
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

        if (this.field_22534.field_3805.inventory.getCursorStack() == null) {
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

        this.field_22534.interactionManager.clickSlot(this.screenHandler.syncId, var2, var3, var4, this.field_22534.field_3805);
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (var2 == 1 || var2 == this.field_22534.options.inventoryKey.getCode()) {
            this.field_22534.field_3805.closeHandledScreen();
        }

        this.handleHotbarKeyPressed(var2);
        if (this.focusedSlot != null && this.focusedSlot.hasStack()) {
            if (var2 == this.field_22534.options.pickItemKey.getCode()) {
                this.onMouseClick(this.focusedSlot, this.focusedSlot.id, 0, 3);
            } else if (var2 == this.field_22534.options.dropKey.getCode()) {
                this.onMouseClick(this.focusedSlot, this.focusedSlot.id, method_21944() ? 1 : 0, 4);
            }
        }
    }

    protected boolean handleHotbarKeyPressed(int var1) {
        if (this.field_22534.field_3805.inventory.getCursorStack() == null && this.focusedSlot != null) {
            for (int var2 = 0; var2 < 9; var2++) {
                if (var1 == this.field_22534.options.hotbarKeys[var2].getCode()) {
                    this.onMouseClick(this.focusedSlot, this.focusedSlot.id, var2, 2);
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public void method_21933() {
        if (this.field_22534.field_3805 != null) {
            this.screenHandler.close(this.field_22534.field_3805);
        }
    }

    @Override
    public boolean method_21940() {
        return false;
    }

    @Override
    public void method_21936() {
        super.method_21936();
        if (!this.field_22534.field_3805.isAlive() || this.field_22534.field_3805.removed) {
            this.field_22534.field_3805.closeHandledScreen();
        }
    }
}

