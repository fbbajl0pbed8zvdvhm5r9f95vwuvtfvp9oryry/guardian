package net.minecraft.client.sound;

import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_57038980;

@Environment(EnvType.CLIENT)
class Sounds__29941098 extends URLStreamHandler {
    Sounds__29941098(Sounds var1) {
        this.f_43917356 = var1;
    }

    @Override
    protected URLConnection openConnection(URL var1) {
        return new C_57038980(this.f_43917356, var1, null);
    }
}

