package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.RealmsServer;

@Environment(EnvType.CLIENT)
class RealmsMainScreen__6734442 extends Thread {
    RealmsMainScreen__6734442(RealmsMainScreen var1) {
        this.f_6388326 = var1;
    }

    @Override
    public void run() {
        try {
            RealmsServer var1 = RealmsMainScreen.m_1046052(this.f_6388326, RealmsMainScreen.m_4915413(this.f_6388326));
            if (var1 != null) {
                RealmsClient var2 = new RealmsClient(RealmsMainScreen.m_4630536(this.f_6388326).getSession());
                RealmsMainScreen.getServerList().serverFound(var1);
                RealmsMainScreen.m_2424240(this.f_6388326).remove(var1);
                var2.deleteInvite(var1.id);
                RealmsMainScreen.getServerList().serverFound(var1);
                RealmsMainScreen.m_2424240(this.f_6388326).remove(var1);
                RealmsMainScreen.m_5000417(this.f_6388326);
            }
        } catch (RealmsException var3) {
            RealmsMainScreen.m_7069684(this.f_6388326).getLogger().severe(var3.toString());
        }
    }
}

