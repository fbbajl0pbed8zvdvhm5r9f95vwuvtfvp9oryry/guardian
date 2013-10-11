package net.minecraft.client.realms.gui.screen;

import java.io.IOException;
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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class InviteScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private TextFieldWidget textField;
    private RealmsServer server;
    private final Screen parent;
    private final ConfigureRealmsWorldScreen configureWorldScreen;
    private final int inviteButtonId = 0;
    private final int cancelButtonId = 1;
    private String couldNotInviteError = "Could not invite the provided name";
    private String error;
    private boolean isError;

    public InviteScreen(Screen var1, ConfigureRealmsWorldScreen var2, RealmsServer var3) {
        this.parent = var1;
        this.configureWorldScreen = var2;
        this.server = var3;
    }

    @Override
    public void tick() {
        this.textField.tick();
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 96 + 12, I18n.translate("mco.configure.world.buttons.invite")));
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 120 + 12, I18n.translate("gui.cancel")));
        this.textField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 66, 200, 20);
        this.textField.setFocused(true);
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                this.minecraft.openScreen(this.configureWorldScreen);
            } else if (var1.id == 0) {
                Session var2 = this.minecraft.getSession();
                RealmsClient var3 = new RealmsClient(var2.getSessionId(), var2.getUsername(), "13w41b", Minecraft.getInstance().getNetworkProxy());
                if (this.textField.getText() == null || this.textField.getText().isEmpty()) {
                    return;
                }

                try {
                    RealmsServer var4 = var3.executeInvite(this.server.id, this.textField.getText());
                    if (var4 != null) {
                        this.server.invites = var4.invites;
                        this.minecraft.openScreen(new ConfigureRealmsWorldScreen(this.parent, this.server));
                    } else {
                        this.setError(this.couldNotInviteError);
                    }
                } catch (RealmsException var5) {
                    LOGGER.error("Couldn't invite user", var5);
                    this.setError(var5.error);
                } catch (IOException var6) {
                    LOGGER.error("Couldn't parse response inviting user", var6);
                    this.setError(this.couldNotInviteError);
                }
            }
        }
    }

    private void setError(String var1) {
        this.isError = true;
        this.error = var1;
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        this.textField.keyPressed(var1, var2);
        if (var2 == 15) {
            if (this.textField.isFocused()) {
                this.textField.setFocused(false);
            } else {
                this.textField.setFocused(true);
            }
        }

        if (var2 == 28 || var2 == 156) {
            this.buttonClicked((ButtonWidget)this.buttons.get(0));
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.textField.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawString(this.textRenderer, I18n.translate("mco.configure.world.invite.profile.name"), this.width / 2 - 100, 53, 10526880);
        if (this.isError) {
            this.drawCenteredString(this.textRenderer, this.error, this.width / 2, 100, 16711680);
        }

        this.textField.render();
        super.render(var1, var2, var3);
    }
}

