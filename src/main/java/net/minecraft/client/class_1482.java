package net.minecraft.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.util.Language;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_1482 extends Screen {
    private Screen field_5751;
    private TextFieldWidget field_5753;
    private TextFieldWidget field_5752;
    private String field_5754;
    private String field_5755;
    private static int field_5756 = 0;
    private static int field_5757 = 1;
    private static int field_22342 = 2;
    private volatile List field_22343;
    private volatile class_4528 field_22344 = null;
    private boolean field_5758 = false;
    private String field_5759 = "You must enter a name!";

    public class_1482(Screen var1) {
        super.buttons = Collections.synchronizedList(new ArrayList());
        this.field_5751 = var1;
    }

    @Override
    public void tick() {
        this.field_5752.tick();
        this.field_5753.tick();
        this.field_5754 = this.field_5752.getText();
        this.field_5755 = this.field_5753.getText();
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(field_5756, this.width / 2 - 100, this.height / 4 + 120 + 17, 97, 20, var1.translate("mco.create.world")));
        this.buttons.add(new ButtonWidget(field_5757, this.width / 2 + 5, this.height / 4 + 120 + 17, 95, 20, var1.translate("gui.cancel")));
        this.field_5752 = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 55, 200, 20);
        this.field_5752.setFocused(true);
        if (this.field_5754 != null) {
            this.field_5752.setText(this.field_5754);
        }

        this.field_5753 = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 95, 200, 20);
        this.field_5753.setMaxLength(128);
        if (this.field_5755 != null) {
            this.field_5753.setText(this.field_5755);
        }

        this.method_21780();
    }

    private void method_21780() {
        if (this.field_22344 == null) {
            new class_1534(this).start();
        } else {
            this.buttons.add(new ButtonWidget(field_22342, this.width / 2 - 100, 135, this.field_22344.field_22355));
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
                this.mc.openScreen(this.field_5751);
            } else if (var1.id == field_5756) {
                this.method_4966();
            } else if (var1.id == field_22342) {
                class_4526 var2 = new class_4526(this, this.field_22343, this.field_22344, this.field_5752.getText(), this.field_5753.getText());
                this.mc.openScreen(var2);
            }
        }
    }

    private void method_4966() {
        if (this.method_4967()) {
            String var1 = this.field_5753.getText() != null && !this.field_5753.getText().trim().equals("")
                ? this.field_5753.getText()
                : "Minecraft Realms Server";
            class_1483 var2 = new class_1483(this, this.field_5752.getText(), var1, this.field_22344 == null ? "NO_LOCATION" : this.field_22344.field_22354);
            class_1488 var3 = new class_1488(this.mc, this.field_5751, var2);
            var3.method_4972();
            this.mc.openScreen(var3);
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
        if (var1 == '\t') {
            if (this.field_5752.isFocused()) {
                this.field_5752.setFocused(false);
                this.field_5753.setFocused(true);
            } else {
                this.field_5752.setFocused(true);
                this.field_5753.setFocused(false);
            }
        }

        if (var1 == '\r') {
            this.buttonClicked((ButtonWidget)this.buttons.get(0));
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.field_5753.mouseClicked(var1, var2, var3);
        this.field_5752.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        Language var4 = Language.getInstance();
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, var4.translate("mco.selectServer.create"), this.width / 2, 11, 16777215);
        this.drawWithShadow(this.textRenderer, var4.translate("mco.configure.world.name"), this.width / 2 - 100, 42, 10526880);
        this.drawWithShadow(this.textRenderer, var4.translate("mco.configure.world.description"), this.width / 2 - 100, 83, 10526880);
        if (this.field_22344 != null) {
            this.drawWithShadow(this.textRenderer, var4.translate("mco.configure.world.location"), this.width / 2 - 100, 124, 10526880);
        }

        if (this.field_5758) {
            this.drawCenteredString(this.textRenderer, this.field_5759, this.width / 2, 167, 16711680);
        }

        this.field_5752.render();
        this.field_5753.render();
        super.render(var1, var2, var3);
    }

    public void method_21776(class_4528 var1, String var2, String var3) {
        this.field_22344 = var1;
        this.field_5752.setText(var2);
        this.field_5753.setText(var3);
    }
}

