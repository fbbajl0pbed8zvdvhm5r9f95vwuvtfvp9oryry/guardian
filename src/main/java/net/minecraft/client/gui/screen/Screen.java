package net.minecraft.client.gui.screen;

import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Minecraft__OS;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.ParticlesGui;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.vertex.Tesselator;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class Screen extends GuiElement {
    public static final boolean IS_MAC_OS = Minecraft.getOs() == Minecraft__OS.MACOS;
    protected Minecraft minecraft;
    public int width;
    public int height;
    protected List buttons = new ArrayList();
    public boolean passEvents = false;
    protected TextRenderer textRenderer;
    public ParticlesGui particlesGui;
    private ButtonWidget lastClickedButton = null;
    private int lastButton = 0;
    private long lastUpdateTime = 0L;
    private int multiTouch = 0;

    public void render(int var1, int var2, float var3) {
        for (int var4 = 0; var4 < this.buttons.size(); var4++) {
            ButtonWidget var5 = (ButtonWidget)this.buttons.get(var4);
            var5.render(this.minecraft, var1, var2);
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

    protected void mouseClicked(int var1, int var2, int var3) {
        if (var3 == 0) {
            for (int var4 = 0; var4 < this.buttons.size(); var4++) {
                ButtonWidget var5 = (ButtonWidget)this.buttons.get(var4);
                if (var5.mouseClicked(this.minecraft, var1, var2)) {
                    this.lastClickedButton = var5;
                    this.minecraft.soundEngine.play("random.click", 1.0F, 1.0F);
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
        this.particlesGui = new ParticlesGui(var1);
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
        while (Mouse.next()) {
            this.handleMouse();
        }

        while (Keyboard.next()) {
            this.handleKeyboard();
        }
    }

    public void handleMouse() {
        int var1 = Mouse.getEventX() * this.width / this.minecraft.width;
        int var2 = this.height - Mouse.getEventY() * this.height / this.minecraft.height - 1;
        if (Mouse.getEventButtonState()) {
            if (this.minecraft.options.touchscreen && this.multiTouch++ > 0) {
                return;
            }

            this.lastButton = Mouse.getEventButton();
            this.lastUpdateTime = Minecraft.getTime();
            this.mouseClicked(var1, var2, this.lastButton);
        } else if (Mouse.getEventButton() != -1) {
            if (this.minecraft.options.touchscreen && --this.multiTouch > 0) {
                return;
            }

            this.lastButton = -1;
            this.mouseReleased(var1, var2, Mouse.getEventButton());
        } else if (this.minecraft.options.touchscreen && this.lastButton != -1 && this.lastUpdateTime > 0L) {
            long var3 = Minecraft.getTime() - this.lastUpdateTime;
            this.mouseDragged(var1, var2, this.lastButton, var3);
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

            if (IS_MAC_OS && var1 == 28 && var2 == 0) {
                var1 = 29;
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
        GL11.glBindTexture(3553, this.minecraft.textureManager.load("/gui/background.png"));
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
        boolean var0 = Keyboard.isKeyDown(28) && Keyboard.getEventCharacter() == 0;
        return Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157) || IS_MAC_OS && (var0 || Keyboard.isKeyDown(219) || Keyboard.isKeyDown(220));
    }

    public static boolean isShiftDown() {
        return Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54);
    }
}

