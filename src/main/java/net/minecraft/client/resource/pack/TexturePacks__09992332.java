package net.minecraft.client.resource.pack;

import java.io.File;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.DownloadCallback;

@Environment(EnvType.CLIENT)
class TexturePacks__09992332 implements DownloadCallback {
    TexturePacks__09992332(TexturePacks var1) {
        this.f_73010149 = var1;
    }

    @Override
    public void fileAvailable(File var1) {
        if (TexturePacks.m_20491492(this.f_73010149)) {
            TexturePacks.m_95066216(this.f_73010149, new ZippedTexturePack(TexturePacks.m_11827043(this.f_73010149, var1), var1, TexturePacks.m_26592537()));
            TexturePacks.m_86026876(this.f_73010149).markTexturesDirty();
        }
    }
}

