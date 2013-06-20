package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;

@Environment(EnvType.CLIENT)
class BackupScreen__9136208 extends Thread {
    BackupScreen__9136208(BackupScreen var1) {
        this.f_7853560 = var1;
    }

    @Override
    public void run() {
        RealmsClient var1 = new RealmsClient(BackupScreen.m_1950279(this.f_7853560).getSession());

        try {
            BackupScreen.m_1350095(this.f_7853560, var1.getBackupList(BackupScreen.m_1477017(this.f_7853560)).backupList);
        } catch (RealmsException var3) {
            BackupScreen.m_9658193(this.f_7853560).getLogger().severe(var3.toString());
        }
    }
}

