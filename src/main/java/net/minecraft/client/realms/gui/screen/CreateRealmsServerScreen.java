package net.minecraft.client.realms.gui.screen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.realms.dto.RealmsWorldLocationValueObject;
import net.minecraft.client.realms.gui.screen.CreateRealmsServerScreen$net.minecraft.client.realms.gui.screen.CreateRealmsServerScreen__1;
import net.minecraft.locale.Language;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class CreateRealmsServerScreen extends Screen {
    private Screen parent;
    private TextFieldWidget f_5831416;
    private TextFieldWidget nameField;
    private String name;
    private String f_6997032;
    private static int createWorldButtonId = 0;
    private static int cancelButtonId = 1;
    private static int chooseWorldButtonId = 2;
    private volatile List<RealmsWorldLocationValueObject> f_8908747;
    private volatile RealmsWorldLocationValueObject location = null;
    private boolean nameIsEmpty = false;
    private String emptyNameError = "You must enter a name!";

    public CreateRealmsServerScreen(Screen var1) {
        super.buttons = Collections.synchronizedList(new ArrayList<>());
        this.parent = var1;
    }

    @Override
    public void tick() {
        this.nameField.tick();
        this.f_5831416.tick();
        this.name = this.nameField.getText();
        this.f_6997032 = this.f_5831416.getText();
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
        if (this.name != null) {
            this.nameField.setText(this.name);
        }

        this.f_5831416 = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 95, 200, 20);
        this.f_5831416.setMaxLength(128);
        if (this.f_6997032 != null) {
            this.f_5831416.setText(this.f_6997032);
        }

        this.m_7323841();
    }

    private void m_7323841() {
        if (this.location == null) {
            new CreateRealmsServerScreen__1(this).start();
        } else {
            this.buttons.add(new ButtonWidget(chooseWorldButtonId, this.width / 2 - 100, 135, this.location.locationName));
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
                    this, this.f_8908747, this.location, this.nameField.getText(), this.f_5831416.getText()
                );
                this.minecraft.openScreen(var2);
            }
        }
    }

    private void tryCreateServer() {
        if (this.hasName()) {
            String var1 = this.f_5831416.getText() != null && !this.f_5831416.getText().trim().equals("")
                ? this.f_5831416.getText()
                : "Minecraft Realms Server";
            CreateRealmsServerScreen__CreateWorldTask var2 = new CreateRealmsServerScreen__CreateWorldTask(
                this, this.nameField.getText(), var1, this.location == null ? "NO_LOCATION" : this.location.locationId
            );
            RealmsLoadingScreen var3 = new RealmsLoadingScreen(this.minecraft, this.parent, var2);
            var3.start();
            this.minecraft.openScreen(var3);
        }
    }

    private boolean hasName() {
        this.nameIsEmpty = this.nameField.getText() == null || this.nameField.getText().trim().equals("");
        return !this.nameIsEmpty;
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        this.nameField.keyPressed(var1, var2);
        this.f_5831416.keyPressed(var1, var2);
        if (var1 == '\t') {
            if (this.nameField.isFocused()) {
                this.nameField.setFocused(false);
                this.f_5831416.setFocused(true);
            } else {
                this.nameField.setFocused(true);
                this.f_5831416.setFocused(false);
            }
        }

        if (var1 == '\r') {
            this.buttonClicked(this.buttons.get(0));
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.f_5831416.mouseClicked(var1, var2, var3);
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
            this.drawCenteredString(this.textRenderer, this.emptyNameError, this.width / 2, 167, 16711680);
        }

        this.nameField.render();
        this.f_5831416.render();
        super.render(var1, var2, var3);
    }

    public void m_8513563(RealmsWorldLocationValueObject var1, String var2, String var3) {
        this.location = var1;
        this.nameField.setText(var2);
        this.f_5831416.setText(var3);
    }
}

