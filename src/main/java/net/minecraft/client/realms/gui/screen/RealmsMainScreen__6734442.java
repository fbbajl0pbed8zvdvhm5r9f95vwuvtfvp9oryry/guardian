package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClient;

@Environment(EnvType.CLIENT)
class RealmsMainScreen__6734442 extends Thread {
    RealmsMainScreen__6734442(RealmsMainScreen var1) {
        this.f_6388326 = var1;
    }

    @Override
    public void run() {
        RealmsClient var1 = new RealmsClient(RealmsMainScreen.m_4630536(this.f_6388326).getSession());

        try {
            RealmsMainScreen.m_6104930(this.f_6388326, var1.payumentUnused());
        } catch (Exception var3) {
            RealmsMainScreen.m_6104930(this.f_6388326, 0);
        }
    }
}

