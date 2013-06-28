package net.minecraft.client;

import java.io.UnsupportedEncodingException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_1485 extends Screen {
    private Screen field_5770;
    private Screen field_5771;
    private TextFieldWidget field_5772;
    private TextFieldWidget field_5773;
    private class_1513 field_5774;
    private ButtonWidget field_5775;
    private int field_5776;
    private int field_5777;
    private int field_5778;
    private class_1502 field_5779;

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
        this.field_5776 = this.width / 4;
        this.field_5777 = this.width / 4 - 2;
        this.field_5778 = this.width / 2 + 4;
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons
            .add(
                this.field_5775 = new ButtonWidget(
                    0, this.field_5776, this.height / 4 + 120 + 22, this.field_5777, 20, I18n.method_5933("mco.configure.world.buttons.done")
                )
            );
        this.buttons.add(new ButtonWidget(1, this.field_5778, this.height / 4 + 120 + 22, this.field_5777, 20, I18n.method_5933("gui.cancel")));
        this.field_5773 = new TextFieldWidget(this.textRenderer, this.field_5776, 56, 212, 20);
        this.field_5773.setFocused(true);
        this.field_5773.setMaxLength(32);
        this.field_5773.setText(this.field_5774.method_5117());
        this.field_5772 = new TextFieldWidget(this.textRenderer, this.field_5776, 96, 212, 20);
        this.field_5772.setMaxLength(32);
        this.field_5772.setText(this.field_5774.method_5112());
        this.field_5779 = new class_1502(this.width, this.height, this.field_5776, 122, this.field_5774.field_6383, this.field_5774.field_6384);
        this.buttons.addAll(this.field_5779.field_5870);
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                this.client.setScreen(this.field_5770);
            } else if (var1.id == 0) {
                this.method_4968();
            } else if (var1.id == 2) {
                this.client.setScreen(new class_1503(this, this.field_5774));
            } else {
                this.field_5779.method_5070(var1);
            }
        }
    }

    private void method_4968() {
        class_1506 var1 = new class_1506(this.client.getSession());

        try {
            String var2 = this.field_5772.getText() != null && !this.field_5772.getText().trim().equals("") ? this.field_5772.getText() : "";
            var1.method_5082(this.field_5774.field_5904, this.field_5773.getText(), var2, this.field_5779.field_5874, this.field_5779.field_5875);
            this.field_5774.method_5115(this.field_5773.getText());
            this.field_5774.method_5118(this.field_5772.getText());
            this.field_5774.field_6383 = this.field_5779.field_5874;
            this.field_5774.field_6384 = this.field_5779.field_5875;
            this.client.setScreen(new class_1480(this.field_5771, this.field_5774));
        } catch (class_1516 var3) {
            this.client.getLogManager().severe(var3.toString());
        } catch (UnsupportedEncodingException var4) {
            this.client.getLogManager().warn("Realms: " + var4.getLocalizedMessage());
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        this.field_5773.keyPressed(var1, var2);
        this.field_5772.keyPressed(var1, var2);
        if (var2 == 15) {
            this.field_5773.setFocused(!this.field_5773.isFocused());
            this.field_5772.setFocused(!this.field_5772.isFocused());
        }

        if (var2 == 28) {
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
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.method_5933("mco.configure.world.edit.title"), this.width / 2, 17, 16777215);
        this.drawWithShadow(this.textRenderer, I18n.method_5933("mco.configure.world.name"), this.field_5776, 43, 10526880);
        this.drawWithShadow(this.textRenderer, I18n.method_5933("mco.configure.world.description"), this.field_5776, 84, 10526880);
        this.field_5773.render();
        this.field_5772.render();
        this.field_5779.method_5071(this, this.textRenderer);
        super.render(var1, var2, var3);
    }
}

