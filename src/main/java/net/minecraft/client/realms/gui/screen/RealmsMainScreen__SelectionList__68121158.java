package net.minecraft.client.realms.gui.screen;

import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.dto.RealmsServer;

@Environment(EnvType.CLIENT)
class RealmsMainScreen__SelectionList__68121158 implements Runnable {
    RealmsMainScreen__SelectionList__68121158(RealmsMainScreen__SelectionList var1, RealmsServer var2) {
        this.f_37738393 = var1;
        this.server = var2;
    }

    @Override
    public void run() {
        try {
            RealmsMainScreen.getServerPinger().add(this.server);
        } catch (UnknownHostException var2) {
            RealmsMainScreen.getLogger().error("Pinger: Could not resolve host");
        }
    }
}

