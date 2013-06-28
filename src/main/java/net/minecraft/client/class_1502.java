package net.minecraft.client;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class class_1502 {
    private final int field_5876;
    private final int field_5877;
    private final int field_5878;
    private final int field_5879;
    List field_5870 = new ArrayList();
    String[] field_5871;
    String[] field_5872;
    String[][] field_5873;
    int field_5874;
    int field_5875;

    public class_1502(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.field_5876 = var1;
        this.field_5877 = var2;
        this.field_5878 = var3;
        this.field_5879 = var4;
        this.field_5874 = var5;
        this.field_5875 = var6;
        this.method_5069();
    }

    private void method_5069() {
        this.method_5072();
        this.field_5870.add(new ButtonWidget(5005, this.field_5878, this.field_5879 + 1, 212, 20, this.method_5073()));
        this.field_5870.add(new ButtonWidget(5006, this.field_5878, this.field_5879 + 25, 212, 20, this.method_5074()));
    }

    private void method_5072() {
        this.field_5871 = new String[]{
            I18n.method_5933("options.difficulty.peaceful"),
            I18n.method_5933("options.difficulty.easy"),
            I18n.method_5933("options.difficulty.normal"),
            I18n.method_5933("options.difficulty.hard")
        };
        this.field_5872 = new String[]{
            I18n.method_5933("selectWorld.gameMode.survival"),
            I18n.method_5933("selectWorld.gameMode.creative"),
            I18n.method_5933("selectWorld.gameMode.adventure")
        };
        this.field_5873 = new String[][]{
            {I18n.method_5933("selectWorld.gameMode.survival.line1"), I18n.method_5933("selectWorld.gameMode.survival.line2")},
            {I18n.method_5933("selectWorld.gameMode.creative.line1"), I18n.method_5933("selectWorld.gameMode.creative.line2")},
            {I18n.method_5933("selectWorld.gameMode.adventure.line1"), I18n.method_5933("selectWorld.gameMode.adventure.line2")}
        };
    }

    private String method_5073() {
        String var1 = I18n.method_5933("options.difficulty");
        return var1 + ": " + this.field_5871[this.field_5874];
    }

    private String method_5074() {
        String var1 = I18n.method_5933("selectWorld.gameMode");
        return var1 + ": " + this.field_5872[this.field_5875];
    }

    void method_5070(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 5005) {
                this.field_5874 = (this.field_5874 + 1) % this.field_5871.length;
                var1.message = this.method_5073();
            } else if (var1.id == 5006) {
                this.field_5875 = (this.field_5875 + 1) % this.field_5872.length;
                var1.message = this.method_5074();
            }
        }
    }

    public void method_5071(Screen var1, TextRenderer var2) {
        var1.drawWithShadow(var2, this.field_5873[this.field_5875][0], this.field_5878, this.field_5879 + 50, 10526880);
        var1.drawWithShadow(var2, this.field_5873[this.field_5875][1], this.field_5878, this.field_5879 + 60, 10526880);
    }
}

