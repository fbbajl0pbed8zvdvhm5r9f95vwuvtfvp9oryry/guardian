package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.twitch.TwitchStream;
import tv.twitch.broadcast.IStatCallbacks;
import tv.twitch.broadcast.RTMPState;
import tv.twitch.broadcast.StatType;

@Environment(EnvType.CLIENT)
class class_4864 implements IStatCallbacks {
    class_4864(TwitchStream var1) {
        this.field_11388 = var1;
    }

    @Override
    public void statCallback(StatType var1, long var2) {
        switch (var1) {
            case TTV_ST_RTMPSTATE:
                this.field_11388.rtmpState = RTMPState.lookupValue((int)var2);
                break;
            case TTV_ST_RTMPDATASENT:
                this.field_11388.field_8309 = var2;
        }
    }
}

