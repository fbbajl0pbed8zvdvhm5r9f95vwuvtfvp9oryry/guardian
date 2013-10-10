package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;

@Environment(EnvType.CLIENT)
class BackupScreen__9136208 extends Thread {
    BackupScreen__9136208(BackupScreen var1, String var2) {
        super(var2);
        this.f_7853560 = var1;
    }

    @Override
    public void run() {
        Session var1 = BackupScreen.m_1950279(this.f_7853560).getSession();
        RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "13w41a", Minecraft.getInstance().getNetworkProxy());

        try {
            BackupScreen.m_1350095(this.f_7853560, var2.getBackupList(BackupScreen.m_1477017(this.f_7853560)).backupList);
        } catch (RealmsException var4) {
            BackupScreen.m_7525285().error("Couldn't request backups", var4);
        }
    }
}

