package net.minecraft.client.sound.system;

import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;

@Environment(EnvType.CLIENT)
final class SoundEngine__29941098 extends URLStreamHandler {
    SoundEngine__29941098(Identifier var1) {
        this.id = var1;
    }

    @Override
    protected URLConnection openConnection(URL var1) {
        return new SoundEngine__29941098__57038980(this, var1);
    }
}

