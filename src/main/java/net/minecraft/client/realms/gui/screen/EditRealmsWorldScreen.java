package net.minecraft.client.realms.gui.screen;

import java.io.UnsupportedEncodingException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.unmapped.C_18203106;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class EditRealmsWorldScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private Screen parent;
    private Screen mainScreen;
    private TextFieldWidget serverMotdTextWidget;
    private TextFieldWidget serverNameTextField;
    private RealmsServer server;
    private ButtonWidget doneButton;
    private int width;
    private int buttonLeft;
    private int buttonRight;
    private EditWorldScreenHelper editWorldScreenHelper;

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
        this.width /= 4;
        this.buttonLeft = this.width / 4 - 2;
        this.buttonRight = this.width / 2 + 4;
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons
            .add(
                this.doneButton = new ButtonWidget(
                    0, this.width, this.height / 4 + 120 + 22, this.buttonLeft, 20, I18n.translate("mco.configure.world.buttons.done")
                )
            );
        this.buttons.add(new ButtonWidget(1, this.buttonRight, this.height / 4 + 120 + 22, this.buttonLeft, 20, I18n.translate("gui.cancel")));
        this.serverNameTextField = new TextFieldWidget(4, this.textRenderer, this.width, 56, 212, 20);
        this.serverNameTextField.setFocused(true);
        this.serverNameTextField.setMaxLength(32);
        this.serverNameTextField.setText(this.server.getName());
        this.serverMotdTextWidget = new TextFieldWidget(5, this.textRenderer, this.width, 96, 212, 20);
        this.serverMotdTextWidget.setMaxLength(32);
        this.serverMotdTextWidget.setText(this.server.getMotd());
        this.editWorldScreenHelper = new EditWorldScreenHelper(this.width, this.height, this.width, 122, this.server.difficulty, this.server.gameMode);
        this.buttons.addAll(this.editWorldScreenHelper.buttonList);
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
            } else if (var1.id == 2) {
                this.minecraft.openScreen(new ConfigureRealmsServerScreen(this, this.server));
            } else {
                this.editWorldScreenHelper.buttonClicked(var1);
            }
        }
    }

    private void applyChangesToServer() {
        Session var1 = this.minecraft.getSession();
        RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "14w18a", Minecraft.getInstance().getNetworkProxy());

        try {
            String var3 = this.serverMotdTextWidget.getText() != null && !this.serverMotdTextWidget.getText().trim().equals("")
                ? this.serverMotdTextWidget.getText()
                : null;
            var2.setServerInfo(
                this.server.id, this.serverNameTextField.getText(), var3, this.editWorldScreenHelper.difficulty, this.editWorldScreenHelper.gameMode
            );
            this.server.setName(this.serverNameTextField.getText());
            this.server.setMotd(this.serverMotdTextWidget.getText());
            this.server.difficulty = this.editWorldScreenHelper.difficulty;
            this.server.gameMode = this.editWorldScreenHelper.gameMode;
            this.minecraft.openScreen(new ConfigureRealmsWorldScreen(this.mainScreen, this.server));
        } catch (RealmsException var4) {
            LOGGER.error("Couldn't edit world");
            this.minecraft.openScreen(new C_18203106(var4, this));
        } catch (UnsupportedEncodingException var5) {
            LOGGER.error("Couldn't edit world");
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        this.serverNameTextField.keyPressed(var1, var2);
        this.serverMotdTextWidget.keyPressed(var1, var2);
        if (var2 == 15) {
            this.serverNameTextField.setFocused(!this.serverNameTextField.isFocused());
            this.serverMotdTextWidget.setFocused(!this.serverMotdTextWidget.isFocused());
        }

        if (var2 == 28 || var2 == 156) {
            this.applyChangesToServer();
        }

        this.doneButton.active = this.serverNameTextField.getText() != null && !this.serverNameTextField.getText().trim().equals("");
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.serverMotdTextWidget.mouseClicked(var1, var2, var3);
        this.serverNameTextField.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("mco.configure.world.edit.title"), this.width / 2, 17, 16777215);
        this.drawString(this.textRenderer, I18n.translate("mco.configure.world.name"), this.width, 43, 10526880);
        this.drawString(this.textRenderer, I18n.translate("mco.configure.world.description"), this.width, 84, 10526880);
        this.serverNameTextField.render();
        this.serverMotdTextWidget.render();
        this.editWorldScreenHelper.drawGamemodeDescription(this, this.textRenderer);
        super.render(var1, var2, var3);
    }
}

