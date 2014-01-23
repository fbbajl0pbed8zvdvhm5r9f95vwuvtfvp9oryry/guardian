import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bzc extends URLConnection {
    bzc(bzb var1, URL var2) {
        super(var2);
        this.a = var1;
    }

    @Override
    public void connect() {
    }

    @Override
    public InputStream getInputStream() {
        return bby.B().Q().a(this.a.a).b();
    }
}

