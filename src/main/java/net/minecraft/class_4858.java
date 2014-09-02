package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.twitch.StreamController;
import tv.twitch.broadcast.IStatCallbacks;
import tv.twitch.broadcast.StatType;

@Environment(EnvType.CLIENT)
class class_4858 implements IStatCallbacks {
    class_4858(StreamController var1) {
        this.field_11349 = var1;
    }

    @Override
    public void statCallback(StatType var1, long var2) {
    }
}

