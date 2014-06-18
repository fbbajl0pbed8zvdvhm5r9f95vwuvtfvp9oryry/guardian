package net.minecraft.client.render.texture;

import java.awt.image.BufferedImage;
import java.net.HttpURLConnection;
import java.net.URL;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import org.apache.commons.io.FileUtils;

@Environment(EnvType.CLIENT)
class HttpTexture__34366662 extends Thread {
    HttpTexture__34366662(HttpTexture var1, String var2) {
        super(var2);
        this.f_67917914 = var1;
    }

    @Override
    public void run() {
        HttpURLConnection var1 = null;
        HttpTexture.getLogger().debug("Downloading http texture from {} to {}", HttpTexture.getUrl(this.f_67917914), HttpTexture.m_49106034(this.f_67917914));

        try {
            var1 = (HttpURLConnection)new URL(HttpTexture.getUrl(this.f_67917914)).openConnection(Minecraft.getInstance().getNetworkProxy());
            var1.setDoInput(true);
            var1.setDoOutput(false);
            var1.connect();
            if (var1.getResponseCode() / 100 == 2) {
                BufferedImage var2;
                if (HttpTexture.m_49106034(this.f_67917914) != null) {
                    FileUtils.copyInputStreamToFile(var1.getInputStream(), HttpTexture.m_49106034(this.f_67917914));
                    var2 = ImageIO.read(HttpTexture.m_49106034(this.f_67917914));
                } else {
                    var2 = TextureUtil.readImage(var1.getInputStream());
                }

                if (HttpTexture.getSkinProvider(this.f_67917914) != null) {
                    var2 = HttpTexture.getSkinProvider(this.f_67917914).process(var2);
                }

                this.f_67917914.setImage(var2);
                return;
            }
        } catch (Exception var6) {
            HttpTexture.getLogger().error("Couldn't download http texture", var6);
            return;
        } finally {
            if (var1 != null) {
                var1.disconnect();
            }
        }
    }
}

