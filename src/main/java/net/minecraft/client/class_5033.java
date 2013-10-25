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
public class class_5033 {
    private final int field_22750;
    private final int field_22751;
    private final int field_22752;
    private final int field_22753;
    List field_22744 = new ArrayList();
    String[] field_22745;
    String[] field_22746;
    String[][] field_22747;
    int field_22748;
    int field_22749;

    public class_5033(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.field_22750 = var1;
        this.field_22751 = var2;
        this.field_22752 = var3;
        this.field_22753 = var4;
        this.field_22748 = var5;
        this.field_22749 = var6;
        this.method_22181();
    }

    private void method_22181() {
        this.method_22184();
        this.field_22744.add(new ButtonWidget(5005, this.field_22752, this.field_22753 + 1, 212, 20, this.method_22185()));
        this.field_22744.add(new ButtonWidget(5006, this.field_22752, this.field_22753 + 25, 212, 20, this.method_22186()));
    }

    private void method_22184() {
        this.field_22745 = new String[]{
            I18n.translate("options.difficulty.peaceful"),
            I18n.translate("options.difficulty.easy"),
            I18n.translate("options.difficulty.normal"),
            I18n.translate("options.difficulty.hard")
        };
        this.field_22746 = new String[]{
            I18n.translate("selectWorld.gameMode.survival"), I18n.translate("selectWorld.gameMode.creative"), I18n.translate("selectWorld.gameMode.adventure")
        };
        this.field_22747 = new String[][]{
            {I18n.translate("selectWorld.gameMode.survival.line1"), I18n.translate("selectWorld.gameMode.survival.line2")},
            {I18n.translate("selectWorld.gameMode.creative.line1"), I18n.translate("selectWorld.gameMode.creative.line2")},
            {I18n.translate("selectWorld.gameMode.adventure.line1"), I18n.translate("selectWorld.gameMode.adventure.line2")}
        };
    }

    private String method_22185() {
        String var1 = I18n.translate("options.difficulty");
        return var1 + ": " + this.field_22745[this.field_22748];
    }

    private String method_22186() {
        String var1 = I18n.translate("selectWorld.gameMode");
        return var1 + ": " + this.field_22746[this.field_22749];
    }

    void method_22182(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 5005) {
                this.field_22748 = (this.field_22748 + 1) % this.field_22745.length;
                var1.field_22510 = this.method_22185();
            } else if (var1.id == 5006) {
                this.field_22749 = (this.field_22749 + 1) % this.field_22746.length;
                var1.field_22510 = this.method_22186();
            }
        }
    }

    public void method_22183(Screen var1, TextRenderer var2) {
        var1.method_21884(var2, this.field_22747[this.field_22749][0], this.field_22752, this.field_22753 + 50, 10526880);
        var1.method_21884(var2, this.field_22747[this.field_22749][1], this.field_22752, this.field_22753 + 60, 10526880);
    }
}

