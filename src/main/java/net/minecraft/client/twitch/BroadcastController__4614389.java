package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.broadcast.IStatCallbacks;
import tv.twitch.broadcast.StatType;

@Environment(EnvType.CLIENT)
class BroadcastController__4614389 implements IStatCallbacks {
    BroadcastController__4614389(BroadcastController var1) {
        this.f_6905974 = var1;
    }

    @Override
    public void statCallback(StatType var1, long var2) {
    }
}

