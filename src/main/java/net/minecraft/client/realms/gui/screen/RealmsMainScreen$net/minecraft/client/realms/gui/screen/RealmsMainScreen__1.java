package net.minecraft.client.realms.gui.screen.RealmsMainScreen$net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.gui.screen.RealmsMainScreen;

@Environment(EnvType.CLIENT)
class RealmsMainScreen__1 extends Thread {
    RealmsMainScreen__1(RealmsMainScreen var1) {
        this.f_6388326 = var1;
    }

    @Override
    public void run() {
        RealmsClient var1 = new RealmsClient(RealmsMainScreen.m_4630536(this.f_6388326).session.id);

        try {
            RealmsMainScreen.m_6104930(this.f_6388326, var1.payumentUnused());
        } catch (Exception var3) {
            RealmsMainScreen.m_6104930(this.f_6388326, 0);
        }
    }
}

