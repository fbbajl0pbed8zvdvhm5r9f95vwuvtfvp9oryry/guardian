package net.minecraft.client;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_1612 extends Screen {
    private final Screen field_6358;
    private class_1616 field_6359;
    private List field_6360 = Lists.newArrayList();
    private int field_6361 = -1;

    public class_1612(Screen var1) {
        this.field_6358 = var1;
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.field_6359 = new class_1616(this);
        new class_1613(this).start();
        this.method_5659();
    }

    private void method_5659() {
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 153, 20, I18n.method_5933("mco.invites.button.accept")));
        this.buttons.add(new ButtonWidget(2, this.width / 2 + 6, this.height - 52, 153, 20, I18n.method_5933("mco.invites.button.reject")));
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 75, this.height - 28, 153, 20, I18n.method_5933("gui.back")));
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                this.method_5663();
            } else if (var1.id == 0) {
                this.client.setScreen(this.field_6358);
            } else if (var1.id == 2) {
                this.method_5661();
            } else {
                this.field_6359.method_4991(var1);
            }
        }
    }

    private void method_5661() {
        if (this.field_6361 >= 0 && this.field_6361 < this.field_6360.size()) {
            new class_1614(this).start();
        }
    }

    private void method_5663() {
        if (this.field_6361 >= 0 && this.field_6361 < this.field_6360.size()) {
            new class_1615(this).start();
        }
    }

    private void method_5665() {
        int var1 = this.field_6361;
        if (this.field_6360.size() - 1 == this.field_6361) {
            this.field_6361--;
        }

        this.field_6360.remove(var1);
        if (this.field_6360.size() == 0) {
            this.field_6361 = -1;
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.field_6359.method_4986(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, I18n.method_5933("mco.invites.title"), this.width / 2, 20, 16777215);
        super.render(var1, var2, var3);
    }
}

