package net.minecraft.client.sound;

import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;

@Environment(EnvType.CLIENT)
class Sounds__29941098__57038980 extends URLConnection {
    private final Identifier location;

    private Sounds__29941098__57038980(Sounds var1, URL var2) {
        super(var2);
        this.f_66778620 = var1;
        this.location = new Identifier(var2.getPath());
    }

    @Override
    public void connect() {
    }

    @Override
    public InputStream getInputStream() {
        return Sounds.m_85556963(this.f_66778620).getResource(this.location).asStream();
    }
}

