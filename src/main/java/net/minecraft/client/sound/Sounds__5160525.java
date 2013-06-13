package net.minecraft.client.sound;

import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Sounds__5160525 extends URLStreamHandler {
    Sounds__5160525(Sounds var1) {
        this.f_6857229 = var1;
    }

    @Override
    protected URLConnection openConnection(URL var1) {
        return new Sounds__29941098__8790747(this.f_6857229, var1, null);
    }
}

