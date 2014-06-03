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
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.LabelWidget;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Formatting;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class Screen extends DrawableHelper {
    protected static ItemRenderer itemRenderer = new ItemRenderer();
    protected MinecraftClient minecraft;
    public int width;
    public int height;
    public List buttons = new ArrayList();
    protected List labels = new ArrayList();
    public boolean passEvents;
    protected TextRenderer font;
    private ButtonWidget clickedButton;
    private int lastMouseButton;
    private long mousePressedTime;
    private int clickDepth;

    public void render(int var1, int var2, float var3) {
        for (int var4 = 0; var4 < this.buttons.size(); var4++) {
            ((ButtonWidget)this.buttons.get(var4)).render(this.minecraft, var1, var2);
        }

        for (int var5 = 0; var5 < this.labels.size(); var5++) {
            ((LabelWidget)this.labels.get(var5)).render(this.minecraft, var1, var2);
        }
    }

    public void keyPressed(char var1, int var2) {
        if (var2 == 1) {
            this.minecraft.setScreen(null);
            this.minecraft.closeScreen();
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

    public void renderTooltip(ItemStack var1, int var2, int var3) {
        List var4 = var1.getTooltip(this.minecraft.field_3805, this.minecraft.options.advancedItemTooltips);

        for (int var5 = 0; var5 < var4.size(); var5++) {
            if (var5 == 0) {
                var4.set(var5, var1.getRarity().formatting + (String)var4.get(var5));
            } else {
                var4.set(var5, Formatting.GRAY + (String)var4.get(var5));
            }
        }

        this.renderTooltip(var4, var2, var3);
    }

    public void renderTooltip(String var1, int var2, int var3) {
        this.renderTooltip(Arrays.asList(var1), var2, var3);
    }

    public void renderTooltip(List var1, int var2, int var3) {
        if (!var1.isEmpty()) {
            GL11.glDisable(32826);
            DiffuseLighting.disable();
            GL11.glDisable(2896);
            GL11.glDisable(2929);
            int var4 = 0;

            for (String var6 : var1) {
                int var7 = this.font.getStringWidth(var6);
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

            this.blitOffset = 300.0F;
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
                this.font.method_956(var13, var14, var15, -1);
                if (var12 == 0) {
                    var15 += 2;
                }

                var15 += 10;
            }

            this.blitOffset = 0.0F;
            itemRenderer.zOffset = 0.0F;
            GL11.glEnable(2896);
            GL11.glEnable(2929);
            DiffuseLighting.enableNormally();
            GL11.glEnable(32826);
        }
    }

    public void mouseClicked(int var1, int var2, int var3) {
        if (var3 == 0) {
            for (int var4 = 0; var4 < this.buttons.size(); var4++) {
                ButtonWidget var5 = (ButtonWidget)this.buttons.get(var4);
                if (var5.clicked(this.minecraft, var1, var2)) {
                    this.clickedButton = var5;
                    var5.playDownSound(this.minecraft.getSoundManager());
                    this.buttonClicked(var5);
                }
            }
        }
    }

    public void mouseReleased(int var1, int var2, int var3) {
        if (this.clickedButton != null && var3 == 0) {
            this.clickedButton.released(var1, var2);
            this.clickedButton = null;
        }
    }

    public void mouseDragged(int var1, int var2, int var3, long var4) {
    }

    protected void buttonClicked(ButtonWidget var1) {
    }

    public void init(MinecraftClient var1, int var2, int var3) {
        this.minecraft = var1;
        this.font = var1.textRenderer;
        this.width = var2;
        this.height = var3;
        this.buttons.clear();
        this.init();
    }

    public void setSize(int var1, int var2) {
        this.width = var1;
        this.height = var2;
    }

    public void init() {
    }

    public void updateEvents() {
        if (Mouse.isCreated()) {
            while (Mouse.next()) {
                this.mouseEvent();
            }
        }

        if (Keyboard.isCreated()) {
            while (Keyboard.next()) {
                this.keyboardEvent();
            }
        }
    }

    public void mouseEvent() {
        int var1 = Mouse.getEventX() * this.width / this.minecraft.width;
        int var2 = this.height - Mouse.getEventY() * this.height / this.minecraft.height - 1;
        int var3 = Mouse.getEventButton();
        if (Mouse.getEventButtonState()) {
            if (this.minecraft.options.touchscreen && this.clickDepth++ > 0) {
                return;
            }

            this.lastMouseButton = var3;
            this.mousePressedTime = MinecraftClient.getTime();
            this.mouseClicked(var1, var2, this.lastMouseButton);
        } else if (var3 != -1) {
            if (this.minecraft.options.touchscreen && --this.clickDepth > 0) {
                return;
            }

            this.lastMouseButton = -1;
            this.mouseReleased(var1, var2, var3);
        } else if (this.lastMouseButton != -1 && this.mousePressedTime > 0L) {
            long var4 = MinecraftClient.getTime() - this.mousePressedTime;
            this.mouseDragged(var1, var2, this.lastMouseButton, var4);
        }
    }

    public void keyboardEvent() {
        if (Keyboard.getEventKeyState()) {
            this.keyPressed(Keyboard.getEventCharacter(), Keyboard.getEventKey());
        }

        this.minecraft.handleKeyInput();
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
            this.renderDirtBackground(var1);
        }
    }

    public void renderDirtBackground(int var1) {
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        Tessellator var2 = Tessellator.INSTANCE;
        this.minecraft.getTextureManager().bindTexture(BACKGROUND_LOCATION);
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

    public boolean isPauseScreen() {
        return true;
    }

    public void confirmResult(boolean var1, int var2) {
    }

    public static boolean hasControlDown() {
        return MinecraftClient.IS_MAC ? Keyboard.isKeyDown(219) || Keyboard.isKeyDown(220) : Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157);
    }

    public static boolean hasShiftDown() {
        return Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54);
    }

    public static boolean hasAltDown() {
        return Keyboard.isKeyDown(56) || Keyboard.isKeyDown(184);
    }
}

