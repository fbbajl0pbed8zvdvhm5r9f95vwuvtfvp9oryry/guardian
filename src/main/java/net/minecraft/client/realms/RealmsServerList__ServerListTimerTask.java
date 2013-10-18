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
    private RealmsClient f_6202331;

    private RealmsServerList__ServerListTimerTask(RealmsServerList var1) {
        this.f_5041085 = var1;
    }

    @Override
    public void run() {
        if (!RealmsServerList.m_0562719(this.f_5041085)) {
            this.setSubscriptionStatus();
            this.getServerList();
            this.setServerList();
        }
    }

    private void getServerList() {
        try {
            if (RealmsServerList.m_9772908(this.f_5041085) != null) {
                this.f_6202331 = new RealmsClient(
                    RealmsServerList.m_9772908(this.f_5041085).getSessionId(),
                    RealmsServerList.m_9772908(this.f_5041085).getUsername(),
                    "13w42b",
                    Minecraft.getInstance().getNetworkProxy()
                );
                List var1 = this.f_6202331.listWorlds().servers;
                if (var1 != null) {
                    this.sortServerList(var1);
                    RealmsServerList.m_3468307(this.f_5041085, var1);
                }
            }
        } catch (RealmsException var2) {
            RealmsServerList.getLogger().error("Couldn't get server list", var2);
        } catch (IOException var3) {
            RealmsServerList.getLogger().error("Couldn't parse response from server getting list");
        }
    }

    private void setServerList() {
        try {
            if (RealmsServerList.m_9772908(this.f_5041085) != null) {
                int var1 = this.f_6202331.executeNumberOfPendingInvites();
                RealmsServerList.m_0279676(this.f_5041085, var1);
            }
        } catch (RealmsException var2) {
            RealmsServerList.getLogger().error("Couldn't get pending invite count", var2);
        }
    }

    private void setSubscriptionStatus() {
        try {
            if (RealmsServerList.m_9772908(this.f_5041085) != null) {
                RealmsClient var1 = new RealmsClient(
                    RealmsServerList.m_9772908(this.f_5041085).getSessionId(),
                    RealmsServerList.m_9772908(this.f_5041085).getUsername(),
                    "13w42b",
                    Minecraft.getInstance().getNetworkProxy()
                );
                RealmsServerList.m_4486933(this.f_5041085, var1.payumentUnused());
            }
        } catch (RealmsException var2) {
            RealmsServerList.getLogger().error("Couldn't get token count", var2);
            RealmsServerList.m_4486933(this.f_5041085, 0);
        }
    }

    private void sortServerList(List var1) {
        Collections.sort(var1, new RealmsServerList__ServerComparator(this, RealmsServerList.m_9772908(this.f_5041085).getUsername(), null));
    }
}

