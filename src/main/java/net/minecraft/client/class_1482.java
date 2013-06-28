package net.minecraft.client;

import java.util.ArrayList;
import java.util.Collections;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_1482 extends class_1619 {
    private Screen field_5751;
    private TextFieldWidget field_5752;
    private TextFieldWidget field_5753;
    private String field_5754;
    private String field_5755;
    private static int field_5756;
    private static int field_5757 = 1;
    private static int field_6334 = 2;
    private boolean field_5758;
    private String field_5759 = "You must enter a name!";
    private class_1625 field_6335;

    public class_1482(Screen var1) {
        super.buttons = Collections.synchronizedList(new ArrayList());
        this.field_5751 = var1;
    }

    @Override
    public void tick() {
        this.field_5752.tick();
        this.field_5754 = this.field_5752.getText();
        this.field_5753.tick();
        this.field_5755 = this.field_5753.getText();
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(field_5756, this.width / 2 - 100, this.height / 4 + 120 + 17, 97, 20, I18n.method_5933("mco.create.world")));
        this.buttons.add(new ButtonWidget(field_5757, this.width / 2 + 5, this.height / 4 + 120 + 17, 95, 20, I18n.method_5933("gui.cancel")));
        this.field_5752 = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 65, 200, 20);
        this.field_5752.setFocused(true);
        if (this.field_5754 != null) {
            this.field_5752.setText(this.field_5754);
        }

        this.field_5753 = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 111, 200, 20);
        if (this.field_5755 != null) {
            this.field_5753.setText(this.field_5755);
        }

        if (this.field_6335 == null) {
            this.buttons.add(new ButtonWidget(field_6334, this.width / 2 - 100, 147, 200, 20, I18n.method_5933("mco.template.default.name")));
        } else {
            this.field_5753.setText("");
            this.field_5753.setEditable(false);
            this.field_5753.setFocused(false);
            this.buttons
                .add(
                    new ButtonWidget(field_6334, this.width / 2 - 100, 147, 200, 20, I18n.method_5933("mco.template.name") + ": " + this.field_6335.field_6391)
                );
        }
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == field_5757) {
                this.client.setScreen(this.field_5751);
            } else if (var1.id == field_5756) {
                this.method_4966();
            } else if (var1.id == field_6334) {
                this.client.setScreen(new class_1609(this, this.field_6335));
            }
        }
    }

    private void method_4966() {
        if (this.method_4967()) {
            class_1483 var1 = new class_1483(this, this.field_5752.getText(), "Minecraft Realms Server", this.field_5755, this.field_6335);
            class_1488 var2 = new class_1488(this.client, this.field_5751, var1);
            var2.method_4972();
            this.client.setScreen(var2);
        }
    }

    private boolean method_4967() {
        this.field_5758 = this.field_5752.getText() == null || this.field_5752.getText().trim().equals("");
        return !this.field_5758;
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        this.field_5752.keyPressed(var1, var2);
        this.field_5753.keyPressed(var1, var2);
        if (var2 == 15) {
            this.field_5752.setFocused(!this.field_5752.isFocused());
            this.field_5753.setFocused(!this.field_5753.isFocused());
        }

        if (var2 == 28) {
            this.buttonClicked((ButtonWidget)this.buttons.get(0));
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.field_5752.mouseClicked(var1, var2, var3);
        this.field_5753.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.method_5933("mco.selectServer.create"), this.width / 2, 11, 16777215);
        this.drawWithShadow(this.textRenderer, I18n.method_5933("mco.configure.world.name"), this.width / 2 - 100, 52, 10526880);
        this.drawWithShadow(this.textRenderer, I18n.method_5933("mco.create.world.seed"), this.width / 2 - 100, 98, 10526880);
        if (this.field_5758) {
            this.drawCenteredString(this.textRenderer, this.field_5759, this.width / 2, 167, 16711680);
        }

        this.field_5752.render();
        this.field_5753.render();
        super.render(var1, var2, var3);
    }

    public void method_5614(class_1625 var1) {
        this.field_6335 = var1;
    }
}

