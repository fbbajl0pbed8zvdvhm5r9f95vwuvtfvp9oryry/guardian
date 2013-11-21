package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Twitch__46965782__9620726 extends Thread {
    Twitch__46965782__9620726(Twitch__9220821 var1, String var2) {
        super(var2);
        this.f_4700232 = var1;
    }

    @Override
    public void run() {
        this.f_4700232.f_2965796.m_3652798();
    }
}

