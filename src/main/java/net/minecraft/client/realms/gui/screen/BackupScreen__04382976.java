package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;

@Environment(EnvType.CLIENT)
class BackupScreen__04382976 extends Thread {
    BackupScreen__04382976(BackupScreen var1) {
        this.f_20250547 = var1;
    }

    @Override
    public void run() {
        RealmsClient var1 = new RealmsClient(BackupScreen.m_57380182(this.f_20250547).getSession());

        try {
            BackupScreen.m_59902113(this.f_20250547, var1.getBackupList(BackupScreen.m_75147626(this.f_20250547)).backupList);
        } catch (RealmsException var3) {
            BackupScreen.m_24128440(this.f_20250547).getLogger().severe(var3.toString());
        }
    }
}

