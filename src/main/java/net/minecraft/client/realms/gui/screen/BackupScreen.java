package net.minecraft.client.realms.gui.screen;

import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.realms.dto.ServerDataValueObject;
import net.minecraft.client.resource.language.I18n;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class BackupScreen extends Screen {
    private final ConfigureRealmsWorldScreen parent;
    private final long worldId;
    private List backupList = Collections.emptyList();
    private BackupScreen__InviteList backupScreen;
    private int inviteId = -1;
    private ButtonWidget f_93292542;

    public BackupScreen(ConfigureRealmsWorldScreen var1, long var2) {
        this.parent = var1;
        this.worldId = var2;
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.backupScreen = new BackupScreen__InviteList(this);
        new BackupScreen__04382976(this).start();
        this.initButtons();
    }

    private void initButtons() {
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 6, this.height - 52, 153, 20, I18n.translate("gui.back")));
        this.buttons.add(this.f_93292542 = new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 153, 20, I18n.translate("mco.backup.button.restore")));
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                String var2 = I18n.translate("mco.configure.world.restore.question.line1");
                String var3 = I18n.translate("mco.configure.world.restore.question.line2");
                this.minecraft.openScreen(new ConfirmationScreen(this, ConfirmationType.WARNING, var2, var3, 1));
            } else if (var1.id == 0) {
                this.minecraft.openScreen(this.parent);
            } else {
                this.backupScreen.buttonClicked(var1);
            }
        }
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var1 && var2 == 1) {
            this.configureWorld();
        } else {
            this.minecraft.openScreen(this);
        }
    }

    private void configureWorld() {
        if (this.inviteId >= 0 && this.inviteId < this.backupList.size()) {
            ServerDataValueObject var1 = (ServerDataValueObject)this.backupList.get(this.inviteId);
            BackupScreen__RestoreBackupTask var2 = new BackupScreen__RestoreBackupTask(this, var1, null);
            RealmsLoadingScreen var3 = new RealmsLoadingScreen(this.minecraft, this.parent, var2);
            var3.start();
            this.minecraft.openScreen(var3);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.backupScreen.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, I18n.translate("mco.backup.title"), this.width / 2, 20, 16777215);
        super.render(var1, var2, var3);
    }
}

