package net.minecraft.client.texture;

import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface ITexturePack {
    void method_1669(net.minecraft.client.TextureManager textureManager);

    void bindIcon(net.minecraft.client.TextureManager textureManager);

    InputStream method_5245(String string, boolean bl);

    InputStream openStream(String path);

    String method_1671();

    String getName();

    String getDescription();

    String method_1675();

    boolean method_5246(String string, boolean bl);

    boolean method_5247();
}

