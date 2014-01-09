package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.ServerDataValueObject;
import net.minecraft.client.realms.task.RealmsTask;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.unmapped.C_5486983;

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
            if (this.isCancelled()) {
                return;
            }

            Session var1 = BackupScreen.m_9658193(this.f_7296818).getSession();
            RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "14w02b", Minecraft.getInstance().getNetworkProxy());
            var2.setBackupId(BackupScreen.m_1477017(this.f_7296818), this.serverInfo.backupId);

            try {
                Thread.sleep(1000L);
            } catch (InterruptedException var4) {
                Thread.currentThread().interrupt();
            }

            if (this.isCancelled()) {
                return;
            }

            this.getMinecraft().openScreen(BackupScreen.m_0974918(this.f_7296818));
        } catch (RealmsException var5) {
            if (this.isCancelled()) {
                return;
            }

            BackupScreen.m_7525285().error("Couldn't restore backup");
            BackupScreen.m_2784145(this.f_7296818).openScreen(new C_5486983(var5, BackupScreen.m_0974918(this.f_7296818)));
        } catch (Exception var6) {
            if (this.isCancelled()) {
                return;
            }

            BackupScreen.m_7525285().error("Couldn't restore backup");
            this.setMessage(var6.getLocalizedMessage());
        }
    }
}

