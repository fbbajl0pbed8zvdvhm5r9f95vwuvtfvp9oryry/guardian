package net.minecraft.client.realms.gui.screen;

import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.RealmsWorldLocationValueObject;
import net.minecraft.client.realms.dto.RealmsWorldLocationsValueObject;
import net.minecraft.locale.Language;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class CreateRealmsServerScreen extends Screen {
    private Screen parent;
    private TextFieldWidget f_95320447;
    private TextFieldWidget nameField;
    private static int createWorldButtonId = 0;
    private static int cancelButtonId = 1;
    private static int chooseWorldButtonId = 2;
    private List f_37915560;
    private RealmsWorldLocationValueObject location = null;
    private boolean nameIsEmpty = false;
    private String emptyNameError = "Enter both name and description!";

    public CreateRealmsServerScreen(Screen var1) {
        this.parent = var1;
    }

    @Override
    public void tick() {
        this.nameField.tick();
        this.f_95320447.tick();
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(createWorldButtonId, this.width / 2 - 100, this.height / 4 + 120 + 17, 97, 20, var1.translate("mco.create.world")));
        this.buttons.add(new ButtonWidget(cancelButtonId, this.width / 2 + 5, this.height / 4 + 120 + 17, 95, 20, var1.translate("gui.cancel")));
        this.nameField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 55, 200, 20);
        this.nameField.setFocused(true);
        this.f_95320447 = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 95, 200, 20);
        this.f_95320447.setMaxLength(128);
        this.m_83297428();
    }

    private void m_83297428() {
        if (this.location == null) {
            try {
                RealmsClient var1 = new RealmsClient(this.minecraft.session.id);
                RealmsWorldLocationsValueObject var2 = var1.getWorldsLocation();
                this.f_37915560 = var2.locations;
                this.location = var2.suggestion;
                this.buttons.add(new ButtonWidget(chooseWorldButtonId, this.width / 2 - 100, 135, this.location.name));
            } catch (RealmsException var3) {
            } catch (IOException var4) {
            }
        } else {
            this.buttons.add(new ButtonWidget(chooseWorldButtonId, this.width / 2 - 100, 135, this.location.name));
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
            } else if (var1.id == chooseWorldButtonId) {
                CreateRealmsWorldScreen var2 = new CreateRealmsWorldScreen(
                    this, this.f_37915560, this.location, this.nameField.getText(), this.f_95320447.getText()
                );
                this.minecraft.openScreen(var2);
            }
        }
    }

    private void tryCreateServer() {
        if (this.hasName()) {
            CreateRealmsServerScreen__CreateWorldTask var1 = new CreateRealmsServerScreen__CreateWorldTask(
                this, this.nameField.getText(), this.f_95320447.getText(), this.location.id
            );
            RealmsLoadingScreen var2 = new RealmsLoadingScreen(this.minecraft, this.parent, var1);
            this.minecraft.openScreen(var2);
        }
    }

    private boolean hasName() {
        this.nameIsEmpty = this.nameField.getText() == null
            || this.nameField.getText().trim().equals("")
            || this.f_95320447.getText() == null
            || this.f_95320447.getText().trim().equals("");
        return !this.nameIsEmpty;
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        this.nameField.keyPressed(var1, var2);
        this.f_95320447.keyPressed(var1, var2);
        if (var1 == '\t') {
            if (this.nameField.isFocused()) {
                this.nameField.setFocused(false);
                this.f_95320447.setFocused(true);
            } else {
                this.nameField.setFocused(true);
                this.f_95320447.setFocused(false);
            }
        }

        if (var1 == '\r') {
            this.buttonClicked((ButtonWidget)this.buttons.get(0));
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.f_95320447.mouseClicked(var1, var2, var3);
        this.nameField.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        Language var4 = Language.getInstance();
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, var4.translate("mco.selectServer.create"), this.width / 2, 11, 16777215);
        this.drawString(this.textRenderer, var4.translate("mco.configure.world.name"), this.width / 2 - 100, 42, 10526880);
        this.drawString(this.textRenderer, var4.translate("mco.configure.world.description"), this.width / 2 - 100, 83, 10526880);
        if (this.location != null) {
            this.drawString(this.textRenderer, var4.translate("mco.configure.world.location"), this.width / 2 - 100, 124, 10526880);
        }

        if (this.nameIsEmpty) {
            this.drawCenteredString(this.textRenderer, this.emptyNameError, this.width / 2 - 100, 167, 16711680);
        }

        this.nameField.render();
        this.f_95320447.render();
        super.render(var1, var2, var3);
    }

    public void m_13837016(RealmsWorldLocationValueObject var1, String var2, String var3) {
        this.location = var1;
        this.nameField.setText(var2);
        this.f_95320447.setText(var3);
    }
}

