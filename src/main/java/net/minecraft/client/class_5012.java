package net.minecraft.client;

import java.util.ArrayList;
import java.util.Collections;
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
public class class_5012 extends class_5053 {
    private static final Logger field_22598 = LogManager.getLogger();
    private final long field_22599;
    private Screen field_22600;
    private TextFieldWidget field_22601;
    private String field_22602;
    private static int field_22603 = 0;
    private static int field_22604 = 1;
    private static int field_22605 = 2;
    private boolean field_22606;
    private String field_22607 = "You must enter a name!";
    private class_5081 field_22608;

    public class_5012(long var1, Screen var3) {
        super.field_22537 = Collections.synchronizedList(new ArrayList());
        this.field_22599 = var1;
        this.field_22600 = var3;
    }

    @Override
    public void method_21936() {
        this.field_22601.tick();
        this.field_22602 = this.field_22601.getText();
    }

    @Override
    public void method_21947() {
        Keyboard.enableRepeatEvents(true);
        this.field_22537.clear();
        this.field_22537
            .add(new ButtonWidget(field_22603, this.field_22535 / 2 - 100, this.field_22536 / 4 + 120 + 17, 97, 20, I18n.translate("mco.create.world")));
        this.field_22537.add(new ButtonWidget(field_22604, this.field_22535 / 2 + 5, this.field_22536 / 4 + 120 + 17, 95, 20, I18n.translate("gui.cancel")));
        this.field_22601 = new TextFieldWidget(this.field_22540, this.field_22535 / 2 - 100, 65, 200, 20);
        this.field_22601.setFocused(true);
        if (this.field_22602 != null) {
            this.field_22601.setText(this.field_22602);
        }

        if (this.field_22608 == null) {
            this.field_22537.add(new ButtonWidget(field_22605, this.field_22535 / 2 - 100, 107, 200, 20, I18n.translate("mco.template.default.name")));
        } else {
            this.field_22537
                .add(
                    new ButtonWidget(
                        field_22605, this.field_22535 / 2 - 100, 107, 200, 20, I18n.translate("mco.template.name") + ": " + this.field_22608.field_22899
                    )
                );
        }
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == field_22604) {
                this.field_22534.setScreen(this.field_22600);
            } else if (var1.id == field_22603) {
                this.method_22038();
            } else if (var1.id == field_22605) {
                this.field_22534.setScreen(new class_5022(this, this.field_22608, false));
            }
        }
    }

    @Override
    protected void method_21924(char var1, int var2) {
        this.field_22601.keyPressed(var1, var2);
        if (var2 == 15) {
            this.field_22601.setFocused(!this.field_22601.isFocused());
        }

        if (var2 == 28 || var2 == 156) {
            this.method_21930((ButtonWidget)this.field_22537.get(0));
        }

        if (var2 == 1) {
            this.field_22534.setScreen(this.field_22600);
        }
    }

    private void method_22038() {
        if (this.method_22039()) {
            class_5013 var1 = new class_5013(this, this.field_22599, this.field_22601.getText(), this.field_22608);
            class_5019 var2 = new class_5019(this.field_22534, this.field_22600, var1);
            var2.method_22044();
            this.field_22534.setScreen(var2);
        }
    }

    private boolean method_22039() {
        this.field_22606 = this.field_22601.getText() == null || this.field_22601.getText().trim().equals("");
        return !this.field_22606;
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
        this.field_22601.mouseClicked(var1, var2, var3);
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, I18n.translate("mco.selectServer.create"), this.field_22535 / 2, 11, 16777215);
        this.method_21884(this.field_22540, I18n.translate("mco.configure.world.name"), this.field_22535 / 2 - 100, 52, 10526880);
        if (this.field_22606) {
            this.method_21881(this.field_22540, this.field_22607, this.field_22535 / 2, 167, 16711680);
        }

        this.field_22601.render();
        super.method_21925(var1, var2, var3);
    }

    public void method_22034(class_5081 var1) {
        this.field_22608 = var1;
    }
}

