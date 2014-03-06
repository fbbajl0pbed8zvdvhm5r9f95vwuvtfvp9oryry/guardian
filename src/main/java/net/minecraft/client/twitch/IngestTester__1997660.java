package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.broadcast.IStatCallbacks;
import tv.twitch.broadcast.RTMPState;
import tv.twitch.broadcast.StatType;

@Environment(EnvType.CLIENT)
class IngestTester__1997660 implements IStatCallbacks {
    IngestTester__1997660(IngestTester var1) {
        this.f_2127018 = var1;
    }

    @Override
    public void statCallback(StatType var1, long var2) {
        switch (var1) {
            case TTV_ST_RTMPSTATE:
                this.f_2127018.rtmpState = RTMPState.lookupValue((int)var2);
                break;
            case TTV_ST_RTMPDATASENT:
                this.f_2127018.f_3206753 = var2;
        }
    }
}

