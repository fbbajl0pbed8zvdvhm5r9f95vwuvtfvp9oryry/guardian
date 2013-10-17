package net.minecraft.client.sound.system;

import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
class SoundEngine__29941098__57038980 extends URLConnection {
    SoundEngine__29941098__57038980(SoundEngine__29941098 var1, URL var2) {
        super(var2);
        this.handler = var1;
    }

    @Override
    public void connect() {
    }

    @Override
    public InputStream getInputStream() {
        return Minecraft.getInstance().getResourceManager().getResource(this.handler.id).asStream();
    }
}

