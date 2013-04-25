package net.minecraft.client.render.texture;

import java.net.HttpURLConnection;
import java.net.URL;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
class HttpTexture__34366662 extends Thread {
    HttpTexture__34366662(HttpTexture var1, String var2, HttpImageProcessor var3) {
        this.f_67917914 = var1;
        this.f_17044395 = var2;
        this.f_54623519 = var3;
    }

    @Override
    public void run() {
        HttpURLConnection var1 = null;

        try {
            URL var2 = new URL(this.f_17044395);
            var1 = (HttpURLConnection)var2.openConnection(Minecraft.getInstance().getNetworkProxy());
            var1.setDoInput(true);
            var1.setDoOutput(false);
            var1.connect();
            if (var1.getResponseCode() / 100 != 4) {
                if (this.f_54623519 == null) {
                    this.f_67917914.image = ImageIO.read(var1.getInputStream());
                } else {
                    this.f_67917914.image = this.f_54623519.process(ImageIO.read(var1.getInputStream()));
                }

                return;
            }
        } catch (Exception var6) {
            var6.printStackTrace();
            return;
        } finally {
            var1.disconnect();
        }
    }
}

