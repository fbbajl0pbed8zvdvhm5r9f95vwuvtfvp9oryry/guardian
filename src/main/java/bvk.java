import java.awt.image.BufferedImage;
import java.net.HttpURLConnection;
import java.net.URL;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.io.FileUtils;

@Environment(EnvType.CLIENT)
class bvk extends Thread {
    bvk(bvj var1, String var2) {
        super(var2);
        this.a = var1;
    }

    @Override
    public void run() {
        HttpURLConnection var1 = null;
        bvj.e().debug("Downloading http texture from {} to {}", bvj.a(this.a), bvj.b(this.a));

        try {
            var1 = (HttpURLConnection)new URL(bvj.a(this.a)).openConnection(bby.B().O());
            var1.setDoInput(true);
            var1.setDoOutput(false);
            var1.connect();
            if (var1.getResponseCode() / 100 == 2) {
                BufferedImage var2;
                if (bvj.b(this.a) != null) {
                    FileUtils.copyInputStreamToFile(var1.getInputStream(), bvj.b(this.a));
                    var2 = ImageIO.read(bvj.b(this.a));
                } else {
                    var2 = ImageIO.read(var1.getInputStream());
                }

                if (bvj.c(this.a) != null) {
                    var2 = bvj.c(this.a).a(var2);
                }

                this.a.a(var2);
                return;
            }
        } catch (Exception var6) {
            bvj.e().error("Couldn't download http texture", var6);
            return;
        } finally {
            if (var1 != null) {
                var1.disconnect();
            }
        }
    }
}

