package net.minecraft.client;

import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import paulscode.sound.codecs.CodecJOrbis;

@Environment(EnvType.CLIENT)
public class class_619 extends CodecJOrbis {
    @Override
    protected InputStream openInputStream() {
        return new class_620(this, this.url, this.urlConnection.getInputStream());
    }
}

