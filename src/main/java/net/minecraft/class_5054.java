package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_5019;
import net.minecraft.client.class_5022;
import net.minecraft.client.class_5053;
import net.minecraft.client.class_5067;
import net.minecraft.client.class_5081;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_5054 extends class_5053 {
    private static final Logger field_22809 = LogManager.getLogger();
    private Screen field_22810;
    private class_5067 field_22811;
    private final int field_22812 = 1;
    private final int field_22813 = 2;
    private static int field_22814 = 3;
    private class_5081 field_22815;
    private ButtonWidget field_22816;

    public class_5054(Screen var1, class_5067 var2) {
        this.field_22810 = var1;
        this.field_22811 = var2;
    }

    @Override
    public void method_21936() {
    }

    @Override
    public void method_21947() {
        Keyboard.enableRepeatEvents(true);
        this.field_22537.clear();
        this.field_22537
            .add(
                this.field_22816 = new ButtonWidget(
                    1, this.field_22535 / 2 - 100, this.field_22536 / 4 + 120 + 12, 97, 20, I18n.translate("mco.minigame.world.startButton")
                )
            );
        this.field_22537.add(new ButtonWidget(2, this.field_22535 / 2 + 5, this.field_22536 / 4 + 120 + 12, 97, 20, I18n.translate("gui.cancel")));
        this.field_22816.field_22511 = this.field_22815 != null;
        if (this.field_22815 == null) {
            this.field_22537.add(new ButtonWidget(field_22814, this.field_22535 / 2 - 100, 102, 200, 20, I18n.translate("mco.minigame.world.noSelection")));
        } else {
            this.field_22537.add(new ButtonWidget(field_22814, this.field_22535 / 2 - 100, 102, 200, 20, this.field_22815.field_22899));
        }
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (var2 == 28 || var2 == 156) {
            this.method_21930(this.field_22816);
        }

        if (var2 == 1) {
            this.field_22534.setScreen(this.field_22810);
        }
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 2) {
                this.field_22534.setScreen(this.field_22810);
            } else if (var1.id == 1) {
                this.method_22244();
            } else if (var1.id == field_22814) {
                this.field_22534.setScreen(new class_5022(this, this.field_22815, true));
            }
        }
    }

    private void method_22244() {
        class_5055 var1 = new class_5055(this, this.field_22811.field_22850, this.field_22815);
        class_5019 var2 = new class_5019(this.field_22534, this.field_22810, var1);
        var2.method_22044();
        this.field_22534.setScreen(var2);
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, I18n.translate("mco.minigame.world.title"), this.field_22535 / 2, 17, 16777215);
        this.method_21881(this.field_22540, I18n.translate("mco.minigame.world.info1"), this.field_22535 / 2, 56, 16777215);
        this.method_21881(this.field_22540, I18n.translate("mco.minigame.world.info2"), this.field_22535 / 2, 68, 16777215);
        this.method_21884(this.field_22540, I18n.translate("mco.minigame.world.selected"), this.field_22535 / 2 - 100, 90, 10526880);
        super.method_21925(var1, var2, var3);
    }

    void method_22239(class_5081 var1) {
        this.field_22815 = var1;
    }
}

