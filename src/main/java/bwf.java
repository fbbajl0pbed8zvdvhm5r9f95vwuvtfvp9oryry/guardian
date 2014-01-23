import com.google.common.base.Charsets;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public abstract class bwf implements bws {
    private static final Logger b = LogManager.getLogger();
    protected final File a;

    public bwf(File var1) {
        this.a = var1;
    }

    private static String c(bwp var0) {
        return String.format("%s/%s/%s", "assets", var0.b(), var0.a());
    }

    protected static String a(File var0, File var1) {
        return var0.toURI().relativize(var1.toURI()).getPath();
    }

    @Override
    public InputStream a(bwp var1) {
        return this.a(c(var1));
    }

    @Override
    public boolean b(bwp var1) {
        return this.b(c(var1));
    }

    protected abstract InputStream a(String string);

    protected abstract boolean b(String string);

    protected void c(String var1) {
        b.warn("ResourcePack: ignored non-lowercase namespace: %s in %s", var1, this.a);
    }

    @Override
    public bxj a(bxl var1, String var2) {
        return a(var1, this.a("pack.mcmeta"), var2);
    }

    static bxj a(bxl var0, InputStream var1, String var2) {
        JsonObject var3 = null;
        BufferedReader var4 = null;

        try {
            var4 = new BufferedReader(new InputStreamReader(var1, Charsets.UTF_8));
            var3 = new JsonParser().parse(var4).getAsJsonObject();
        } catch (RuntimeException var9) {
            throw new JsonParseException(var9);
        } finally {
            IOUtils.closeQuietly(var4);
        }

        return var0.a(var2, var3);
    }

    @Override
    public BufferedImage a() {
        return ImageIO.read(this.a("pack.png"));
    }

    @Override
    public String b() {
        return this.a.getName();
    }
}

