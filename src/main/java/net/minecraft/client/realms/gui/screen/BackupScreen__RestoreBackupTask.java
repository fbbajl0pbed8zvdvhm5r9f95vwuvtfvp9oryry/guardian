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
            Session var1 = BackupScreen.m_58034497(this.f_19716062).getSession();
            RealmsClient var2 = new RealmsClient(var1.getId(), var1.getUsername(), "13w38b", Minecraft.getInstance().getNetworkProxy());
            var2.setBackupId(BackupScreen.m_75147626(this.f_19716062), this.serverInfo.backupId);

            try {
                Thread.sleep(1000L);
            } catch (InterruptedException var4) {
                Thread.currentThread().interrupt();
            }

            this.getMinecraft().openScreen(BackupScreen.m_51475994(this.f_19716062));
        } catch (RealmsException var5) {
            BackupScreen.m_96132692(this.f_19716062).getLogger().severe(var5.toString());
            this.setMessage(var5.toString());
        } catch (Exception var6) {
            this.setMessage(var6.getLocalizedMessage());
        }
    }
}

