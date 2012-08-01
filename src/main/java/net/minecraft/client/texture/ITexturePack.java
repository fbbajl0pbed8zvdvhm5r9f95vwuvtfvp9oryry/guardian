package net.minecraft.client.texture;

import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.TextureManager;

@Environment(EnvType.CLIENT)
public interface ITexturePack {
    void method_1669(TextureManager textureManager);

    void bindIcon(TextureManager textureManager);

    InputStream openStream(String path);

    String method_1671();

    String getName();

    String getDescription();

    String method_1675();

    int getResolution();
}

