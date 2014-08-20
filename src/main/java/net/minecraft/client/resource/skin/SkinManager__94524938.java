package net.minecraft.client.resource.skin;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.awt.image.BufferedImage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.HttpImageProcessor;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
class SkinManager__94524938 implements HttpImageProcessor {
    SkinManager__94524938(
        SkinManager var1, HttpImageProcessor var2, SkinManager__SkinTextureCallback var3, Type var4, Identifier var5, MinecraftProfileTexture var6
    ) {
        this.f_09229040 = var1;
        this.f_24705927 = var2;
        this.f_82331166 = var3;
        this.f_20928116 = var4;
        this.f_35740461 = var5;
        this.f_25252325 = var6;
    }

    @Override
    public BufferedImage process(BufferedImage var1) {
        if (this.f_24705927 != null) {
            var1 = this.f_24705927.process(var1);
        }

        return var1;
    }

    @Override
    public void onTextureDownloaded() {
        if (this.f_24705927 != null) {
            this.f_24705927.onTextureDownloaded();
        }

        if (this.f_82331166 != null) {
            this.f_82331166.textureAvailable(this.f_20928116, this.f_35740461, this.f_25252325);
        }
    }
}

