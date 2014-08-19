package net.minecraft.client.resource.skin;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.awt.image.BufferedImage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.HttpImageProcessor;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
class SkinManager__7829140 implements HttpImageProcessor {
    SkinManager__7829140(
        SkinManager var1, HttpImageProcessor var2, SkinManager__SkinTextureCallback var3, Type var4, Identifier var5, MinecraftProfileTexture var6
    ) {
        this.f_9569887 = var1;
        this.f_5273837 = var2;
        this.f_2723761 = var3;
        this.f_6465187 = var4;
        this.f_0272072 = var5;
        this.f_6422942 = var6;
    }

    @Override
    public BufferedImage process(BufferedImage var1) {
        if (this.f_5273837 != null) {
            var1 = this.f_5273837.process(var1);
        }

        return var1;
    }

    @Override
    public void onTextureDownloaded() {
        if (this.f_5273837 != null) {
            this.f_5273837.onTextureDownloaded();
        }

        if (this.f_2723761 != null) {
            this.f_2723761.textureAvailable(this.f_6465187, this.f_0272072, this.f_6422942);
        }
    }
}

