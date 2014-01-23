import com.google.common.collect.Lists;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class bvl extends bvh {
    private static final Logger c = LogManager.getLogger();
    public final List b;

    public bvl(String... var1) {
        this.b = Lists.newArrayList(var1);
    }

    @Override
    public void a(bwq var1) {
        this.c();
        BufferedImage var2 = null;

        try {
            for (String var4 : this.b) {
                if (var4 != null) {
                    InputStream var5 = var1.a(new bwp(var4)).b();
                    BufferedImage var6 = ImageIO.read(var5);
                    if (var2 == null) {
                        var2 = new BufferedImage(var6.getWidth(), var6.getHeight(), 2);
                    }

                    var2.getGraphics().drawImage(var6, 0, 0, null);
                }
            }
        } catch (IOException var7) {
            c.error("Couldn't load layered image", var7);
            return;
        }

        bwa.a(this.b(), var2);
    }
}

