package net.minecraft;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.awt.image.BufferedImage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferedImageSkinProvider;
import net.minecraft.client.texture.PlayerSkinProvider;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
class class_4841 implements BufferedImageSkinProvider {
    class_4841(PlayerSkinProvider var1, BufferedImageSkinProvider var2, class_1890 var3, Type var4, Identifier var5, MinecraftProfileTexture var6) {
        this.field_8125 = var1;
        this.field_8121 = var2;
        this.field_8122 = var3;
        this.field_8123 = var4;
        this.field_8124 = var5;
        this.field_11271 = var6;
    }

    @Override
    public BufferedImage parseSkin(BufferedImage var1) {
        if (this.field_8121 != null) {
            var1 = this.field_8121.parseSkin(var1);
        }

        return var1;
    }

    @Override
    public void setAvailable() {
        if (this.field_8121 != null) {
            this.field_8121.setAvailable();
        }

        if (this.field_8122 != null) {
            this.field_8122.method_7047(this.field_8123, this.field_8124, this.field_11271);
        }
    }
}

