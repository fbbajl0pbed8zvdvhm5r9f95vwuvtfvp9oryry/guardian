package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_1503 extends class_1619 {
    private Screen field_5880;
    private class_1513 field_5881;
    private TextFieldWidget field_5882;
    private final int field_5883 = 1;
    private final int field_5884 = 2;
    private static int field_6372 = 3;
    private class_1625 field_6373;
    private ButtonWidget field_5885;

    public class_1503(Screen var1, class_1513 var2) {
        this.field_5880 = var1;
        this.field_5881 = var2;
    }

    @Override
    public void tick() {
        this.field_5882.tick();
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons
            .add(
                this.field_5885 = new ButtonWidget(
                    1, this.width / 2 - 100, this.height / 4 + 120 + 12, 97, 20, I18n.method_5933("mco.configure.world.buttons.reset")
                )
            );
        this.buttons.add(new ButtonWidget(2, this.width / 2 + 5, this.height / 4 + 120 + 12, 97, 20, I18n.method_5933("gui.cancel")));
        this.field_5882 = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 99, 200, 20);
        this.field_5882.setFocused(true);
        this.field_5882.setMaxLength(32);
        this.field_5882.setText("");
        if (this.field_6373 == null) {
            this.buttons.add(new ButtonWidget(field_6372, this.width / 2 - 100, 125, 200, 20, I18n.method_5933("mco.template.default.name")));
        } else {
            this.field_5882.setText("");
            this.field_5882.setEditable(false);
            this.field_5882.setFocused(false);
            this.buttons
                .add(
                    new ButtonWidget(field_6372, this.width / 2 - 100, 125, 200, 20, I18n.method_5933("mco.template.name") + ": " + this.field_6373.field_6391)
                );
        }
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        this.field_5882.keyPressed(var1, var2);
        if (var2 == 28) {
            this.buttonClicked(this.field_5885);
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 2) {
                this.client.setScreen(this.field_5880);
            } else if (var1.id == 1) {
                String var2 = I18n.method_5933("mco.configure.world.reset.question.line1");
                String var3 = I18n.method_5933("mco.configure.world.reset.question.line2");
                this.client.setScreen(new class_1487(this, class_1608.WARNING, var2, var3, 1));
            } else if (var1.id == field_6372) {
                this.client.setScreen(new class_1609(this, this.field_6373));
            }
        }
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var1 && var2 == 1) {
            this.method_5684();
        } else {
            this.client.setScreen(this);
        }
    }

    private void method_5684() {
        class_1504 var1 = new class_1504(this, this.field_5881.field_5904, this.field_5882.getText(), this.field_6373);
        class_1488 var2 = new class_1488(this.client, this.field_5880, var1);
        var2.method_4972();
        this.client.setScreen(var2);
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.field_5882.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.method_5933("mco.reset.world.title"), this.width / 2, 17, 16777215);
        this.drawCenteredString(this.textRenderer, I18n.method_5933("mco.reset.world.warning"), this.width / 2, 56, 16711680);
        this.drawWithShadow(this.textRenderer, I18n.method_5933("mco.reset.world.seed"), this.width / 2 - 100, 86, 10526880);
        this.field_5882.render();
        super.render(var1, var2, var3);
    }

    void method_5681(class_1625 var1) {
        this.field_6373 = var1;
    }
}

