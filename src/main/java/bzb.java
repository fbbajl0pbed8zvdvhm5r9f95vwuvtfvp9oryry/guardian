import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class bzb extends URLStreamHandler {
    bzb(bwp var1) {
        this.a = var1;
    }

    @Override
    protected URLConnection openConnection(URL var1) {
        return new bzc(this, var1);
    }
}

