package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.broadcast.IStatCallbacks;
import tv.twitch.broadcast.RTMPState;
import tv.twitch.broadcast.StatType;

@Environment(EnvType.CLIENT)
class IngestTester__40857366 implements IStatCallbacks {
    IngestTester__40857366(IngestTester var1) {
        this.f_30008818 = var1;
    }

    @Override
    public void statCallback(StatType var1, long var2) {
        switch (var1) {
            case TTV_ST_RTMPSTATE:
                this.f_30008818.rtmpState = RTMPState.lookupValue((int)var2);
                break;
            case TTV_ST_RTMPDATASENT:
                this.f_30008818.f_48970418 = var2;
        }
    }
}

