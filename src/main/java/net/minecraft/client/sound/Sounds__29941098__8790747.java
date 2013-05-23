package net.minecraft.client.sound;

import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Sounds__29941098__8790747 extends URLConnection {
    Sounds__29941098__8790747(Sounds__5160525 var1, URL var2, URL var3) {
        super(var2);
        this.f_5542887 = var1;
        this.f_9107641 = var3;
    }

    @Override
    public void connect() {
    }

    @Override
    public InputStream getInputStream() {
        return Sounds.m_3516925(this.f_5542887.f_6857229).getResource(this.f_9107641.getPath()).asStream();
    }
}

