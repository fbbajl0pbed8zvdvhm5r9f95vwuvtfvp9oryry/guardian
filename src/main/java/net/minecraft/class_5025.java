package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_5017;
import net.minecraft.client.class_5018;
import net.minecraft.client.class_5019;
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
public class class_5025 extends class_5053 {
    private static final Logger field_22694 = LogManager.getLogger();
    private Screen field_22695;
    private class_5067 field_22696;
    private final int field_22697 = 1;
    private final int field_22698 = 2;
    private final int field_22699 = 3;

    public class_5025(Screen var1, class_5067 var2) {
        this.field_22695 = var1;
        this.field_22696 = var2;
    }

    @Override
    public void method_21936() {
    }

    @Override
    public void method_21947() {
        Keyboard.enableRepeatEvents(true);
        this.field_22537.clear();
        this.field_22537.add(new ButtonWidget(1, this.field_22535 / 2 - 100, 70, 200, 20, I18n.translate("mco.minigame.world.changeButton")));
        this.field_22537.add(new ButtonWidget(2, this.field_22535 / 2 - 100, 116, 200, 20, I18n.translate("mco.minigame.world.stopButton")));
        this.field_22537.add(new ButtonWidget(3, this.field_22535 / 2 - 45, this.field_22536 / 4 + 120 + 12, 97, 20, I18n.translate("gui.cancel")));
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (var2 == 1) {
            this.field_22534.setScreen(this.field_22695);
        }
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 3) {
                this.field_22534.setScreen(this.field_22695);
            } else if (var1.id == 1) {
                this.field_22534.setScreen(new class_5054(this.field_22695, this.field_22696));
            } else if (var1.id == 2) {
                String var2 = I18n.translate("mco.minigame.world.restore.question.line1");
                String var3 = I18n.translate("mco.minigame.world.restore.question.line2");
                this.field_22534.setScreen(new class_5017(this, class_5018.INFO, var2, var3, 2));
            }
        }
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var2 == 2) {
            if (var1) {
                this.method_22096();
            } else {
                this.field_22534.setScreen(this);
            }
        }
    }

    private void method_22096() {
        class_5026 var1 = new class_5026(this);
        class_5019 var2 = new class_5019(this.field_22534, this.field_22695, var1);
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
        this.method_21881(this.field_22540, I18n.translate("mco.minigame.world.modify.title"), this.field_22535 / 2, 17, 16777215);
        this.method_21881(this.field_22540, I18n.translate("mco.minigame.world.modify.new"), this.field_22535 / 2, 56, 16777215);
        this.method_21881(this.field_22540, I18n.translate("mco.minigame.world.modify.end"), this.field_22535 / 2, 102, 16777215);
        super.method_21925(var1, var2, var3);
    }

    void method_22091(class_5081 var1) {
    }
}

