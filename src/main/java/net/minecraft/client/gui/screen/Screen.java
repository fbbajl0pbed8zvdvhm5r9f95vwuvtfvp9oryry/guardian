package net.minecraft.client.gui.screen;

import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.LabelWidget;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Formatting;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class Screen extends GuiElement {
    protected static ItemRenderer itemRenderer = new ItemRenderer();
    protected Minecraft minecraft;
    public int width;
    public int height;
    protected List buttons = new ArrayList();
    protected List labels = new ArrayList();
    public boolean passEvents;
    protected TextRenderer textRenderer;
    private ButtonWidget lastClickedButton;
    private int lastButton;
    private long lastUpdateTime;
    private int multiTouch;

    public void render(int var1, int var2, float var3) {
        for (int var4 = 0; var4 < this.buttons.size(); var4++) {
            ((ButtonWidget)this.buttons.get(var4)).render(this.minecraft, var1, var2);
        }

        for (int var5 = 0; var5 < this.labels.size(); var5++) {
            ((LabelWidget)this.labels.get(var5)).render(this.minecraft, var1, var2);
        }
    }

    protected void keyPressed(char var1, int var2) {
        if (var2 == 1) {
            this.minecraft.openScreen(null);
            this.minecraft.lockMouse();
        }
    }

    public static String getClipboard() {
        try {
            Transferable var0 = Toolkit.getDefaultToolkit().getSystemClipboard().getContents(null);
            if (var0 != null && var0.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                return (String)var0.getTransferData(DataFlavor.stringFlavor);
            }
        } catch (Exception var1) {
        }

        return "";
    }

    public static void setClipboard(String var0) {
        try {
            StringSelection var1 = new StringSelection(var0);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(var1, null);
        } catch (Exception var2) {
        }
    }

    protected void renderTooltip(ItemStack var1, int var2, int var3) {
        List var4 = var1.getTooltip(this.minecraft.player, this.minecraft.options.advancedItemTooltips);

        for (int var5 = 0; var5 < var4.size(); var5++) {
            if (var5 == 0) {
                var4.set(var5, var1.getRarity().formatting + (String)var4.get(var5));
            } else {
                var4.set(var5, Formatting.GRAY + (String)var4.get(var5));
            }
        }

        this.renderTooltip(var4, var2, var3);
    }

    protected void renderTooltip(String var1, int var2, int var3) {
        this.renderTooltip(Arrays.asList(var1), var2, var3);
    }

    protected void renderTooltip(List var1, int var2, int var3) {
        if (!var1.isEmpty()) {
            GL11.glDisable(32826);
            Lighting.turnOff();
            GL11.glDisable(2896);
            GL11.glDisable(2929);
            int var4 = 0;

            for (String var6 : var1) {
                int var7 = this.textRenderer.getWidth(var6);
                if (var7 > var4) {
                    var4 = var7;
                }
            }

            int var14 = var2 + 12;
            int var15 = var3 - 12;
            int var16 = var4;
            int var8 = 8;
            if (var1.size() > 1) {
                var8 += 2 + (var1.size() - 1) * 10;
            }

            if (var14 + var4 > this.width) {
                var14 -= 28 + var4;
            }

            if (var15 + var8 + 6 > this.height) {
                var15 = this.height - var8 - 6;
            }

            this.drawOffset = 300.0F;
            itemRenderer.zOffset = 300.0F;
            int var9 = -267386864;
            this.fillGradient(var14 - 3, var15 - 4, var14 + var16 + 3, var15 - 3, var9, var9);
            this.fillGradient(var14 - 3, var15 + var8 + 3, var14 + var16 + 3, var15 + var8 + 4, var9, var9);
            this.fillGradient(var14 - 3, var15 - 3, var14 + var16 + 3, var15 + var8 + 3, var9, var9);
            this.fillGradient(var14 - 4, var15 - 3, var14 - 3, var15 + var8 + 3, var9, var9);
            this.fillGradient(var14 + var16 + 3, var15 - 3, var14 + var16 + 4, var15 + var8 + 3, var9, var9);
            int var10 = 1347420415;
            int var11 = (var10 & 16711422) >> 1 | var10 & 0xFF000000;
            this.fillGradient(var14 - 3, var15 - 3 + 1, var14 - 3 + 1, var15 + var8 + 3 - 1, var10, var11);
            this.fillGradient(var14 + var16 + 2, var15 - 3 + 1, var14 + var16 + 3, var15 + var8 + 3 - 1, var10, var11);
            this.fillGradient(var14 - 3, var15 - 3, var14 + var16 + 3, var15 - 3 + 1, var10, var10);
            this.fillGradient(var14 - 3, var15 + var8 + 2, var14 + var16 + 3, var15 + var8 + 3, var11, var11);

            for (int var12 = 0; var12 < var1.size(); var12++) {
                String var13 = (String)var1.get(var12);
                this.textRenderer.drawWithShadow(var13, var14, var15, -1);
                if (var12 == 0) {
                    var15 += 2;
                }

                var15 += 10;
            }

            this.drawOffset = 0.0F;
            itemRenderer.zOffset = 0.0F;
            GL11.glEnable(2896);
            GL11.glEnable(2929);
            Lighting.turnOn();
            GL11.glEnable(32826);
        }
    }

    protected void mouseClicked(int var1, int var2, int var3) {
        if (var3 == 0) {
            for (int var4 = 0; var4 < this.buttons.size(); var4++) {
                ButtonWidget var5 = (ButtonWidget)this.buttons.get(var4);
                if (var5.mouseClicked(this.minecraft, var1, var2)) {
                    this.lastClickedButton = var5;
                    var5.playClickSound(this.minecraft.getSoundManager());
                    this.buttonClicked(var5);
                }
            }
        }
    }

    protected void mouseReleased(int var1, int var2, int var3) {
        if (this.lastClickedButton != null && var3 == 0) {
            this.lastClickedButton.mouseReleased(var1, var2);
            this.lastClickedButton = null;
        }
    }

    protected void mouseDragged(int var1, int var2, int var3, long var4) {
    }

    protected void buttonClicked(ButtonWidget var1) {
    }

    public void init(Minecraft var1, int var2, int var3) {
        this.minecraft = var1;
        this.textRenderer = var1.textRenderer;
        this.width = var2;
        this.height = var3;
        this.buttons.clear();
        this.init();
    }

    public void init() {
    }

    public void handleInputs() {
        if (Mouse.isCreated()) {
            while (Mouse.next()) {
                this.handleMouse();
            }
        }

        if (Keyboard.isCreated()) {
            while (Keyboard.next()) {
                this.handleKeyboard();
            }
        }
    }

    public void handleMouse() {
        int var1 = Mouse.getEventX() * this.width / this.minecraft.width;
        int var2 = this.height - Mouse.getEventY() * this.height / this.minecraft.height - 1;
        int var3 = Mouse.getEventButton();
        if (Minecraft.IS_MAC && var3 == 0 && (Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157))) {
            var3 = 1;
        }

        if (Mouse.getEventButtonState()) {
            if (this.minecraft.options.touchscreen && this.multiTouch++ > 0) {
                return;
            }

            this.lastButton = var3;
            this.lastUpdateTime = Minecraft.getTime();
            this.mouseClicked(var1, var2, this.lastButton);
        } else if (var3 != -1) {
            if (this.minecraft.options.touchscreen && --this.multiTouch > 0) {
                return;
            }

            this.lastButton = -1;
            this.mouseReleased(var1, var2, var3);
        } else if (this.lastButton != -1 && this.lastUpdateTime > 0L) {
            long var4 = Minecraft.getTime() - this.lastUpdateTime;
            this.mouseDragged(var1, var2, this.lastButton, var4);
        }
    }

    public void handleKeyboard() {
        if (Keyboard.getEventKeyState()) {
            int var1 = Keyboard.getEventKey();
            char var2 = Keyboard.getEventCharacter();
            if (var1 == 87) {
                this.minecraft.toggleFullscreen();
                return;
            }

            this.keyPressed(var2, var1);
        }
    }

    public void tick() {
    }

    public void removed() {
    }

    public void renderBackground() {
        this.renderBackground(0);
    }

    public void renderBackground(int var1) {
        if (this.minecraft.world != null) {
            this.fillGradient(0, 0, this.width, this.height, -1072689136, -804253680);
        } else {
            this.drawBackgroundTexture(var1);
        }
    }

    public void drawBackgroundTexture(int var1) {
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        Tesselator var2 = Tesselator.INSTANCE;
        this.minecraft.getTextureManager().bind(BACKGROUND_LOCATION);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var3 = 32.0F;
        var2.begin();
        var2.color(4210752);
        var2.vertex(0.0, this.height, 0.0, 0.0, this.height / var3 + var1);
        var2.vertex(this.width, this.height, 0.0, this.width / var3, this.height / var3 + var1);
        var2.vertex(this.width, 0.0, 0.0, this.width / var3, var1);
        var2.vertex(0.0, 0.0, 0.0, 0.0, var1);
        var2.end();
    }

    public boolean shouldPauseGame() {
        return true;
    }

    public void confirmResult(boolean var1, int var2) {
    }

    public static boolean isControlDown() {
        return Minecraft.IS_MAC ? Keyboard.isKeyDown(219) || Keyboard.isKeyDown(220) : Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157);
    }

    public static boolean isShiftDown() {
        return Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54);
    }
}

