package net.minecraft.client.realms;

import java.io.IOException;
import java.util.TimerTask;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class RealmsServerList__ServerListTimerTask extends TimerTask {
    RealmsClient f_61995368;

    private RealmsServerList__ServerListTimerTask(RealmsServerList var1) {
        this.f_09197007 = var1;
        this.f_61995368 = new RealmsClient(RealmsServerList.m_80239309(this.f_09197007));
    }

    @Override
    public void run() {
        if (!RealmsServerList.m_25253675(this.f_09197007)) {
            this.getServerList();
        }
    }

    private void getServerList() {
        try {
            RealmsServerList.m_86154275(this.f_09197007, this.f_61995368.listWorlds());
        } catch (RealmsException var2) {
            System.err.println(var2);
        } catch (IOException var3) {
            System.err.println(var3);
        }
    }
}

