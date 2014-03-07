package net.minecraft.client.realms.gui.screen;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.net.URI;
import java.text.DateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.ServerDataValueObject;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.unmapped.C_18203106;
import net.minecraft.unmapped.C_64187860;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class BackupScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ConfigureRealmsWorldScreen parent;
    private final long worldId;
    private final boolean f_61298991;
    private List backupList = Collections.emptyList();
    private BackupScreen__InviteList backupScreen;
    private int inviteId = -1;
    private ButtonWidget f_33162877;
    private ButtonWidget f_68818023;

    public BackupScreen(ConfigureRealmsWorldScreen var1, long var2, boolean var4) {
        this.parent = var1;
        this.worldId = var2;
        this.f_61298991 = var4;
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.backupScreen = new BackupScreen__InviteList(this);
        C_64187860.f_29340829.submit(new BackupScreen__04382976(this));
        this.initButtons();
    }

    private void initButtons() {
        this.buttons.add(this.f_33162877 = new ButtonWidget(2, this.width / 2 + 6, this.height - 52, 153, 20, I18n.translate("mco.backup.button.download")));
        this.buttons.add(this.f_68818023 = new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 153, 20, I18n.translate("mco.backup.button.restore")));
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 74, this.height - 52 + 25, 153, 20, I18n.translate("gui.back")));
        this.f_68818023.active = !this.f_61298991;
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                this.tryRestoreBackup();
            } else if (var1.id == 0) {
                this.minecraft.openScreen(this.parent);
            } else if (var1.id == 2) {
                this.confirmDownloadWorld();
            } else {
                this.backupScreen.buttonClicked(var1);
            }
        }
    }

    private void tryRestoreBackup() {
        if (this.inviteId >= 0 && this.inviteId < this.backupList.size()) {
            Date var1 = ((ServerDataValueObject)this.backupList.get(this.inviteId)).lastModified;
            String var2 = DateFormat.getDateTimeInstance(3, 3).format(var1);
            String var3 = this.formatTimeSinceBackupString(System.currentTimeMillis() - var1.getTime());
            String var4 = I18n.translate("mco.configure.world.restore.question.line1") + " '" + var2 + "' (" + var3 + ")";
            String var5 = I18n.translate("mco.configure.world.restore.question.line2");
            this.minecraft.openScreen(new ConfirmationScreen(this, ConfirmationType.WARNING, var4, var5, 1));
        }
    }

    private void confirmDownloadWorld() {
        String var1 = I18n.translate("mco.configure.world.restore.download.question.line1");
        String var2 = I18n.translate("mco.configure.world.restore.download.question.line2");
        this.minecraft.openScreen(new ConfirmationScreen(this, ConfirmationType.INFO, var1, var2, 2));
    }

    private void downloadWorld() {
        Session var1 = this.minecraft.getSession();
        RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "14w10c", Minecraft.getInstance().getNetworkProxy());

        try {
            String var3 = var2.executeBackupDownload(this.worldId);
            Clipboard var4 = Toolkit.getDefaultToolkit().getSystemClipboard();
            var4.setContents(new StringSelection(var3), null);
            this.openLink(var3);
            this.minecraft.openScreen(this);
        } catch (RealmsException var5) {
            LOGGER.error("Couldn't download world data");
            this.minecraft.openScreen(new C_18203106(var5, this));
        }
    }

    private void openLink(String var1) {
        try {
            URI var2 = new URI(var1);
            Class var3 = Class.forName("java.awt.Desktop");
            Object var4 = var3.getMethod("getDesktop").invoke(null);
            var3.getMethod("browse", URI.class).invoke(var4, var2);
        } catch (Throwable var5) {
            LOGGER.error("Couldn't open link");
        }
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var2 == 1) {
            if (var1) {
                this.configureWorld();
            } else {
                this.minecraft.openScreen(this);
            }
        } else if (var1 && var2 == 2) {
            this.downloadWorld();
        }
    }

    private void configureWorld() {
        ServerDataValueObject var1 = (ServerDataValueObject)this.backupList.get(this.inviteId);
        BackupScreen__RestoreBackupTask var2 = new BackupScreen__RestoreBackupTask(this, var1, null);
        RealmsLoadingScreen var3 = new RealmsLoadingScreen(this.minecraft, this.parent, var2);
        var3.start();
        this.minecraft.openScreen(var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.backupScreen.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, I18n.translate("mco.backup.title"), this.width / 2, 20, 16777215);
        super.render(var1, var2, var3);
    }

    private String formatTimeSinceBackupString(Long var1) {
        if (var1 < 0L) {
            return "right now";
        } else {
            long var2 = var1 / 1000L;
            if (var2 < 60L) {
                return (var2 == 1L ? "1 second" : var2 + " seconds") + " ago";
            } else if (var2 < 3600L) {
                long var7 = var2 / 60L;
                return (var7 == 1L ? "1 minute" : var7 + " minutes") + " ago";
            } else if (var2 < 86400L) {
                long var6 = var2 / 3600L;
                return (var6 == 1L ? "1 hour" : var6 + " hours") + " ago";
            } else {
                long var4 = var2 / 86400L;
                return (var4 == 1L ? "1 day" : var4 + " days") + " ago";
            }
        }
    }
}

