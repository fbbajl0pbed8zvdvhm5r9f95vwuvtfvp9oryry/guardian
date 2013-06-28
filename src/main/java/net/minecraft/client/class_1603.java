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
public class class_1603 extends Screen {
    private final class_1480 field_6322;
    private final long field_6323;
    private List field_6324 = Collections.emptyList();
    private class_1605 field_6325;
    private int field_6326 = -1;
    private ButtonWidget field_6327;

    public class_1603(class_1480 var1, long var2) {
        this.field_6322 = var1;
        this.field_6323 = var2;
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.field_6325 = new class_1605(this);
        new class_1604(this).start();
        this.method_5605();
    }

    private void method_5605() {
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 6, this.height - 52, 153, 20, I18n.method_5933("gui.back")));
        this.buttons.add(this.field_6327 = new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 153, 20, I18n.method_5933("mco.backup.button.restore")));
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                String var2 = I18n.method_5933("mco.configure.world.restore.question.line1");
                String var3 = I18n.method_5933("mco.configure.world.restore.question.line2");
                this.client.setScreen(new class_1487(this, class_1608.WARNING, var2, var3, 1));
            } else if (var1.id == 0) {
                this.client.setScreen(this.field_6322);
            } else {
                this.field_6325.method_4991(var1);
            }
        }
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var1 && var2 == 1) {
            this.method_5607();
        } else {
            this.client.setScreen(this);
        }
    }

    private void method_5607() {
        if (this.field_6326 >= 0 && this.field_6326 < this.field_6324.size()) {
            class_1621 var1 = (class_1621)this.field_6324.get(this.field_6326);
            class_1606 var2 = new class_1606(this, var1, null);
            class_1488 var3 = new class_1488(this.client, this.field_6322, var2);
            var3.method_4972();
            this.client.setScreen(var3);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.field_6325.method_4986(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, I18n.method_5933("mco.backup.title"), this.width / 2, 20, 16777215);
        super.render(var1, var2, var3);
    }
}

