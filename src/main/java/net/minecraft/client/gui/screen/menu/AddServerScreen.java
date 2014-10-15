package net.minecraft.client.gui.screen.menu;

import com.google.common.base.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.options.ServerListEntry__ResourcePackStatus;
import net.minecraft.client.resource.language.I18n;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class AddServerScreen extends Screen {
    private final Screen parent;
    private final ServerListEntry server;
    private TextFieldWidget addressField;
    private TextFieldWidget serverNameField;
    private ButtonWidget resourcePackButton;
    private Predicate addressFilter = new AddServerScreen__21424390(this);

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
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 96 + 18, I18n.translate("addServer.add")));
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 120 + 18, I18n.translate("gui.cancel")));
        this.buttons
            .add(
                this.resourcePackButton = new ButtonWidget(
                    2,
                    this.width / 2 - 100,
                    this.height / 4 + 72,
                    I18n.translate("addServer.resourcePack") + ": " + this.server.getResourcePackStatus().getMessage().getFormattedString()
                )
            );
        this.serverNameField = new TextFieldWidget(0, this.textRenderer, this.width / 2 - 100, 66, 200, 20);
        this.serverNameField.setFocused(true);
        this.serverNameField.setText(this.server.name);
        this.addressField = new TextFieldWidget(1, this.textRenderer, this.width / 2 - 100, 106, 200, 20);
        this.addressField.setMaxLength(128);
        this.addressField.setText(this.server.ip);
        this.addressField.setFilter(this.addressFilter);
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
            if (var1.id == 2) {
                this.server
                    .setResourcePackStatus(
                        ServerListEntry__ResourcePackStatus.values()[(this.server.getResourcePackStatus().ordinal() + 1)
                            % ServerListEntry__ResourcePackStatus.values().length]
                    );
                this.resourcePackButton.message = I18n.translate("addServer.resourcePack")
                    + ": "
                    + this.server.getResourcePackStatus().getMessage().getFormattedString();
            } else if (var1.id == 1) {
                this.parent.confirmResult(false, 0);
            } else if (var1.id == 0) {
                this.server.name = this.serverNameField.getText();
                this.server.ip = this.addressField.getText();
                this.parent.confirmResult(true, 0);
            }
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        this.serverNameField.keyPressed(var1, var2);
        this.addressField.keyPressed(var1, var2);
        if (var2 == 15) {
            this.serverNameField.setFocused(!this.serverNameField.isFocused());
            this.addressField.setFocused(!this.addressField.isFocused());
        }

        if (var2 == 28 || var2 == 156) {
            this.buttonClicked((ButtonWidget)this.buttons.get(0));
        }

        ((ButtonWidget)this.buttons.get(0)).active = this.addressField.getText().length() > 0
            && this.addressField.getText().split(":").length > 0
            && this.serverNameField.getText().length() > 0;
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.addressField.mouseClicked(var1, var2, var3);
        this.serverNameField.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("addServer.title"), this.width / 2, 17, 16777215);
        this.drawString(this.textRenderer, I18n.translate("addServer.enterName"), this.width / 2 - 100, 53, 10526880);
        this.drawString(this.textRenderer, I18n.translate("addServer.enterIp"), this.width / 2 - 100, 94, 10526880);
        this.serverNameField.render();
        this.addressField.render();
        super.render(var1, var2, var3);
    }
}

