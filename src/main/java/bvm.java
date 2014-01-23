import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class bvm extends bvh {
    private static final Logger c = LogManager.getLogger();
    protected final bwp b;

    public bvm(bwp var1) {
        this.b = var1;
    }

    @Override
    public void a(bwq var1) {
        this.c();
        InputStream var2 = null;

        try {
            bwo var3 = var1.a(this.b);
            var2 = var3.b();
            BufferedImage var4 = ImageIO.read(var2);
            boolean var5 = false;
            boolean var6 = false;
            if (var3.c()) {
                try {
                    bxx var7 = (bxx)var3.a("texture");
                    if (var7 != null) {
                        var5 = var7.a();
                        var6 = var7.b();
                    }
                } catch (RuntimeException var11) {
                    c.warn("Failed reading metadata of: " + this.b, var11);
                }
            }

            bwa.a(this.b(), var4, var5, var6);
        } finally {
            if (var2 != null) {
                var2.close();
            }
        }
    }
}

