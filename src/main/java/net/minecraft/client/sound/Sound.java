package net.minecraft.client.sound;

import java.net.URL;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Sound {
    public String field_2257;
    public URL field_2258;

    public Sound(String var1, URL var2) {
        this.field_2257 = var1;
        this.field_2258 = var2;
    }
}

