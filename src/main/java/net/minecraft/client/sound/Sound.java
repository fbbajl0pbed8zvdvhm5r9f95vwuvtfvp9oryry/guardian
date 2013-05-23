package net.minecraft.client.sound;

import java.net.URL;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Sound {
    private final String path;
    private final URL url;

    public Sound(String var1, URL var2) {
        this.path = var1;
        this.url = var2;
    }

    public String getPath() {
        return this.path;
    }

    public URL getUrl() {
        return this.url;
    }
}

