package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.client.realms.dto.ServerInfoValueObject;
import net.minecraft.client.resource.language.I18n;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class ConfigureRealmsServerScreen extends ScreenWithServerInfo {
    private static final Logger LOGGER = LogManager.getLogger();
    private Screen parent;
    private RealmsServer server;
    private TextFieldWidget nameField;
    private final int resetButtonId = 1;
    private final int cancelButtonId = 2;
    private static int nameButtonId = 3;
    private ServerInfoValueObject serverInfo;
    private ButtonWidget resetButton;

    public ConfigureRealmsServerScreen(Screen var1, RealmsServer var2) {
        this.parent = var1;
        this.server = var2;
    }

    @Override
    public void tick() {
        this.nameField.tick();
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons
            .add(
                this.resetButton = new ButtonWidget(
                    1, this.width / 2 - 100, this.height / 4 + 120 + 12, 97, 20, I18n.translate("mco.configure.world.buttons.reset")
                )
            );
        this.buttons.add(new ButtonWidget(2, this.width / 2 + 5, this.height / 4 + 120 + 12, 97, 20, I18n.translate("gui.cancel")));
        this.nameField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 99, 200, 20);
        this.nameField.setFocused(true);
        this.nameField.setMaxLength(32);
        this.nameField.setText("");
        if (this.serverInfo == null) {
            this.buttons.add(new ButtonWidget(nameButtonId, this.width / 2 - 100, 125, 200, 20, I18n.translate("mco.template.default.name")));
        } else {
            this.nameField.setText("");
            this.nameField.setEditable(false);
            this.nameField.setFocused(false);
            this.buttons
                .add(
                    new ButtonWidget(nameButtonId, this.width / 2 - 100, 125, 200, 20, I18n.translate("mco.template.name") + ": " + this.serverInfo.serverName)
                );
        }
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        this.nameField.keyPressed(var1, var2);
        if (var2 == 28 || var2 == 156) {
            this.buttonClicked(this.resetButton);
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 2) {
                this.minecraft.openScreen(this.parent);
            } else if (var1.id == 1) {
                String var2 = I18n.translate("mco.configure.world.reset.question.line1");
                String var3 = I18n.translate("mco.configure.world.reset.question.line2");
                this.minecraft.openScreen(new ConfirmationScreen(this, ConfirmationType.WARNING, var2, var3, 1));
            } else if (var1.id == nameButtonId) {
                this.minecraft.openScreen(new RealmsWorldTemplateScreen(this, this.serverInfo));
            }
        }
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var1 && var2 == 1) {
            this.resetWorld();
        } else {
            this.minecraft.openScreen(this);
        }
    }

    private void resetWorld() {
        ConfigureRealmsServerScreen__ResetWorldTask var1 = new ConfigureRealmsServerScreen__ResetWorldTask(
            this, this.server.id, this.nameField.getText(), this.serverInfo
        );
        RealmsLoadingScreen var2 = new RealmsLoadingScreen(this.minecraft, this.parent, var1);
        var2.start();
        this.minecraft.openScreen(var2);
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.nameField.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("mco.reset.world.title"), this.width / 2, 17, 16777215);
        this.drawCenteredString(this.textRenderer, I18n.translate("mco.reset.world.warning"), this.width / 2, 56, 16711680);
        this.drawString(this.textRenderer, I18n.translate("mco.reset.world.seed"), this.width / 2 - 100, 86, 10526880);
        this.nameField.render();
        super.render(var1, var2, var3);
    }

    void setServerInfo(ServerInfoValueObject var1) {
        this.serverInfo = var1;
    }
}

