package net.minecraft.client.realms.gui.screen;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.client.resource.language.I18n;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class ConfigureRealmsWorldScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Screen parent;
    private RealmsServer server;
    private ConfigureRealmsWorldScreen__C_80269589 instance;
    private int halfWidthOffset;
    private int buttonDelta;
    private int halfWidth;
    private int id = -1;
    private String playerName;
    private ButtonWidget openButton;
    private ButtonWidget closeButton;
    private ButtonWidget editButton;
    private ButtonWidget resetButton;
    private ButtonWidget inviteButton;
    private ButtonWidget uninviteButton;
    private ButtonWidget subscriptionButton;
    private ButtonWidget backupButton;
    private boolean opened;

    public ConfigureRealmsWorldScreen(Screen var1, RealmsServer var2) {
        this.parent = var1;
        this.server = var2;
    }

    @Override
    public void tick() {
    }

    @Override
    public void init() {
        this.halfWidthOffset = this.width / 2 - 200;
        this.buttonDelta = 180;
        this.halfWidth = this.width / 2;
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        if (this.server.state.equals("CLOSED")) {
            this.buttons
                .add(
                    this.openButton = new ButtonWidget(
                        0, this.halfWidthOffset, this.lineairFunc(12), this.buttonDelta / 2 - 2, 20, I18n.translate("mco.configure.world.buttons.open")
                    )
                );
            this.openButton.active = !this.server.expired;
        } else {
            this.buttons
                .add(
                    this.closeButton = new ButtonWidget(
                        1, this.halfWidthOffset, this.lineairFunc(12), this.buttonDelta / 2 - 2, 20, I18n.translate("mco.configure.world.buttons.close")
                    )
                );
            this.closeButton.active = !this.server.expired;
        }

        this.buttons
            .add(
                this.subscriptionButton = new ButtonWidget(
                    7,
                    this.halfWidthOffset + this.buttonDelta / 2 + 2,
                    this.lineairFunc(12),
                    this.buttonDelta / 2 - 2,
                    20,
                    I18n.translate("mco.configure.world.buttons.subscription")
                )
            );
        this.buttons
            .add(
                this.editButton = new ButtonWidget(
                    5, this.halfWidthOffset, this.lineairFunc(10), this.buttonDelta / 2 - 2, 20, I18n.translate("mco.configure.world.buttons.edit")
                )
            );
        this.buttons
            .add(
                this.resetButton = new ButtonWidget(
                    6,
                    this.halfWidthOffset + this.buttonDelta / 2 + 2,
                    this.lineairFunc(10),
                    this.buttonDelta / 2 - 2,
                    20,
                    I18n.translate("mco.configure.world.buttons.reset")
                )
            );
        this.buttons
            .add(
                this.inviteButton = new ButtonWidget(
                    4, this.halfWidth, this.lineairFunc(10), this.buttonDelta / 2 - 2, 20, I18n.translate("mco.configure.world.buttons.invite")
                )
            );
        this.buttons
            .add(
                this.uninviteButton = new ButtonWidget(
                    3,
                    this.halfWidth + this.buttonDelta / 2 + 2,
                    this.lineairFunc(10),
                    this.buttonDelta / 2 - 2,
                    20,
                    I18n.translate("mco.configure.world.buttons.uninvite")
                )
            );
        this.buttons
            .add(
                this.backupButton = new ButtonWidget(
                    8, this.halfWidth, this.lineairFunc(12), this.buttonDelta / 2 - 2, 20, I18n.translate("mco.configure.world.buttons.backup")
                )
            );
        this.buttons
            .add(
                new ButtonWidget(10, this.halfWidth + this.buttonDelta / 2 + 2, this.lineairFunc(12), this.buttonDelta / 2 - 2, 20, I18n.translate("gui.back"))
            );
        this.instance = new ConfigureRealmsWorldScreen__C_80269589(this);
        this.editButton.active = !this.server.expired;
        this.resetButton.active = !this.server.expired;
        this.inviteButton.active = !this.server.expired;
        this.uninviteButton.active = !this.server.expired;
        this.backupButton.active = !this.server.expired;
    }

    private int lineairFunc(int var1) {
        return 40 + var1 * 13;
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 10) {
                if (this.opened) {
                    ((RealmsMainScreen)this.parent).resetServerId(this.server.id);
                }

                this.minecraft.openScreen(this.parent);
            } else if (var1.id == 5) {
                this.minecraft.openScreen(new EditRealmsWorldScreen(this, this.parent, this.server));
            } else if (var1.id == 1) {
                String var2 = I18n.translate("mco.configure.world.close.question.line1");
                String var3 = I18n.translate("mco.configure.world.close.question.line2");
                this.minecraft.openScreen(new ConfirmationScreen(this, ConfirmationType.INFO, var2, var3, 1));
            } else if (var1.id == 0) {
                this.openWorld();
            } else if (var1.id == 4) {
                this.minecraft.openScreen(new InviteScreen(this.parent, this, this.server));
            } else if (var1.id == 3) {
                this.uninvite();
            } else if (var1.id == 6) {
                this.minecraft.openScreen(new ConfigureRealmsServerScreen(this, this.server));
            } else if (var1.id == 7) {
                this.minecraft.openScreen(new RealmsSubscriptionScreen(this, this.server));
            } else if (var1.id == 8) {
                this.minecraft.openScreen(new BackupScreen(this, this.server.id));
            }
        }
    }

    private void openWorld() {
        Session var1 = this.minecraft.getSession();
        RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "13w41b", Minecraft.getInstance().getNetworkProxy());

        try {
            Boolean var3 = var2.open(this.server.id);
            if (var3) {
                this.opened = true;
                this.server.state = "OPEN";
                this.init();
            }
        } catch (RealmsException var4) {
            LOGGER.error("Couldn't open world", var4);
        } catch (IOException var5) {
            LOGGER.error("Could not parse response opening world");
        }
    }

    private void close() {
        Session var1 = this.minecraft.getSession();
        RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "13w41b", Minecraft.getInstance().getNetworkProxy());

        try {
            boolean var3 = var2.close(this.server.id);
            if (var3) {
                this.opened = true;
                this.server.state = "CLOSED";
                this.init();
            }
        } catch (RealmsException var4) {
            LOGGER.error("Couldn't close world", var4);
        } catch (IOException var5) {
            LOGGER.error("Could not parse response closing world");
        }
    }

    private void uninvite() {
        if (this.id >= 0 && this.id < this.server.invites.size()) {
            this.playerName = (String)this.server.invites.get(this.id);
            ConfirmScreen var1 = new ConfirmScreen(this, "Warning!", I18n.translate("mco.configure.world.uninvite.question") + " '" + this.playerName + "'", 3);
            this.minecraft.openScreen(var1);
        }
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var2 == 3) {
            if (var1) {
                Session var3 = this.minecraft.getSession();
                RealmsClient var4 = new RealmsClient(var3.getSessionId(), var3.getUsername(), "13w41b", Minecraft.getInstance().getNetworkProxy());

                try {
                    var4.deleteInvite(this.server.id, this.playerName);
                } catch (RealmsException var6) {
                    LOGGER.error("Couldn't uninvite user", var6);
                }

                this.removeInvite(this.id);
            }

            this.minecraft.openScreen(new ConfigureRealmsWorldScreen(this.parent, this.server));
        }

        if (var2 == 1) {
            if (var1) {
                this.close();
            }

            this.minecraft.openScreen(this);
        }
    }

    private void removeInvite(int var1) {
        this.server.invites.remove(var1);
    }

    @Override
    protected void keyPressed(char var1, int var2) {
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.instance.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, I18n.translate("mco.configure.world.title"), this.width / 2, 17, 16777215);
        this.drawString(this.textRenderer, I18n.translate("mco.configure.world.name"), this.halfWidthOffset, this.lineairFunc(1), 10526880);
        this.drawString(this.textRenderer, this.server.getName(), this.halfWidthOffset, this.lineairFunc(2), 16777215);
        this.drawString(this.textRenderer, I18n.translate("mco.configure.world.description"), this.halfWidthOffset, this.lineairFunc(4), 10526880);
        this.drawString(this.textRenderer, this.server.getMotd(), this.halfWidthOffset, this.lineairFunc(5), 16777215);
        this.drawString(this.textRenderer, I18n.translate("mco.configure.world.status"), this.halfWidthOffset, this.lineairFunc(7), 10526880);
        this.drawString(this.textRenderer, this.getServerState(), this.halfWidthOffset, this.lineairFunc(8), 16777215);
        this.drawString(this.textRenderer, I18n.translate("mco.configure.world.invited"), this.halfWidth, this.lineairFunc(1), 10526880);
        super.render(var1, var2, var3);
    }

    private String getServerState() {
        if (this.server.expired) {
            return "Expired";
        }

        String var1 = this.server.state.toLowerCase();
        return Character.toUpperCase(var1.charAt(0)) + var1.substring(1);
    }
}

