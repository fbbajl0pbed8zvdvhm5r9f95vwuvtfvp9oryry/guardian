package net.minecraft.client;

import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundLoader;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
class class_1686 extends URLConnection {
    private final Identifier field_6683;

    private class_1686(SoundLoader var1, URL var2) {
        super(var2);
        this.field_6682 = var1;
        this.field_6683 = new Identifier(var2.getPath());
    }

    @Override
    public void connect() {
    }

    @Override
    public InputStream getInputStream() {
        return SoundLoader.method_5993(this.field_6682).getResource(this.field_6683).getInputStream();
    }
}

