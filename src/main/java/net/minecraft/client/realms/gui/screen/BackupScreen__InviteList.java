package net.minecraft.client.realms.gui.screen;

import java.text.DateFormat;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.dto.ServerDataValueObject;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.server.MinecraftServer;

@Environment(EnvType.CLIENT)
class BackupScreen__InviteList extends RealmsListWidget {
    public BackupScreen__InviteList(BackupScreen var1) {
        super(BackupScreen.m_34387197(var1), var1.width, var1.height, 32, var1.height - 64, 36);
        this.f_23664091 = var1;
    }

    @Override
    protected int getInviteListSize() {
        return BackupScreen.m_79690758(this.f_23664091).size() + 1;
    }

    @Override
    protected void m_63499157(int var1, boolean var2) {
        if (var1 < BackupScreen.m_79690758(this.f_23664091).size()) {
            BackupScreen.m_19605510(this.f_23664091, var1);
        }
    }

    @Override
    protected boolean m_09550648(int var1) {
        return var1 == BackupScreen.m_53127254(this.f_23664091);
    }

    @Override
    protected boolean m_09495885(int var1) {
        return false;
    }

    @Override
    protected int getListSize() {
        return this.getInviteListSize() * 36;
    }

    @Override
    protected void renderBackground() {
        this.f_23664091.renderBackground();
    }

    @Override
    protected void m_50169803(int var1, int var2, int var3, int var4, Tesselator var5) {
        if (var1 < BackupScreen.m_79690758(this.f_23664091).size()) {
            this.m_89397186(var1, var2, var3, var4, var5);
        }
    }

    private void m_89397186(int var1, int var2, int var3, int var4, Tesselator var5) {
        ServerDataValueObject var6 = (ServerDataValueObject)BackupScreen.m_79690758(this.f_23664091).get(var1);
        this.f_23664091
            .drawString(
                BackupScreen.m_97125845(this.f_23664091),
                "Backup (" + BackupScreen.formatTimeSinceBackupString(this.f_23664091, MinecraftServer.getTimeMillis() - var6.lastModified.getTime()) + ")",
                var2 + 2,
                var3 + 1,
                16777215
            );
        this.f_23664091.drawString(BackupScreen.m_25138046(this.f_23664091), this.getBackupDate(var6.lastModified), var2 + 2, var3 + 12, 7105644);
    }

    private String getBackupDate(Date var1) {
        return DateFormat.getDateTimeInstance(3, 3).format(var1);
    }
}

