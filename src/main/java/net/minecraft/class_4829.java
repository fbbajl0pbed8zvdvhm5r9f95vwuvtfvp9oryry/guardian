package net.minecraft;

import java.awt.image.BufferedImage;
import java.net.HttpURLConnection;
import java.net.URL;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.PlayerSkinTexture;
import net.minecraft.client.texture.TextureUtil;
import org.apache.commons.io.FileUtils;

@Environment(EnvType.CLIENT)
class class_4829 extends Thread {
    class_4829(PlayerSkinTexture var1, String var2) {
        super(var2);
        this.field_8082 = var1;
    }

    @Override
    public void run() {
        HttpURLConnection var1 = null;
        PlayerSkinTexture.method_6996()
            .debug("Downloading http texture from {} to {}", PlayerSkinTexture.method_5820(this.field_8082), PlayerSkinTexture.method_6995(this.field_8082));

        try {
            var1 = (HttpURLConnection)new URL(PlayerSkinTexture.method_5820(this.field_8082)).openConnection(MinecraftClient.getInstance().getNetworkProxy());
            var1.setDoInput(true);
            var1.setDoOutput(false);
            var1.connect();
            if (var1.getResponseCode() / 100 == 2) {
                BufferedImage var2;
                if (PlayerSkinTexture.method_6995(this.field_8082) != null) {
                    FileUtils.copyInputStreamToFile(var1.getInputStream(), PlayerSkinTexture.method_6995(this.field_8082));
                    var2 = ImageIO.read(PlayerSkinTexture.method_6995(this.field_8082));
                } else {
                    var2 = TextureUtil.create(var1.getInputStream());
                }

                if (PlayerSkinTexture.method_5822(this.field_8082) != null) {
                    var2 = PlayerSkinTexture.method_5822(this.field_8082).parseSkin(var2);
                }

                this.field_8082.method_6994(var2);
                return;
            }
        } catch (Exception var6) {
            PlayerSkinTexture.method_6996().error("Couldn't download http texture", var6);
            return;
        } finally {
            if (var1 != null) {
                var1.disconnect();
            }
        }
    }
}

