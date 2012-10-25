package net.minecraft.client.gui.screen.ingame;

import com.mojang.blaze3d.platform.GLX;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class HandledScreen extends Screen {
    protected static ItemRenderer field_1346 = new ItemRenderer();
    protected int backgroundWidth = 176;
    protected int backgroundHeight = 166;
    public ScreenHandler screenHandler;
    protected int x;
    protected int y;
    private Slot focusedSlot;

    public HandledScreen(ScreenHandler var1) {
        this.screenHandler = var1;
    }

    @Override
    public void init() {
        super.init();
        this.mc.playerEntity.openScreenHandler = this.screenHandler;
        this.x = (this.width - this.backgroundWidth) / 2;
        this.y = (this.height - this.backgroundHeight) / 2;
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        int var4 = this.x;
        int var5 = this.y;
        this.drawBackground(var3, var1, var2);
        GL11.glDisable(32826);
        DiffuseLighting.disable();
        GL11.glDisable(2896);
        GL11.glDisable(2929);
        super.render(var1, var2, var3);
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

        for (int var10 = 0; var10 < this.screenHandler.slots.size(); var10++) {
            Slot var12 = (Slot)this.screenHandler.slots.get(var10);
            this.drawSlot(var12);
            if (this.isPointOverSlot(var12, var1, var2)) {
                this.focusedSlot = var12;
                GL11.glDisable(2896);
                GL11.glDisable(2929);
                int var8 = var12.x;
                int var9 = var12.y;
                this.fillGradient(var8, var9, var8 + 16, var9 + 16, -2130706433, -2130706433);
                GL11.glEnable(2896);
                GL11.glEnable(2929);
            }
        }

        this.drawForeground(var1, var2);
        PlayerInventory var11 = this.mc.playerEntity.inventory;
        if (var11.getCursorStack() != null) {
            GL11.glTranslatef(0.0F, 0.0F, 32.0F);
            this.zOffset = 200.0F;
            field_1346.zOffset = 200.0F;
            field_1346.method_4336(this.textRenderer, this.mc.textureManager, var11.getCursorStack(), var1 - var4 - 8, var2 - var5 - 8);
            field_1346.renderItem(this.textRenderer, this.mc.textureManager, var11.getCursorStack(), var1 - var4 - 8, var2 - var5 - 8);
            this.zOffset = 0.0F;
            field_1346.zOffset = 0.0F;
        }

        if (var11.getCursorStack() == null && this.focusedSlot != null && this.focusedSlot.hasStack()) {
            ItemStack var13 = this.focusedSlot.getStack();
            this.method_1132(var13, var1 - var4, var2 - var5);
        }

        GL11.glPopMatrix();
        GL11.glEnable(2896);
        GL11.glEnable(2929);
        DiffuseLighting.enableNormally();
    }

    protected void method_1132(ItemStack var1, int var2, int var3) {
        GL11.glDisable(32826);
        DiffuseLighting.disable();
        GL11.glDisable(2896);
        GL11.glDisable(2929);
        List var4 = var1.getTooltip(this.mc.playerEntity, this.mc.options.advancedItemTooltips);
        if (!var4.isEmpty()) {
            int var5 = 0;

            for (String var7 : var4) {
                int var8 = this.textRenderer.getStringWidth(var7);
                if (var8 > var5) {
                    var5 = var8;
                }
            }

            int var15 = var2 + 12;
            int var16 = var3 - 12;
            int var17 = var5;
            int var9 = 8;
            if (var4.size() > 1) {
                var9 += 2 + (var4.size() - 1) * 10;
            }

            this.zOffset = 300.0F;
            field_1346.zOffset = 300.0F;
            int var10 = -267386864;
            this.fillGradient(var15 - 3, var16 - 4, var15 + var17 + 3, var16 - 3, var10, var10);
            this.fillGradient(var15 - 3, var16 + var9 + 3, var15 + var17 + 3, var16 + var9 + 4, var10, var10);
            this.fillGradient(var15 - 3, var16 - 3, var15 + var17 + 3, var16 + var9 + 3, var10, var10);
            this.fillGradient(var15 - 4, var16 - 3, var15 - 3, var16 + var9 + 3, var10, var10);
            this.fillGradient(var15 + var17 + 3, var16 - 3, var15 + var17 + 4, var16 + var9 + 3, var10, var10);
            int var11 = 1347420415;
            int var12 = (var11 & 16711422) >> 1 | var11 & 0xFF000000;
            this.fillGradient(var15 - 3, var16 - 3 + 1, var15 - 3 + 1, var16 + var9 + 3 - 1, var11, var12);
            this.fillGradient(var15 + var17 + 2, var16 - 3 + 1, var15 + var17 + 3, var16 + var9 + 3 - 1, var11, var12);
            this.fillGradient(var15 - 3, var16 - 3, var15 + var17 + 3, var16 - 3 + 1, var11, var11);
            this.fillGradient(var15 - 3, var16 + var9 + 2, var15 + var17 + 3, var16 + var9 + 3, var12, var12);

            for (int var13 = 0; var13 < var4.size(); var13++) {
                String var14 = (String)var4.get(var13);
                if (var13 == 0) {
                    var14 = "§" + Integer.toHexString(var1.getRarity().field_4389) + var14;
                } else {
                    var14 = "§7" + var14;
                }

                this.textRenderer.method_956(var14, var15, var16, -1);
                if (var13 == 0) {
                    var16 += 2;
                }

                var16 += 10;
            }

            this.zOffset = 0.0F;
            field_1346.zOffset = 0.0F;
        }
    }

    protected void method_1128(String var1, int var2, int var3) {
        GL11.glDisable(32826);
        DiffuseLighting.disable();
        GL11.glDisable(2896);
        GL11.glDisable(2929);
        int var4 = this.textRenderer.getStringWidth(var1);
        int var5 = var2 + 12;
        int var6 = var3 - 12;
        int var7 = var4;
        byte var8 = 8;
        this.zOffset = 300.0F;
        field_1346.zOffset = 300.0F;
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
        this.textRenderer.method_956(var1, var5, var6, -1);
        this.zOffset = 0.0F;
        field_1346.zOffset = 0.0F;
    }

    protected void drawForeground(int var1, int var2) {
    }

    protected abstract void drawBackground(float delta, int mouseX, int mouseY);

    private void drawSlot(Slot var1) {
        int var2 = var1.x;
        int var3 = var1.y;
        ItemStack var4 = var1.getStack();
        boolean var5 = false;
        this.zOffset = 100.0F;
        field_1346.zOffset = 100.0F;
        if (var4 == null) {
            int var6 = var1.method_3297();
            if (var6 >= 0) {
                GL11.glDisable(2896);
                this.mc.textureManager.bindTexture(this.mc.textureManager.getTextureFromPath("/gui/items.png"));
                this.drawTexture(var2, var3, var6 % 16 * 16, var6 / 16 * 16, 16, 16);
                GL11.glEnable(2896);
                var5 = true;
            }
        }

        if (!var5) {
            GL11.glEnable(2929);
            field_1346.method_4336(this.textRenderer, this.mc.textureManager, var4, var2, var3);
            field_1346.renderItem(this.textRenderer, this.mc.textureManager, var4, var2, var3);
        }

        field_1346.zOffset = 0.0F;
        this.zOffset = 0.0F;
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
        boolean var4 = var3 == this.mc.options.pickItemKey.code + 100;
        if (var3 == 0 || var3 == 1 || var4) {
            Slot var5 = this.getSlotAt(var1, var2);
            int var6 = this.x;
            int var7 = this.y;
            boolean var8 = var1 < var6 || var2 < var7 || var1 >= var6 + this.backgroundWidth || var2 >= var7 + this.backgroundHeight;
            int var9 = -1;
            if (var5 != null) {
                var9 = var5.id;
            }

            if (var8) {
                var9 = -999;
            }

            if (var9 != -1) {
                if (var4) {
                    this.onMouseClick(var5, var9, var3, 3);
                } else {
                    boolean var10 = var9 != -999 && (Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54));
                    this.onMouseClick(var5, var9, var3, var10 ? 1 : 0);
                }
            }
        }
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

        this.mc.interactionManager.clickSlot(this.screenHandler.syncId, var2, var3, var4, this.mc.playerEntity);
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (var2 == 1 || var2 == this.mc.options.inventoryKey.code) {
            this.mc.playerEntity.closeHandledScreen();
        }

        this.handleHotbarKeyPressed(var2);
        if (var2 == this.mc.options.pickItemKey.code && this.focusedSlot != null && this.focusedSlot.hasStack()) {
            this.onMouseClick(this.focusedSlot, this.focusedSlot.id, this.backgroundHeight, 3);
        }
    }

    protected boolean handleHotbarKeyPressed(int var1) {
        if (this.mc.playerEntity.inventory.getCursorStack() == null && this.focusedSlot != null) {
            for (int var2 = 0; var2 < 9; var2++) {
                if (var1 == 2 + var2) {
                    this.onMouseClick(this.focusedSlot, this.focusedSlot.id, var2, 2);
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public void removed() {
        if (this.mc.playerEntity != null) {
            this.screenHandler.close(this.mc.playerEntity);
        }
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.mc.playerEntity.isAlive() || this.mc.playerEntity.removed) {
            this.mc.playerEntity.closeHandledScreen();
        }
    }
}

