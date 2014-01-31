package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.unmapped.C_18203106;

@Environment(EnvType.CLIENT)
class RealmsMainScreen__60360506 implements Runnable {
    RealmsMainScreen__60360506(RealmsMainScreen var1) {
        this.f_64291686 = var1;
    }

    @Override
    public void run() {
        try {
            RealmsServer var1 = RealmsMainScreen.m_07895366(this.f_64291686, RealmsMainScreen.m_32962775(this.f_64291686));
            if (var1 != null) {
                Session var2 = RealmsMainScreen.m_38791715(this.f_64291686).getSession();
                RealmsClient var3 = new RealmsClient(var2.getSessionId(), var2.getUsername(), "14w05b", Minecraft.getInstance().getNetworkProxy());
                RealmsMainScreen.getServerList().serverFound(var1);
                RealmsMainScreen.m_91919171(this.f_64291686).remove(var1);
                var3.deleteInvite(var1.id);
                RealmsMainScreen.getServerList().serverFound(var1);
                RealmsMainScreen.m_91919171(this.f_64291686).remove(var1);
                RealmsMainScreen.m_92644590(this.f_64291686);
            }
        } catch (RealmsException var4) {
            RealmsMainScreen.getLogger().error("Couldn't configure world");
            RealmsMainScreen.m_53435499(this.f_64291686).openScreen(new C_18203106(var4, this.f_64291686));
        }
    }
}

