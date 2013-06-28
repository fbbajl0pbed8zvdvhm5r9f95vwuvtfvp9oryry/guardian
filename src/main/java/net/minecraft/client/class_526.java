package net.minecraft.client;

import java.awt.image.BufferedImage;
import java.net.HttpURLConnection;
import java.net.URL;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.PlayerSkinTexture;

@Environment(EnvType.CLIENT)
class class_526 extends Thread {
    class_526(PlayerSkinTexture var1) {
        this.field_1875 = var1;
    }

    @Override
    public void run() {
        HttpURLConnection var1 = null;

        try {
            var1 = (HttpURLConnection)new URL(PlayerSkinTexture.method_5820(this.field_1875)).openConnection(MinecraftClient.getInstance().getNetworkProxy());
            var1.setDoInput(true);
            var1.setDoOutput(false);
            var1.connect();
            if (var1.getResponseCode() / 100 == 2) {
                BufferedImage var2 = ImageIO.read(var1.getInputStream());
                if (PlayerSkinTexture.method_5822(this.field_1875) != null) {
                    var2 = PlayerSkinTexture.method_5822(this.field_1875).parseSkin(var2);
                }

                this.field_1875.method_5821(var2);
                return;
            }
        } catch (Exception var6) {
            var6.printStackTrace();
            return;
        } finally {
            if (var1 != null) {
                var1.disconnect();
            }
        }
    }
}

