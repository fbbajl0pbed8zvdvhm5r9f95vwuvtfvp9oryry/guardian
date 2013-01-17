package net.minecraft.client.realms;

import java.io.IOException;
import java.util.TimerTask;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class RealmsServerList__ServerListTimerTask extends TimerTask {
    RealmsClient f_6202331;

    private RealmsServerList__ServerListTimerTask(RealmsServerList var1) {
        this.f_5041085 = var1;
        this.f_6202331 = new RealmsClient(RealmsServerList.m_9772908(this.f_5041085));
    }

    @Override
    public void run() {
        if (!RealmsServerList.m_0562719(this.f_5041085)) {
            this.getServerList();
        }
    }

    private void getServerList() {
        try {
            RealmsServerList.m_3468307(this.f_5041085, this.f_6202331.listWorlds());
        } catch (RealmsException var2) {
            System.err.println(var2);
        } catch (IOException var3) {
            System.err.println(var3);
        }
    }
}

