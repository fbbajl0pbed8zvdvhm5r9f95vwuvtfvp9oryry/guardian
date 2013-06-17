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
        super(BackupScreen.m_1314035(var1), var1.width, var1.height, 32, var1.height - 64, 36);
        this.f_9214797 = var1;
    }

    @Override
    protected int getInviteListSize() {
        return BackupScreen.m_0072414(this.f_9214797).size() + 1;
    }

    @Override
    protected void m_8363668(int var1, boolean var2) {
        if (var1 < BackupScreen.m_0072414(this.f_9214797).size()) {
            BackupScreen.m_1087149(this.f_9214797, var1);
        }
    }

    @Override
    protected boolean m_8048603(int var1) {
        return var1 == BackupScreen.m_9800022(this.f_9214797);
    }

    @Override
    protected boolean m_9702198(int var1) {
        return false;
    }

    @Override
    protected int getListSize() {
        return this.getInviteListSize() * 36;
    }

    @Override
    protected void renderBackground() {
        this.f_9214797.renderBackground();
    }

    @Override
    protected void m_6859405(int var1, int var2, int var3, int var4, Tesselator var5) {
        if (var1 < BackupScreen.m_0072414(this.f_9214797).size()) {
            this.m_4484630(var1, var2, var3, var4, var5);
        }
    }

    private void m_4484630(int var1, int var2, int var3, int var4, Tesselator var5) {
        ServerDataValueObject var6 = (ServerDataValueObject)BackupScreen.m_0072414(this.f_9214797).get(var1);
        this.f_9214797
            .drawString(
                BackupScreen.m_1964775(this.f_9214797),
                "Backup (" + this.m_8217868(MinecraftServer.getTimeMillis() - var6.lastModified.getTime()) + ")",
                var2 + 2,
                var3 + 1,
                16777215
            );
        this.f_9214797.drawString(BackupScreen.m_0995707(this.f_9214797), this.getBackupDate(var6.lastModified), var2 + 2, var3 + 12, 7105644);
    }

    private String getBackupDate(Date var1) {
        return DateFormat.getDateTimeInstance(3, 3).format(var1);
    }

    private String m_8217868(Long var1) {
        if (var1 < 0L) {
            return "right now";
        } else {
            long var2 = var1 / 1000L;
            if (var2 < 60L) {
                return (var2 == 1L ? "1 second" : var2 + " seconds") + " ago";
            } else if (var2 < 3600L) {
                long var7 = var2 / 60L;
                return (var7 == 1L ? "1 minute" : var7 + " minutes") + " ago";
            } else if (var2 < 86400L) {
                long var6 = var2 / 3600L;
                return (var6 == 1L ? "1 hour" : var6 + " hours") + " ago";
            } else {
                long var4 = var2 / 86400L;
                return (var4 == 1L ? "1 day" : var4 + " days") + " ago";
            }
        }
    }
}

