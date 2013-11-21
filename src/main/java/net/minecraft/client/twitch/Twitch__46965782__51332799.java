package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Twitch__46965782__51332799 extends Thread {
    Twitch__46965782__51332799(Twitch__46965782 var1, String var2) {
        super(var2);
        this.f_72679564 = var1;
    }

    @Override
    public void run() {
        this.f_72679564.f_83244301.m_26574744();
    }
}

