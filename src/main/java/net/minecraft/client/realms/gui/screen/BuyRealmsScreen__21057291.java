package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;

@Environment(EnvType.CLIENT)
class BuyRealmsScreen__21057291 implements Runnable {
    BuyRealmsScreen__21057291(BuyRealmsScreen var1, RealmsClient var2) {
        this.f_02234343 = var1;
        this.f_18411214 = var2;
    }

    @Override
    public void run() {
        try {
            BuyRealmsScreen.m_99788232(this.f_02234343, this.f_18411214.executeMcoStat());
        } catch (RealmsException var2) {
            BuyRealmsScreen.m_31019894().error("Could not get stat");
        }
    }
}

