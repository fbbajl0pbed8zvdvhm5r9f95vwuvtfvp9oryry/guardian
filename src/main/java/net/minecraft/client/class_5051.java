package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_5051 extends class_5053 {
    private static final Logger field_22796 = LogManager.getLogger();
    private Screen field_22797;
    private class_5067 field_22798;
    private TextFieldWidget field_22799;
    private final int field_22800 = 1;
    private final int field_22801 = 2;
    private static int field_22802 = 3;
    private class_5081 field_22803;
    private ButtonWidget field_22804;

    public class_5051(Screen var1, class_5067 var2) {
        this.field_22797 = var1;
        this.field_22798 = var2;
    }

    @Override
    public void method_21936() {
        this.field_22799.tick();
    }

    @Override
    public void method_21947() {
        Keyboard.enableRepeatEvents(true);
        this.field_22537.clear();
        this.field_22537
            .add(
                this.field_22804 = new ButtonWidget(
                    1, this.field_22535 / 2 - 100, this.field_22536 / 4 + 120 + 12, 97, 20, I18n.translate("mco.configure.world.buttons.reset")
                )
            );
        this.field_22537.add(new ButtonWidget(2, this.field_22535 / 2 + 5, this.field_22536 / 4 + 120 + 12, 97, 20, I18n.translate("gui.cancel")));
        this.field_22799 = new TextFieldWidget(this.field_22540, this.field_22535 / 2 - 100, 99, 200, 20);
        this.field_22799.setFocused(true);
        this.field_22799.setMaxLength(32);
        this.field_22799.setText("");
        if (this.field_22803 == null) {
            this.field_22537.add(new ButtonWidget(field_22802, this.field_22535 / 2 - 100, 125, 200, 20, I18n.translate("mco.template.default.name")));
        } else {
            this.field_22799.setText("");
            this.field_22799.setEditable(false);
            this.field_22799.setFocused(false);
            this.field_22537
                .add(
                    new ButtonWidget(
                        field_22802, this.field_22535 / 2 - 100, 125, 200, 20, I18n.translate("mco.template.name") + ": " + this.field_22803.field_22899
                    )
                );
        }
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void method_21924(char var1, int var2) {
        this.field_22799.keyPressed(var1, var2);
        if (var2 == 28 || var2 == 156) {
            this.method_21930(this.field_22804);
        }

        if (var2 == 1) {
            this.field_22534.setScreen(this.field_22797);
        }
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 2) {
                this.field_22534.setScreen(this.field_22797);
            } else if (var1.id == 1) {
                String var2 = I18n.translate("mco.configure.world.reset.question.line1");
                String var3 = I18n.translate("mco.configure.world.reset.question.line2");
                this.field_22534.setScreen(new class_5017(this, class_5018.WARNING, var2, var3, 1));
            } else if (var1.id == field_22802) {
                this.field_22534.setScreen(new class_5022(this, this.field_22803, false));
            }
        }
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var1 && var2 == 1) {
            this.method_22236();
        } else {
            this.field_22534.setScreen(this);
        }
    }

    private void method_22236() {
        class_5052 var1 = new class_5052(this, this.field_22798.field_22850, this.field_22799.getText(), this.field_22803);
        class_5019 var2 = new class_5019(this.field_22534, this.field_22797, var1);
        var2.method_22044();
        this.field_22534.setScreen(var2);
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
        this.field_22799.mouseClicked(var1, var2, var3);
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, I18n.translate("mco.reset.world.title"), this.field_22535 / 2, 17, 16777215);
        this.method_21881(this.field_22540, I18n.translate("mco.reset.world.warning"), this.field_22535 / 2, 56, 16711680);
        this.method_21884(this.field_22540, I18n.translate("mco.reset.world.seed"), this.field_22535 / 2 - 100, 86, 10526880);
        this.field_22799.render();
        super.method_21925(var1, var2, var3);
    }

    void method_22232(class_5081 var1) {
        this.field_22803 = var1;
    }
}

