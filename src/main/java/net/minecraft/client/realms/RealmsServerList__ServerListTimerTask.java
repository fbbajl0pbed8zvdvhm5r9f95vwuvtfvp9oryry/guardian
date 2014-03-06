package net.minecraft.client.realms;

import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.unmapped.C_16001007;

@Environment(EnvType.CLIENT)
class RealmsServerList__ServerListTimerTask implements Runnable {
    private RealmsServerList__ServerListTimerTask(RealmsServerList var1) {
        this.f_09197007 = var1;
    }

    @Override
    public void run() {
        if (RealmsServerList.m_91873456(this.f_09197007)) {
            this.getServerList();
        }
    }

    private void getServerList() {
        try {
            Session var1 = Minecraft.getInstance().getSession();
            if (var1 != null) {
                RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "14w10b", Minecraft.getInstance().getNetworkProxy());
                List var3 = var2.listWorlds().servers;
                if (var3 != null) {
                    RealmsServerList.m_56995489(this.f_09197007, var3);
                    RealmsServerList.m_86154275(this.f_09197007, var3);
                    RealmsServerList.m_45576044(this.f_09197007).put(C_16001007.SERVER_LIST.toString(), true);
                }
            }
        } catch (RealmsException var4) {
            RealmsServerList.getLogger().error("Couldn't get server list", var4);
        } catch (IOException var5) {
            RealmsServerList.getLogger().error("Couldn't parse response from server getting list");
        }
    }
}

