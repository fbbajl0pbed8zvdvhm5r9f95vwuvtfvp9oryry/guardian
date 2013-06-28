package net.minecraft.client.gui.screen;

import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.util.OperatingSystem;
import net.minecraft.util.Util;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class Screen extends DrawableHelper {
    private static final boolean field_23068 = Util.method_6318() == OperatingSystem.MACOS;
    protected MinecraftClient client;
    public int width;
    public int height;
    protected List buttons = new ArrayList();
    public boolean passEvents;
    protected TextRenderer textRenderer;
    private ButtonWidget prevClickedButton;
    private int pressedMouseButton;
    private long lastClicked;
    private int touchHeld;

    public void render(int var1, int var2, float var3) {
        for (int var4 = 0; var4 < this.buttons.size(); var4++) {
            ButtonWidget var5 = (ButtonWidget)this.buttons.get(var4);
            var5.render(this.client, var1, var2);
        }
    }

    protected void keyPressed(char var1, int var2) {
        if (var2 == 1) {
            this.client.setScreen(null);
            this.client.closeScreen();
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
                if (var5.isMouseOver(this.client, var1, var2)) {
                    this.prevClickedButton = var5;
                    this.client.field_3759.playSound("random.click", 1.0F, 1.0F);
                    this.buttonClicked(var5);
                }
            }
        }
    }

    protected void mouseReleased(int var1, int var2, int var3) {
        if (this.prevClickedButton != null && var3 == 0) {
            this.prevClickedButton.mouseReleased(var1, var2);
            this.prevClickedButton = null;
        }
    }

    protected void mouseDragged(int var1, int var2, int var3, long var4) {
    }

    protected void buttonClicked(ButtonWidget var1) {
    }

    public void init(MinecraftClient var1, int var2, int var3) {
        this.client = var1;
        this.textRenderer = var1.textRenderer;
        this.width = var2;
        this.height = var3;
        this.buttons.clear();
        this.init();
    }

    public void init() {
    }

    public void handleInput() {
        while (Mouse.next()) {
            this.handleMouse();
        }

        while (Keyboard.next()) {
            this.handleKeyboardInput();
        }
    }

    public void handleMouse() {
        int var1 = Mouse.getEventX() * this.width / this.client.width;
        int var2 = this.height - Mouse.getEventY() * this.height / this.client.height - 1;
        if (Mouse.getEventButtonState()) {
            if (this.client.options.touchscreen && this.touchHeld++ > 0) {
                return;
            }

            this.pressedMouseButton = Mouse.getEventButton();
            this.lastClicked = MinecraftClient.getTime();
            this.mouseClicked(var1, var2, this.pressedMouseButton);
        } else if (Mouse.getEventButton() != -1) {
            if (this.client.options.touchscreen && --this.touchHeld > 0) {
                return;
            }

            this.pressedMouseButton = -1;
            this.mouseReleased(var1, var2, Mouse.getEventButton());
        } else if (this.pressedMouseButton != -1 && this.lastClicked > 0L) {
            long var3 = MinecraftClient.getTime() - this.lastClicked;
            this.mouseDragged(var1, var2, this.pressedMouseButton, var3);
        }
    }

    public void handleKeyboardInput() {
        if (Keyboard.getEventKeyState()) {
            int var1 = Keyboard.getEventKey();
            char var2 = Keyboard.getEventCharacter();
            if (var1 == 87) {
                this.client.toggleFullscreen();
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
        if (this.client.world != null) {
            this.fillGradient(0, 0, this.width, this.height, -1072689136, -804253680);
        } else {
            this.renderDirtBackground(var1);
        }
    }

    public void renderDirtBackground(int var1) {
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        Tessellator var2 = Tessellator.INSTANCE;
        this.client.getTextureManager().bindTexture(OPTIONS_BACKGROUND_TEXTURE);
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

    public static boolean hasControlDown() {
        boolean var0 = Keyboard.isKeyDown(28) && Keyboard.getEventCharacter() == 0;
        return Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157) || field_23068 && (var0 || Keyboard.isKeyDown(219) || Keyboard.isKeyDown(220));
    }

    public static boolean hasShiftDown() {
        return Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54);
    }
}

