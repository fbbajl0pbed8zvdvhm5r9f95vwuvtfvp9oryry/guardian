package net.minecraft.client.sound;

import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Sounds__29941098__57038980 extends URLConnection {
    Sounds__29941098__57038980(Sounds__29941098 var1, URL var2, URL var3) {
        super(var2);
        this.f_20215080 = var1;
        this.f_89117755 = var3;
    }

    @Override
    public void connect() {
    }

    @Override
    public InputStream getInputStream() {
        return Sounds.m_85556963(this.f_20215080.f_43917356).getResource(this.f_89117755.getPath()).asStream();
    }
}

