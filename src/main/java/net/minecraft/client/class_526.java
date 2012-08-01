package net.minecraft.client;

import java.net.HttpURLConnection;
import java.net.URL;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferedImageSkinProvider;
import net.minecraft.client.texture.PlayerSkinTexture;

@Environment(EnvType.CLIENT)
class class_526 extends Thread {
    class_526(PlayerSkinTexture var1, String var2, BufferedImageSkinProvider var3) {
        this.field_1875 = var1;
        this.field_1873 = var2;
        this.field_1874 = var3;
    }

    @Override
    public void run() {
        HttpURLConnection var1 = null;

        try {
            URL var2 = new URL(this.field_1873);
            var1 = (HttpURLConnection)var2.openConnection();
            var1.setDoInput(true);
            var1.setDoOutput(false);
            var1.connect();
            if (var1.getResponseCode() / 100 != 4) {
                if (this.field_1874 == null) {
                    this.field_1875.field_1869 = ImageIO.read(var1.getInputStream());
                } else {
                    this.field_1875.field_1869 = this.field_1874.parseSkin(ImageIO.read(var1.getInputStream()));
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

