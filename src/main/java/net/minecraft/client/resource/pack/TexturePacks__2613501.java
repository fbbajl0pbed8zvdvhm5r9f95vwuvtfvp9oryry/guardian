package net.minecraft.client.resource.pack;

import java.io.File;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.DownloadCallback;

@Environment(EnvType.CLIENT)
class TexturePacks__2613501 implements DownloadCallback {
    TexturePacks__2613501(TexturePacks var1) {
        this.f_7852772 = var1;
    }

    @Override
    public void fileAvailable(File var1) {
        if (TexturePacks.m_8292902(this.f_7852772)) {
            TexturePacks.m_6909465(this.f_7852772, new ZippedTexturePack(TexturePacks.m_1220267(this.f_7852772, var1), var1));
            TexturePacks.m_5397757(this.f_7852772).markTexturesDirty();
        }
    }
}

