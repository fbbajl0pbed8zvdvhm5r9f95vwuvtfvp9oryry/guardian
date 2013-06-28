package net.minecraft.client;

import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundLoader;

@Environment(EnvType.CLIENT)
class class_1685 extends URLStreamHandler {
    class_1685(SoundLoader var1) {
        this.field_6681 = var1;
    }

    @Override
    protected URLConnection openConnection(URL var1) {
        return new class_1686(this.field_6681, var1, null);
    }
}

