package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.multiplayer.ServerResourcePackMode;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.resource.language.I18n;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class AddServerScreen extends Screen {
    private final Screen parent;
    private final ServerInfo server;
    private TextFieldWidget addressField;
    private TextFieldWidget serverNameField;
    private ButtonWidget resourcePackOptionButton;

    public AddServerScreen(Screen var1, ServerInfo var2) {
        this.parent = var1;
        this.server = var2;
    }

    @Override
    public void method_21936() {
        this.serverNameField.tick();
        this.addressField.tick();
    }

    @Override
    public void method_21947() {
        Keyboard.enableRepeatEvents(true);
        this.field_22537.clear();
        this.field_22537.add(new ButtonWidget(0, this.field_22535 / 2 - 100, this.field_22536 / 4 + 96 + 18, I18n.translate("addServer.add")));
        this.field_22537.add(new ButtonWidget(1, this.field_22535 / 2 - 100, this.field_22536 / 4 + 120 + 18, I18n.translate("gui.cancel")));
        this.field_22537
            .add(
                this.resourcePackOptionButton = new ButtonWidget(
                    2,
                    this.field_22535 / 2 - 100,
                    this.field_22536 / 4 + 72,
                    I18n.translate("addServer.resourcePack") + ": " + this.server.method_6849().getText().asFormattedString()
                )
            );
        this.serverNameField = new TextFieldWidget(this.field_22540, this.field_22535 / 2 - 100, 66, 200, 20);
        this.serverNameField.setFocused(true);
        this.serverNameField.setText(this.server.name);
        this.addressField = new TextFieldWidget(this.field_22540, this.field_22535 / 2 - 100, 106, 200, 20);
        this.addressField.setMaxLength(128);
        this.addressField.setText(this.server.address);
        ((ButtonWidget)this.field_22537.get(0)).field_22511 = this.addressField.getText().length() > 0
            && this.addressField.getText().split(":").length > 0
            && this.serverNameField.getText().length() > 0;
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 2) {
                this.server.method_6846(ServerResourcePackMode.values()[(this.server.method_6849().ordinal() + 1) % ServerResourcePackMode.values().length]);
                this.resourcePackOptionButton.field_22510 = I18n.translate("addServer.resourcePack")
                    + ": "
                    + this.server.method_6849().getText().asFormattedString();
            } else if (var1.id == 1) {
                this.parent.confirmResult(false, 0);
            } else if (var1.id == 0) {
                this.server.name = this.serverNameField.getText();
                this.server.address = this.addressField.getText();
                this.parent.confirmResult(true, 0);
            }
        }
    }

    @Override
    protected void method_21924(char var1, int var2) {
        this.serverNameField.keyPressed(var1, var2);
        this.addressField.keyPressed(var1, var2);
        if (var2 == 15) {
            this.serverNameField.setFocused(!this.serverNameField.isFocused());
            this.addressField.setFocused(!this.addressField.isFocused());
        }

        if (var2 == 28 || var2 == 156) {
            this.method_21930((ButtonWidget)this.field_22537.get(0));
        }

        ((ButtonWidget)this.field_22537.get(0)).field_22511 = this.addressField.getText().length() > 0
            && this.addressField.getText().split(":").length > 0
            && this.serverNameField.getText().length() > 0;
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
        this.addressField.mouseClicked(var1, var2, var3);
        this.serverNameField.mouseClicked(var1, var2, var3);
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, I18n.translate("addServer.title"), this.field_22535 / 2, 17, 16777215);
        this.method_21884(this.field_22540, I18n.translate("addServer.enterName"), this.field_22535 / 2 - 100, 53, 10526880);
        this.method_21884(this.field_22540, I18n.translate("addServer.enterIp"), this.field_22535 / 2 - 100, 94, 10526880);
        this.serverNameField.render();
        this.addressField.render();
        super.method_21925(var1, var2, var3);
    }
}

