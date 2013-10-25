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
    protected static ItemRenderer field_22533 = new ItemRenderer();
    protected MinecraftClient field_22534;
    public int field_22535;
    public int field_22536;
    protected List field_22537 = new ArrayList();
    protected List field_22538 = new ArrayList();
    public boolean field_22539;
    protected TextRenderer field_22540;
    private ButtonWidget field_22529;
    private int field_22530;
    private long field_22531;
    private int field_22532;

    public void method_21925(int var1, int var2, float var3) {
        for (int var4 = 0; var4 < this.field_22537.size(); var4++) {
            ((ButtonWidget)this.field_22537.get(var4)).method_21887(this.field_22534, var1, var2);
        }

        for (int var5 = 0; var5 < this.field_22538.size(); var5++) {
            ((LabelWidget)this.field_22538.get(var5)).render(this.field_22534, var1, var2);
        }
    }

    protected void method_21924(char var1, int var2) {
        if (var2 == 1) {
            this.field_22534.setScreen(null);
            this.field_22534.closeScreen();
        }
    }

    public static String method_21941() {
        try {
            Transferable var0 = Toolkit.getDefaultToolkit().getSystemClipboard().getContents(null);
            if (var0 != null && var0.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                return (String)var0.getTransferData(DataFlavor.stringFlavor);
            }
        } catch (Exception var1) {
        }

        return "";
    }

    public static void method_21939(String var0) {
        try {
            StringSelection var1 = new StringSelection(var0);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(var1, null);
        } catch (Exception var2) {
        }
    }

    protected void method_21928(ItemStack var1, int var2, int var3) {
        List var4 = var1.getTooltip(this.field_22534.field_3805, this.field_22534.options.advancedItemTooltips);

        for (int var5 = 0; var5 < var4.size(); var5++) {
            if (var5 == 0) {
                var4.set(var5, var1.getRarity().formatting + (String)var4.get(var5));
            } else {
                var4.set(var5, Formatting.GRAY + (String)var4.get(var5));
            }
        }

        this.method_21932(var4, var2, var3);
    }

    protected void method_21931(String var1, int var2, int var3) {
        this.method_21932(Arrays.asList(var1), var2, var3);
    }

    protected void method_21932(List var1, int var2, int var3) {
        if (!var1.isEmpty()) {
            GL11.glDisable(32826);
            DiffuseLighting.disable();
            GL11.glDisable(2896);
            GL11.glDisable(2929);
            int var4 = 0;

            for (String var6 : var1) {
                int var7 = this.field_22540.getStringWidth(var6);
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

            if (var14 + var4 > this.field_22535) {
                var14 -= 28 + var4;
            }

            if (var15 + var8 + 6 > this.field_22536) {
                var15 = this.field_22536 - var8 - 6;
            }

            this.field_22506 = 300.0F;
            field_22533.zOffset = 300.0F;
            int var9 = -267386864;
            this.method_21879(var14 - 3, var15 - 4, var14 + var16 + 3, var15 - 3, var9, var9);
            this.method_21879(var14 - 3, var15 + var8 + 3, var14 + var16 + 3, var15 + var8 + 4, var9, var9);
            this.method_21879(var14 - 3, var15 - 3, var14 + var16 + 3, var15 + var8 + 3, var9, var9);
            this.method_21879(var14 - 4, var15 - 3, var14 - 3, var15 + var8 + 3, var9, var9);
            this.method_21879(var14 + var16 + 3, var15 - 3, var14 + var16 + 4, var15 + var8 + 3, var9, var9);
            int var10 = 1347420415;
            int var11 = (var10 & 16711422) >> 1 | var10 & 0xFF000000;
            this.method_21879(var14 - 3, var15 - 3 + 1, var14 - 3 + 1, var15 + var8 + 3 - 1, var10, var11);
            this.method_21879(var14 + var16 + 2, var15 - 3 + 1, var14 + var16 + 3, var15 + var8 + 3 - 1, var10, var11);
            this.method_21879(var14 - 3, var15 - 3, var14 + var16 + 3, var15 - 3 + 1, var10, var10);
            this.method_21879(var14 - 3, var15 + var8 + 2, var14 + var16 + 3, var15 + var8 + 3, var11, var11);

            for (int var12 = 0; var12 < var1.size(); var12++) {
                String var13 = (String)var1.get(var12);
                this.field_22540.method_956(var13, var14, var15, -1);
                if (var12 == 0) {
                    var15 += 2;
                }

                var15 += 10;
            }

            this.field_22506 = 0.0F;
            field_22533.zOffset = 0.0F;
            GL11.glEnable(2896);
            GL11.glEnable(2929);
            DiffuseLighting.enableNormally();
            GL11.glEnable(32826);
        }
    }

    protected void method_21926(int var1, int var2, int var3) {
        if (var3 == 0) {
            for (int var4 = 0; var4 < this.field_22537.size(); var4++) {
                ButtonWidget var5 = (ButtonWidget)this.field_22537.get(var4);
                if (var5.method_21893(this.field_22534, var1, var2)) {
                    this.field_22529 = var5;
                    var5.method_21888(this.field_22534.getSoundManager());
                    this.method_21930(var5);
                }
            }
        }
    }

    protected void method_21935(int var1, int var2, int var3) {
        if (this.field_22529 != null && var3 == 0) {
            this.field_22529.method_21886(var1, var2);
            this.field_22529 = null;
        }
    }

    protected void method_21927(int var1, int var2, int var3, long var4) {
    }

    protected void method_21930(ButtonWidget var1) {
    }

    public void method_21929(MinecraftClient var1, int var2, int var3) {
        this.field_22534 = var1;
        this.field_22540 = var1.textRenderer;
        this.field_22535 = var2;
        this.field_22536 = var3;
        this.field_22537.clear();
        this.method_21947();
    }

    public void method_21947() {
    }

    public void method_21942() {
        if (Mouse.isCreated()) {
            while (Mouse.next()) {
                this.method_21938();
            }
        }

        if (Keyboard.isCreated()) {
            while (Keyboard.next()) {
                this.method_21943();
            }
        }
    }

    public void method_21938() {
        int var1 = Mouse.getEventX() * this.field_22535 / this.field_22534.width;
        int var2 = this.field_22536 - Mouse.getEventY() * this.field_22536 / this.field_22534.height - 1;
        int var3 = Mouse.getEventButton();
        if (MinecraftClient.IS_MAC && var3 == 0 && (Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157))) {
            var3 = 1;
        }

        if (Mouse.getEventButtonState()) {
            if (this.field_22534.options.touchscreen && this.field_22532++ > 0) {
                return;
            }

            this.field_22530 = var3;
            this.field_22531 = MinecraftClient.getTime();
            this.method_21926(var1, var2, this.field_22530);
        } else if (var3 != -1) {
            if (this.field_22534.options.touchscreen && --this.field_22532 > 0) {
                return;
            }

            this.field_22530 = -1;
            this.method_21935(var1, var2, var3);
        } else if (this.field_22530 != -1 && this.field_22531 > 0L) {
            long var4 = MinecraftClient.getTime() - this.field_22531;
            this.method_21927(var1, var2, this.field_22530, var4);
        }
    }

    public void method_21943() {
        if (Keyboard.getEventKeyState()) {
            int var1 = Keyboard.getEventKey();
            char var2 = Keyboard.getEventCharacter();
            if (var1 == 87) {
                this.field_22534.toggleFullscreen();
                return;
            }

            this.method_21924(var2, var1);
        }
    }

    public void method_21936() {
    }

    public void method_21933() {
    }

    public void method_21946() {
        this.method_21934(0);
    }

    public void method_21934(int var1) {
        if (this.field_22534.world != null) {
            this.method_21879(0, 0, this.field_22535, this.field_22536, -1072689136, -804253680);
        } else {
            this.method_21937(var1);
        }
    }

    public void method_21937(int var1) {
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        Tessellator var2 = Tessellator.INSTANCE;
        this.field_22534.getTextureManager().bindTexture(field_22503);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var3 = 32.0F;
        var2.begin();
        var2.color(4210752);
        var2.vertex(0.0, this.field_22536, 0.0, 0.0, this.field_22536 / var3 + var1);
        var2.vertex(this.field_22535, this.field_22536, 0.0, this.field_22535 / var3, this.field_22536 / var3 + var1);
        var2.vertex(this.field_22535, 0.0, 0.0, this.field_22535 / var3, var1);
        var2.vertex(0.0, 0.0, 0.0, 0.0, var1);
        var2.end();
    }

    public boolean method_21940() {
        return true;
    }

    public void method_22355(boolean var1, int var2) {
    }

    public static boolean method_21944() {
        return MinecraftClient.IS_MAC ? Keyboard.isKeyDown(219) || Keyboard.isKeyDown(220) : Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157);
    }

    public static boolean method_21945() {
        return Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54);
    }
}

