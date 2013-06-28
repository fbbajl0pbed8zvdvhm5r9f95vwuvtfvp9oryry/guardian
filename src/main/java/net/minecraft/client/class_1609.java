package net.minecraft.client;

import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_1609 extends Screen {
    private final class_1619 field_6348;
    private class_1625 field_6349;
    private List field_6350 = Collections.emptyList();
    private class_1611 field_6351;
    private int field_6352 = -1;
    private ButtonWidget field_6353;

    public class_1609(class_1619 var1, class_1625 var2) {
        this.field_6348 = var1;
        this.field_6349 = var2;
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.field_6351 = new class_1611(this);
        new class_1610(this).start();
        this.method_5627();
    }

    private void method_5627() {
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 6, this.height - 52, 153, 20, I18n.method_5933("gui.cancel")));
        this.buttons
            .add(this.field_6353 = new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 153, 20, I18n.method_5933("mco.template.button.select")));
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                this.method_5629();
            } else if (var1.id == 0) {
                this.field_6348.method_5685(null);
                this.client.setScreen(this.field_6348);
            } else {
                this.field_6351.method_4991(var1);
            }
        }
    }

    private void method_5629() {
        if (this.field_6352 >= 0 && this.field_6352 < this.field_6350.size()) {
            this.field_6348.method_5685(this.field_6350.get(this.field_6352));
            this.client.setScreen(this.field_6348);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.field_6351.method_4986(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, I18n.method_5933("mco.template.title"), this.width / 2, 20, 16777215);
        super.render(var1, var2, var3);
    }
}

