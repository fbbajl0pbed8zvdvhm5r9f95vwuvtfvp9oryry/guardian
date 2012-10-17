package net.minecraft.client.gui.screen.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.locale.Language;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class AddServerScreen extends Screen {
    private Screen parent;
    private TextFieldWidget addressField;
    private TextFieldWidget serverNameField;
    private ServerListEntry server;

    public AddServerScreen(Screen var1, ServerListEntry var2) {
        this.parent = var1;
        this.server = var2;
    }

    @Override
    public void tick() {
        this.serverNameField.tick();
        this.addressField.tick();
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 96 + 12, var1.translate("addServer.add")));
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 120 + 12, var1.translate("gui.cancel")));
        this.buttons
            .add(
                new ButtonWidget(
                    2,
                    this.width / 2 - 100,
                    this.height / 4 + 72,
                    var1.translate("addServer.hideAddress") + ": " + (this.server.hideAddress() ? var1.translate("gui.yes") : var1.translate("gui.no"))
                )
            );
        this.serverNameField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 66, 200, 20);
        this.serverNameField.setFocused(true);
        this.serverNameField.setText(this.server.name);
        this.addressField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 106, 200, 20);
        this.addressField.setMaxLength(128);
        this.addressField.setText(this.server.ip);
        ((ButtonWidget)this.buttons.get(0)).active = this.addressField.getText().length() > 0
            && this.addressField.getText().split(":").length > 0
            && this.serverNameField.getText().length() > 0;
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                this.parent.confirmResult(false, 0);
            } else if (var1.id == 0) {
                this.server.name = this.serverNameField.getText();
                this.server.ip = this.addressField.getText();
                this.parent.confirmResult(true, 0);
            } else if (var1.id == 2) {
                Language var2 = Language.getInstance();
                this.server.setHideAdress(!this.server.hideAddress());
                ((ButtonWidget)this.buttons.get(2)).message = var2.translate("addServer.hideAddress")
                    + ": "
                    + (this.server.hideAddress() ? var2.translate("gui.yes") : var2.translate("gui.no"));
            }
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        this.serverNameField.keyPressed(var1, var2);
        this.addressField.keyPressed(var1, var2);
        if (var1 == '\t') {
            if (this.serverNameField.isFocused()) {
                this.serverNameField.setFocused(false);
                this.addressField.setFocused(true);
            } else {
                this.serverNameField.setFocused(true);
                this.addressField.setFocused(false);
            }
        }

        if (var1 == '\r') {
            this.buttonClicked((ButtonWidget)this.buttons.get(0));
        }

        ((ButtonWidget)this.buttons.get(0)).active = this.addressField.getText().length() > 0
            && this.addressField.getText().split(":").length > 0
            && this.serverNameField.getText().length() > 0;
        if (((ButtonWidget)this.buttons.get(0)).active) {
            String var3 = this.addressField.getText().trim();
            String[] var4 = var3.split(":");
            if (var4.length > 2) {
                ((ButtonWidget)this.buttons.get(0)).active = false;
            }
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.addressField.mouseClicked(var1, var2, var3);
        this.serverNameField.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        Language var4 = Language.getInstance();
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, var4.translate("addServer.title"), this.width / 2, this.height / 4 - 60 + 20, 16777215);
        this.drawString(this.textRenderer, var4.translate("addServer.enterName"), this.width / 2 - 100, 53, 10526880);
        this.drawString(this.textRenderer, var4.translate("addServer.enterIp"), this.width / 2 - 100, 94, 10526880);
        this.serverNameField.render();
        this.addressField.render();
        super.render(var1, var2, var3);
    }
}

