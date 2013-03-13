package net.minecraft.client;

import java.io.File;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.TexturePackManager;
import net.minecraft.client.texture.ZipTexturePack;

@Environment(EnvType.CLIENT)
class TexturePackDownloadListener implements class_831 {
    TexturePackDownloadListener(TexturePackManager var1) {
        this.texturePackManager = var1;
    }

    @Override
    public void onDownload(File var1) {
        if (TexturePackManager.method_1679(this.texturePackManager)) {
            TexturePackManager.method_1680(
                this.texturePackManager,
                new ZipTexturePack(TexturePackManager.method_1681(this.texturePackManager, var1), var1, TexturePackManager.method_5248())
            );
            TexturePackManager.getClient(this.texturePackManager).method_2966();
        }
    }
}

