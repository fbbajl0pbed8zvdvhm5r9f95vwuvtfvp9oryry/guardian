package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.util.Language;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_1485 extends Screen {
    private Screen field_5770;
    private Screen field_5771;
    private TextFieldWidget field_5772;
    private TextFieldWidget field_5773;
    private class_1513 field_5774;
    private ButtonWidget field_5775;

    public class_1485(Screen var1, Screen var2, class_1513 var3) {
        this.field_5770 = var1;
        this.field_5771 = var2;
        this.field_5774 = var3;
    }

    @Override
    public void tick() {
        this.field_5773.tick();
        this.field_5772.tick();
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons
            .add(this.field_5775 = new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 96 + 12, var1.translate("mco.configure.world.buttons.done")));
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 120 + 12, var1.translate("gui.cancel")));
        this.field_5773 = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 66, 200, 20);
        this.field_5773.setFocused(true);
        this.field_5773.setMaxLength(32);
        this.field_5773.setText(this.field_5774.method_5117());
        this.field_5772 = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 106, 200, 20);
        this.field_5772.setMaxLength(32);
        this.field_5772.setText(this.field_5774.method_5112());
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                this.mc.openScreen(this.field_5770);
            } else if (var1.id == 0) {
                this.method_4968();
            }
        }
    }

    private void method_4968() {
        class_1506 var1 = new class_1506(this.mc.session);

        try {
            String var2 = this.field_5772.getText() != null && !this.field_5772.getText().trim().equals("") ? this.field_5772.getText() : "";
            var1.method_5082(this.field_5774.field_5904, this.field_5773.getText(), var2);
            this.field_5774.method_5115(this.field_5773.getText());
            this.field_5774.method_5118(this.field_5772.getText());
            this.mc.openScreen(new class_1480(this.field_5771, this.field_5774));
        } catch (Exception var3) {
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        this.field_5773.keyPressed(var1, var2);
        this.field_5772.keyPressed(var1, var2);
        if (var1 == '\t') {
            if (this.field_5773.isFocused()) {
                this.field_5773.setFocused(false);
                this.field_5772.setFocused(true);
            } else {
                this.field_5773.setFocused(true);
                this.field_5772.setFocused(false);
            }
        }

        if (var1 == '\r') {
            this.method_4968();
        }

        this.field_5775.active = this.field_5773.getText() != null && !this.field_5773.getText().trim().equals("");
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.field_5772.mouseClicked(var1, var2, var3);
        this.field_5773.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        Language var4 = Language.getInstance();
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, var4.translate("mco.configure.world.edit.title"), this.width / 2, 17, 16777215);
        this.drawWithShadow(this.textRenderer, var4.translate("mco.configure.world.name"), this.width / 2 - 100, 53, 10526880);
        this.drawWithShadow(this.textRenderer, var4.translate("mco.configure.world.description"), this.width / 2 - 100, 94, 10526880);
        this.field_5773.render();
        this.field_5772.render();
        super.render(var1, var2, var3);
    }
}

