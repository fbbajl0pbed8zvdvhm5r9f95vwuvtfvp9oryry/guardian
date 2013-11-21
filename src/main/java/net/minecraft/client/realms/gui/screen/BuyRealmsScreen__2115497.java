package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;

@Environment(EnvType.CLIENT)
class BuyRealmsScreen__2115497 implements Runnable {
    BuyRealmsScreen__2115497(BuyRealmsScreen var1, RealmsClient var2) {
        this.f_4550442 = var1;
        this.f_5873640 = var2;
    }

    @Override
    public void run() {
        try {
            BuyRealmsScreen.m_1874081(this.f_4550442, this.f_5873640.executeMcoStat());
        } catch (RealmsException var2) {
            BuyRealmsScreen.m_4989255().error("Could not get stat");
        }
    }
}

