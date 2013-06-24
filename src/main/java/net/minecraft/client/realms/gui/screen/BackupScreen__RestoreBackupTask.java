package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.ServerDataValueObject;
import net.minecraft.client.realms.task.RealmsTask;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
class BackupScreen__RestoreBackupTask extends RealmsTask {
    private final ServerDataValueObject serverInfo;

    private BackupScreen__RestoreBackupTask(BackupScreen var1, ServerDataValueObject var2) {
        this.f_7296818 = var1;
        this.serverInfo = var2;
    }

    @Override
    public void run() {
        this.setTitle(I18n.translate("mco.backup.restoring"));

        try {
            RealmsClient var1 = new RealmsClient(this.getMinecraft().getSession());
            var1.setBackupId(BackupScreen.m_1477017(this.f_7296818), this.serverInfo.backupId);

            try {
                Thread.sleep(1000L);
            } catch (InterruptedException var3) {
                Thread.currentThread().interrupt();
            }

            this.getMinecraft().openScreen(BackupScreen.m_0974918(this.f_7296818));
        } catch (RealmsException var4) {
            BackupScreen.m_5132563(this.f_7296818).getLogger().severe(var4.toString());
            this.setMessage(var4.toString());
        } catch (Exception var5) {
            this.setMessage(var5.getLocalizedMessage());
        }
    }
}

