package net.minecraft.client;

import java.io.UnsupportedEncodingException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5044;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Session;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_5015 extends Screen {
    private static final Logger field_22617 = LogManager.getLogger();
    private Screen field_22618;
    private Screen field_22619;
    private TextFieldWidget field_22620;
    private TextFieldWidget field_22621;
    private class_5067 field_22622;
    private ButtonWidget field_22623;
    private int field_22624;
    private int field_22625;
    private int field_22626;
    private class_5033 field_22627;

    public class_5015(Screen var1, Screen var2, class_5067 var3) {
        this.field_22618 = var1;
        this.field_22619 = var2;
        this.field_22622 = var3;
    }

    @Override
    public void method_21936() {
        this.field_22621.tick();
        this.field_22620.tick();
    }

    @Override
    public void method_21947() {
        this.field_22624 = this.field_22535 / 4;
        this.field_22625 = this.field_22535 / 4 - 2;
        this.field_22626 = this.field_22535 / 2 + 4;
        Keyboard.enableRepeatEvents(true);
        this.field_22537.clear();
        this.field_22537
            .add(
                this.field_22623 = new ButtonWidget(
                    0, this.field_22624, this.field_22536 / 4 + 120 + 22, this.field_22625, 20, I18n.translate("mco.configure.world.buttons.done")
                )
            );
        this.field_22537.add(new ButtonWidget(1, this.field_22626, this.field_22536 / 4 + 120 + 22, this.field_22625, 20, I18n.translate("gui.cancel")));
        this.field_22621 = new TextFieldWidget(this.field_22540, this.field_22535 / 2 - 106, 56, 212, 20);
        this.field_22621.setFocused(true);
        this.field_22621.setMaxLength(32);
        this.field_22621.setText(this.field_22622.method_22322());
        this.field_22620 = new TextFieldWidget(this.field_22540, this.field_22535 / 2 - 106, 96, 212, 20);
        this.field_22620.setMaxLength(32);
        this.field_22620.setText(this.field_22622.method_22316());
        this.field_22627 = new class_5033(
            this.field_22535, this.field_22536, this.field_22535 / 2 - 106, 122, this.field_22622.field_22860, this.field_22622.field_22861
        );
        this.field_22537.addAll(this.field_22627.field_22744);
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 1) {
                this.field_22534.setScreen(this.field_22618);
            } else if (var1.id == 0) {
                this.method_22040();
            } else if (var1.id == 2) {
                this.field_22534.setScreen(new class_5051(this, this.field_22622));
            } else {
                this.field_22627.method_22182(var1);
            }
        }
    }

    @Override
    protected void method_21924(char var1, int var2) {
        this.field_22621.keyPressed(var1, var2);
        this.field_22620.keyPressed(var1, var2);
        if (var2 == 15) {
            this.field_22621.setFocused(!this.field_22621.isFocused());
            this.field_22620.setFocused(!this.field_22620.isFocused());
        }

        if (var2 == 28 || var2 == 156) {
            this.method_22040();
        }

        if (var2 == 1) {
            this.field_22534.setScreen(this.field_22618);
        }

        this.field_22623.field_22511 = this.field_22621.getText() != null && !this.field_22621.getText().trim().equals("");
    }

    private void method_22040() {
        Session var1 = this.field_22534.getSession();
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.8", MinecraftClient.getInstance().getNetworkProxy());

        try {
            String var3 = this.field_22620.getText() != null && !this.field_22620.getText().trim().equals("") ? this.field_22620.getText() : null;
            var2.method_22260(this.field_22622.field_22850, this.field_22621.getText(), var3, this.field_22627.field_22748, this.field_22627.field_22749);
            this.field_22622.method_22321(this.field_22621.getText());
            this.field_22622.method_22324(this.field_22620.getText());
            this.field_22622.field_22860 = this.field_22627.field_22748;
            this.field_22622.field_22861 = this.field_22627.field_22749;
            this.field_22534.setScreen(new class_5009(this.field_22619, this.field_22622));
        } catch (class_5084 var4) {
            field_22617.error("Couldn't edit world");
            this.field_22534.setScreen(new class_5044(var4, this));
        } catch (UnsupportedEncodingException var5) {
            field_22617.error("Couldn't edit world");
        }
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
        this.field_22620.mouseClicked(var1, var2, var3);
        this.field_22621.mouseClicked(var1, var2, var3);
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, I18n.translate("mco.configure.world.edit.title"), this.field_22535 / 2, 17, 16777215);
        String var4 = I18n.translate("mco.configure.world.name");
        String var5 = I18n.translate("mco.configure.world.description");
        this.method_21884(this.field_22540, var4, this.field_22535 / 2 - 106, 43, 10526880);
        this.method_21884(this.field_22540, var5, this.field_22535 / 2 - 106, 84, 10526880);
        this.field_22621.render();
        this.field_22620.render();
        this.field_22627.method_22183(this, this.field_22540);
        super.method_21925(var1, var2, var3);
    }
}

