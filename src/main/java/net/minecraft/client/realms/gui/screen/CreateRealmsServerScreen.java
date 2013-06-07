package net.minecraft.client.realms.gui.screen;

import java.util.ArrayList;
import java.util.Collections;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.realms.dto.ServerInfoValueObject;
import net.minecraft.locale.Language;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class CreateRealmsServerScreen extends ScreenWithServerInfo {
    private Screen parent;
    private TextFieldWidget nameField;
    private TextFieldWidget f_95320447;
    private String name;
    private String f_75082076;
    private static int createWorldButtonId = 0;
    private static int cancelButtonId = 1;
    private static int setNameButtonId = 2;
    private boolean nameIsEmpty = false;
    private String emptyNameError = "You must enter a name!";
    private ServerInfoValueObject serverInfo;

    public CreateRealmsServerScreen(Screen var1) {
        super.buttons = Collections.synchronizedList(new ArrayList());
        this.parent = var1;
    }

    @Override
    public void tick() {
        this.nameField.tick();
        this.name = this.nameField.getText();
        this.f_95320447.tick();
        this.f_75082076 = this.f_95320447.getText();
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(createWorldButtonId, this.width / 2 - 100, this.height / 4 + 120 + 17, 97, 20, var1.translate("mco.create.world")));
        this.buttons.add(new ButtonWidget(cancelButtonId, this.width / 2 + 5, this.height / 4 + 120 + 17, 95, 20, var1.translate("gui.cancel")));
        this.nameField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 65, 200, 20);
        this.nameField.setFocused(true);
        if (this.name != null) {
            this.nameField.setText(this.name);
        }

        this.f_95320447 = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 111, 200, 20);
        if (this.f_75082076 != null) {
            this.f_95320447.setText(this.f_75082076);
        }

        if (this.serverInfo == null) {
            this.buttons.add(new ButtonWidget(setNameButtonId, this.width / 2 - 100, 147, 200, 20, var1.translate("mco.template.default.name")));
        } else {
            this.f_95320447.setText("");
            this.f_95320447.setEditable(false);
            this.f_95320447.setFocused(false);
            this.buttons
                .add(
                    new ButtonWidget(
                        setNameButtonId, this.width / 2 - 100, 147, 200, 20, var1.translate("mco.template.name") + ": " + this.serverInfo.serverName
                    )
                );
        }
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == cancelButtonId) {
                this.minecraft.openScreen(this.parent);
            } else if (var1.id == createWorldButtonId) {
                this.tryCreateServer();
            } else if (var1.id == setNameButtonId) {
                this.minecraft.openScreen(new RealmsWorldTemplateScreen(this, this.serverInfo));
            }
        }
    }

    private void tryCreateServer() {
        if (this.hasName()) {
            CreateRealmsServerScreen__CreateWorldTask var1 = new CreateRealmsServerScreen__CreateWorldTask(
                this, this.nameField.getText(), "Minecraft Realms Server", this.f_75082076, this.serverInfo
            );
            RealmsLoadingScreen var2 = new RealmsLoadingScreen(this.minecraft, this.parent, var1);
            var2.start();
            this.minecraft.openScreen(var2);
        }
    }

    private boolean hasName() {
        this.nameIsEmpty = this.nameField.getText() == null || this.nameField.getText().trim().equals("");
        return !this.nameIsEmpty;
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        this.nameField.keyPressed(var1, var2);
        this.f_95320447.keyPressed(var1, var2);
        if (var1 == '\t') {
            this.nameField.setFocused(!this.nameField.isFocused());
            this.f_95320447.setFocused(!this.f_95320447.isFocused());
        }

        if (var1 == '\r') {
            this.buttonClicked((ButtonWidget)this.buttons.get(0));
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.nameField.mouseClicked(var1, var2, var3);
        this.f_95320447.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        Language var4 = Language.getInstance();
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, var4.translate("mco.selectServer.create"), this.width / 2, 11, 16777215);
        this.drawString(this.textRenderer, var4.translate("mco.configure.world.name"), this.width / 2 - 100, 52, 10526880);
        this.drawString(this.textRenderer, var4.translate("mco.create.world.seed"), this.width / 2 - 100, 98, 10526880);
        if (this.nameIsEmpty) {
            this.drawCenteredString(this.textRenderer, this.emptyNameError, this.width / 2, 167, 16711680);
        }

        this.nameField.render();
        this.f_95320447.render();
        super.render(var1, var2, var3);
    }

    public void setServerInfo(ServerInfoValueObject var1) {
        this.serverInfo = var1;
    }
}

