import com.google.common.collect.ImmutableSet;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bwh implements bws {
    public static final Set a = ImmutableSet.of("minecraft");
    private final Map b;

    public bwh(Map var1) {
        this.b = var1;
    }

    @Override
    public InputStream a(bwp var1) {
        InputStream var2 = this.d(var1);
        if (var2 != null) {
            return var2;
        } else {
            InputStream var3 = this.c(var1);
            if (var3 != null) {
                return var3;
            } else {
                throw new FileNotFoundException(var1.a());
            }
        }
    }

    public InputStream c(bwp var1) {
        File var2 = (File)this.b.get(var1.toString());
        return var2 != null && var2.isFile() ? new FileInputStream(var2) : null;
    }

    private InputStream d(bwp var1) {
        return bwh.class.getResourceAsStream("/assets/minecraft/" + var1.a());
    }

    @Override
    public boolean b(bwp var1) {
        return this.d(var1) != null || this.b.containsKey(var1.toString());
    }

    @Override
    public Set c() {
        return a;
    }

    @Override
    public bxj a(bxl var1, String var2) {
        try {
            FileInputStream var3 = new FileInputStream((File)this.b.get("minecraft:pack.mcmeta"));
            return bwf.a(var1, var3, var2);
        } catch (RuntimeException var4) {
            return null;
        } catch (FileNotFoundException var5) {
            return null;
        }
    }

    @Override
    public BufferedImage a() {
        return ImageIO.read(bwh.class.getResourceAsStream("/" + new bwp("pack.png").a()));
    }

    @Override
    public String b() {
        return "Default";
    }
}

