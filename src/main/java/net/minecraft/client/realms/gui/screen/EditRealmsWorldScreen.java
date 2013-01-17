package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.locale.Language;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class EditRealmsWorldScreen extends Screen {
    private Screen parent;
    private Screen mainScreen;
    private TextFieldWidget serverMotdTextWidget;
    private TextFieldWidget serverNameTextField;
    private RealmsServer server;
    private ButtonWidget doneButton;

    public EditRealmsWorldScreen(Screen var1, Screen var2, RealmsServer var3) {
        this.parent = var1;
        this.mainScreen = var2;
        this.server = var3;
    }

    @Override
    public void tick() {
        this.serverNameTextField.tick();
        this.serverMotdTextWidget.tick();
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons
            .add(this.doneButton = new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 96 + 12, var1.translate("mco.configure.world.buttons.done")));
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 120 + 12, var1.translate("gui.cancel")));
        this.serverNameTextField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 66, 200, 20);
        this.serverNameTextField.setFocused(true);
        this.serverNameTextField.setMaxLength(32);
        this.serverNameTextField.setText(this.server.getName());
        this.serverMotdTextWidget = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 106, 200, 20);
        this.serverMotdTextWidget.setMaxLength(32);
        this.serverMotdTextWidget.setText(this.server.getMotd());
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                this.minecraft.openScreen(this.parent);
            } else if (var1.id == 0) {
                this.applyChangesToServer();
            }
        }
    }

    private void applyChangesToServer() {
        RealmsClient var1 = new RealmsClient(this.minecraft.session.id);

        try {
            var1.setServerInfo(this.server.id, this.serverNameTextField.getText(), this.serverMotdTextWidget.getText());
            this.server.setName(this.serverNameTextField.getText());
            this.server.setMotd(this.serverMotdTextWidget.getText());
            this.minecraft.openScreen(new ConfigureRealmsWorldScreen(this.mainScreen, this.server));
        } catch (Exception var3) {
            System.err.println("Could not update the world");
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        this.serverNameTextField.keyPressed(var1, var2);
        this.serverMotdTextWidget.keyPressed(var1, var2);
        if (var1 == '\t') {
            if (this.serverNameTextField.isFocused()) {
                this.serverNameTextField.setFocused(false);
                this.serverMotdTextWidget.setFocused(true);
            } else {
                this.serverNameTextField.setFocused(true);
                this.serverMotdTextWidget.setFocused(false);
            }
        }

        if (var1 == '\r') {
            this.applyChangesToServer();
        }

        this.doneButton.active = this.serverNameTextField.getText() != null
            && !this.serverNameTextField.getText().trim().equals("")
            && this.serverMotdTextWidget.getText() != null
            && !this.serverMotdTextWidget.getText().equals("");
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.serverMotdTextWidget.mouseClicked(var1, var2, var3);
        this.serverNameTextField.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        Language var4 = Language.getInstance();
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, var4.translate("mco.configure.world.edit.title"), this.width / 2, 17, 16777215);
        this.drawString(this.textRenderer, var4.translate("mco.configure.world.name"), this.width / 2 - 100, 53, 10526880);
        this.drawString(this.textRenderer, var4.translate("mco.configure.world.description"), this.width / 2 - 100, 94, 10526880);
        this.serverNameTextField.render();
        this.serverMotdTextWidget.render();
        super.render(var1, var2, var3);
    }
}

