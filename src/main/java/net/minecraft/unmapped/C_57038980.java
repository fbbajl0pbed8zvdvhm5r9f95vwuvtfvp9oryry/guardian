package net.minecraft.unmapped;

import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.sound.Sounds;

@Environment(EnvType.CLIENT)
class C_57038980 extends URLConnection {
    private final Identifier f_13096892;

    private C_57038980(Sounds var1, URL var2) {
        super(var2);
        this.f_66778620 = var1;
        this.f_13096892 = new Identifier(var2.getPath());
    }

    @Override
    public void connect() {
    }

    @Override
    public InputStream getInputStream() {
        return Sounds.m_85556963(this.f_66778620).getResource(this.f_13096892).asStream();
    }
}

