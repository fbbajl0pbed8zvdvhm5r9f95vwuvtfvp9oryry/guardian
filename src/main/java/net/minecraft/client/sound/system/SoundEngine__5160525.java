package net.minecraft.client.sound.system;

import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;

@Environment(EnvType.CLIENT)
final class SoundEngine__5160525 extends URLStreamHandler {
    SoundEngine__5160525(Identifier var1) {
        this.id = var1;
    }

    @Override
    protected URLConnection openConnection(URL var1) {
        return new SoundEngine__29941098__8790747(this, var1);
    }
}

