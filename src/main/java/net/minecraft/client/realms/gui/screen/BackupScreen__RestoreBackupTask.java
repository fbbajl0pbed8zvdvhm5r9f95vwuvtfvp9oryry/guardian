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
import net.minecraft.unmapped.C_18203106;

@Environment(EnvType.CLIENT)
class BackupScreen__RestoreBackupTask extends RealmsTask {
    private final ServerDataValueObject serverInfo;

    private BackupScreen__RestoreBackupTask(BackupScreen var1, ServerDataValueObject var2) {
        this.f_19716062 = var1;
        this.serverInfo = var2;
    }

    @Override
    public void run() {
        this.setTitle(I18n.translate("mco.backup.restoring"));

        try {
            if (this.isCancelled()) {
                return;
            }

            Session var1 = BackupScreen.m_24128440(this.f_19716062).getSession();
            RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "14w03a", Minecraft.getInstance().getNetworkProxy());
            var2.setBackupId(BackupScreen.m_75147626(this.f_19716062), this.serverInfo.backupId);

            try {
                Thread.sleep(1000L);
            } catch (InterruptedException var4) {
                Thread.currentThread().interrupt();
            }

            if (this.isCancelled()) {
                return;
            }

            this.getMinecraft().openScreen(BackupScreen.m_51475994(this.f_19716062));
        } catch (RealmsException var5) {
            if (this.isCancelled()) {
                return;
            }

            BackupScreen.m_75877761().error("Couldn't restore backup");
            BackupScreen.m_33221662(this.f_19716062).openScreen(new C_18203106(var5, BackupScreen.m_51475994(this.f_19716062)));
        } catch (Exception var6) {
            if (this.isCancelled()) {
                return;
            }

            BackupScreen.m_75877761().error("Couldn't restore backup");
            this.setMessage(var6.getLocalizedMessage());
        }
    }
}

