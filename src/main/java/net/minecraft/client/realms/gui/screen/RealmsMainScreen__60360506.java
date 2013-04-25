package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClient;

@Environment(EnvType.CLIENT)
class RealmsMainScreen__60360506 extends Thread {
    RealmsMainScreen__60360506(RealmsMainScreen var1) {
        this.f_64291686 = var1;
    }

    @Override
    public void run() {
        RealmsClient var1 = new RealmsClient(RealmsMainScreen.m_38791715(this.f_64291686).getSession());

        try {
            RealmsMainScreen.m_79204045(this.f_64291686, var1.payumentUnused());
        } catch (Exception var3) {
            RealmsMainScreen.m_79204045(this.f_64291686, 0);
        }
    }
}

