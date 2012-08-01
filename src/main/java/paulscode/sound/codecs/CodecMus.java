package paulscode.sound.codecs;

import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class CodecMus extends CodecJOrbis {
    @Override
    protected InputStream openInputStream() {
        return new CodecMus__MusInputStream(this, this.url, this.urlConnection.getInputStream());
    }
}

