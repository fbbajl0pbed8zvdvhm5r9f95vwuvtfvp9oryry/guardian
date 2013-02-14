package net.minecraft.client.render.texture.HttpTexture$net.minecraft.client.render.texture;

import java.net.HttpURLConnection;
import java.net.URL;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.HttpImageProcessor;
import net.minecraft.client.render.texture.HttpTexture;

@Environment(EnvType.CLIENT)
class HttpTexture__1 extends Thread {
    HttpTexture__1(HttpTexture var1, String var2, HttpImageProcessor var3) {
        this.f_7124740 = var1;
        this.f_4140703 = var2;
        this.f_3368629 = var3;
    }

    @Override
    public void run() {
        HttpURLConnection var1 = null;

        try {
            URL var2 = new URL(this.f_4140703);
            var1 = (HttpURLConnection)var2.openConnection();
            var1.setDoInput(true);
            var1.setDoOutput(false);
            var1.connect();
            if (var1.getResponseCode() / 100 != 4) {
                if (this.f_3368629 == null) {
                    this.f_7124740.image = ImageIO.read(var1.getInputStream());
                } else {
                    this.f_7124740.image = this.f_3368629.process(ImageIO.read(var1.getInputStream()));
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

