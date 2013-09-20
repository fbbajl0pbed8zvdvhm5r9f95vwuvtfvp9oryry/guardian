package net.minecraft.client.realms;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.TimerTask;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
class RealmsServerList__ServerListTimerTask extends TimerTask {
    private RealmsClient f_61995368;

    private RealmsServerList__ServerListTimerTask(RealmsServerList var1) {
        this.f_09197007 = var1;
    }

    @Override
    public void run() {
        if (!RealmsServerList.m_25253675(this.f_09197007)) {
            this.setSubscriptionStatus();
            this.getServerList();
            this.setServerList();
        }
    }

    private void getServerList() {
        try {
            if (RealmsServerList.m_80239309(this.f_09197007) != null) {
                this.f_61995368 = new RealmsClient(
                    RealmsServerList.m_80239309(this.f_09197007).getId(),
                    RealmsServerList.m_80239309(this.f_09197007).getUsername(),
                    "13w38b",
                    Minecraft.getInstance().getNetworkProxy()
                );
                List var1 = this.f_61995368.listWorlds().servers;
                if (var1 != null) {
                    this.sortServerList(var1);
                    RealmsServerList.m_86154275(this.f_09197007, var1);
                }
            }
        } catch (RealmsException var2) {
            Minecraft.getInstance().getLogger().severe(var2.toString());
        } catch (IOException var3) {
            Minecraft.getInstance().getLogger().warning("Realms: could not parse response from server");
        }
    }

    private void setServerList() {
        try {
            if (RealmsServerList.m_80239309(this.f_09197007) != null) {
                int var1 = this.f_61995368.executeNumberOfPendingInvites();
                RealmsServerList.m_53583673(this.f_09197007, var1);
            }
        } catch (RealmsException var2) {
            Minecraft.getInstance().getLogger().severe(var2.toString());
        }
    }

    private void setSubscriptionStatus() {
        try {
            if (RealmsServerList.m_80239309(this.f_09197007) != null) {
                RealmsClient var1 = new RealmsClient(
                    RealmsServerList.m_80239309(this.f_09197007).getId(),
                    RealmsServerList.m_80239309(this.f_09197007).getUsername(),
                    "13w38b",
                    Minecraft.getInstance().getNetworkProxy()
                );
                RealmsServerList.m_89658504(this.f_09197007, var1.payumentUnused());
            }
        } catch (RealmsException var2) {
            Minecraft.getInstance().getLogger().severe(var2.toString());
            RealmsServerList.m_89658504(this.f_09197007, 0);
        }
    }

    private void sortServerList(List var1) {
        Collections.sort(var1, new RealmsServerList__ServerComparator(this, RealmsServerList.m_80239309(this.f_09197007).getUsername(), null));
    }
}

