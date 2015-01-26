package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.resource.language.I18n;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class DirectConnectScreen extends Screen {
    private final Screen parent;
    private final ServerListEntry server;
    private TextFieldWidget serverField;

    public DirectConnectScreen(Screen screen, ServerListEntry serverListEntry) {
        this.parent = screen;
        this.server = serverListEntry;
    }

    @Override
    public void tick() {
        this.serverField.tick();
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 96 + 12, I18n.translate("selectServer.select")));
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 120 + 12, I18n.translate("gui.cancel")));
        this.serverField = new TextFieldWidget(2, this.textRenderer, this.width / 2 - 100, 116, 200, 20);
        this.serverField.setMaxLength(128);
        this.serverField.setFocused(true);
        this.serverField.setText(this.minecraft.options.lastServer);
        this.buttons.get(0).active = this.serverField.getText().length() > 0 && this.serverField.getText().split(":").length > 0;
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
        this.minecraft.options.lastServer = this.serverField.getText();
        this.minecraft.options.save();
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.active) {
            if (buttonWidget.id == 1) {
                this.parent.confirmResult(false, 0);
            } else if (buttonWidget.id == 0) {
                this.server.ip = this.serverField.getText();
                this.parent.confirmResult(true, 0);
            }
        }
    }

    @Override
    protected void keyPressed(char c, int i) {
        if (this.serverField.keyPressed(c, i)) {
            this.buttons.get(0).active = this.serverField.getText().length() > 0 && this.serverField.getText().split(":").length > 0;
        } else if (i == 28 || i == 156) {
            this.buttonClicked(this.buttons.get(0));
        }
    }

    @Override
    protected void mouseClicked(int i, int j, int k) {
        super.mouseClicked(i, j, k);
        this.serverField.mouseClicked(i, j, k);
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("selectServer.direct"), this.width / 2, 20, 16777215);
        this.drawString(this.textRenderer, I18n.translate("addServer.enterIp"), this.width / 2 - 100, 100, 10526880);
        this.serverField.render();
        super.render(i, j, f);
    }
}

