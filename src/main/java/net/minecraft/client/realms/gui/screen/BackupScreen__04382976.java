package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;

@Environment(EnvType.CLIENT)
class BackupScreen__04382976 extends Thread {
    BackupScreen__04382976(BackupScreen var1, String var2) {
        super(var2);
        this.f_20250547 = var1;
    }

    @Override
    public void run() {
        Session var1 = BackupScreen.m_57380182(this.f_20250547).getSession();
        RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "13w43a", Minecraft.getInstance().getNetworkProxy());

        try {
            BackupScreen.m_59902113(this.f_20250547, var2.getBackupList(BackupScreen.m_75147626(this.f_20250547)).backupList);
        } catch (RealmsException var4) {
            BackupScreen.m_75877761().error("Couldn't request backups", var4);
        }
    }
}

