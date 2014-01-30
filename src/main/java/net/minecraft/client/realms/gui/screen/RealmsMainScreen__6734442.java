package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.unmapped.C_5486983;

@Environment(EnvType.CLIENT)
class RealmsMainScreen__6734442 implements Runnable {
    RealmsMainScreen__6734442(RealmsMainScreen var1) {
        this.f_6388326 = var1;
    }

    @Override
    public void run() {
        try {
            RealmsServer var1 = RealmsMainScreen.m_1046052(this.f_6388326, RealmsMainScreen.m_4915413(this.f_6388326));
            if (var1 != null) {
                Session var2 = RealmsMainScreen.m_4630536(this.f_6388326).getSession();
                RealmsClient var3 = new RealmsClient(var2.getSessionId(), var2.getUsername(), "14w05a", Minecraft.getInstance().getNetworkProxy());
                RealmsMainScreen.getServerList().serverFound(var1);
                RealmsMainScreen.m_2424240(this.f_6388326).remove(var1);
                var3.deleteInvite(var1.id);
                RealmsMainScreen.getServerList().serverFound(var1);
                RealmsMainScreen.m_2424240(this.f_6388326).remove(var1);
                RealmsMainScreen.m_5000417(this.f_6388326);
            }
        } catch (RealmsException var4) {
            RealmsMainScreen.getLogger().error("Couldn't configure world");
            RealmsMainScreen.m_1652139(this.f_6388326).openScreen(new C_5486983(var4, this.f_6388326));
        }
    }
}

