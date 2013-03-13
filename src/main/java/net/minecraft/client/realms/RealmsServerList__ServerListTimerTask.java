package net.minecraft.client.realms;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TimerTask;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.dto.RealmsServer;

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
            List var1 = this.f_6202331.listWorlds().servers;
            this.sortServerList(var1);
            RealmsServerList.m_3468307(this.f_5041085, var1);
        } catch (RealmsException var2) {
        } catch (IOException var3) {
            System.err.println(var3);
        }
    }

    private void sortServerList(List var1) {
        ArrayList var2 = new ArrayList();
        ArrayList var3 = new ArrayList();

        for (RealmsServer var5 : var1) {
            if (var5.owner.equals(RealmsServerList.m_9772908(this.f_5041085).username)) {
                var2.add(var5);
            } else {
                var3.add(var5);
            }
        }

        Collections.sort(var2);
        Collections.sort(var3);
        var1.clear();
        var1.addAll(var2);
        var1.addAll(var3);
    }
}

