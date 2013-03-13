package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.util.Language;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_1503 extends Screen {
    private Screen field_5880;
    private class_1513 field_5881;
    private TextFieldWidget field_5882;
    private final int field_5883 = 1;
    private final int field_5884 = 2;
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
        Language var1 = Language.getInstance();
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons
            .add(this.field_5885 = new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 96 + 12, var1.translate("mco.configure.world.buttons.reset")));
        this.buttons.add(new ButtonWidget(2, this.width / 2 - 100, this.height / 4 + 120 + 12, var1.translate("gui.cancel")));
        this.field_5882 = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 109, 200, 20);
        this.field_5882.setFocused(true);
        this.field_5882.setMaxLength(32);
        this.field_5882.setText("");
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        this.field_5882.keyPressed(var1, var2);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 2) {
                this.mc.openScreen(this.field_5880);
            } else if (var1.id == 1) {
                class_1504 var2 = new class_1504(this, this.field_5881.field_5904);
                class_1488 var3 = new class_1488(this.mc, this.field_5880, var2);
                var3.method_4972();
                this.mc.openScreen(var3);
            }
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.field_5882.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        Language var4 = Language.getInstance();
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, var4.translate("mco.reset.world.title"), this.width / 2, 17, 16777215);
        this.drawCenteredString(this.textRenderer, var4.translate("mco.reset.world.warning"), this.width / 2, 66, 16711680);
        this.drawWithShadow(this.textRenderer, var4.translate("mco.reset.world.seed"), this.width / 2 - 100, 96, 10526880);
        this.field_5882.render();
        super.render(var1, var2, var3);
    }
}

