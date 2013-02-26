package net.minecraft.client.resource.pack;

import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureManager;

@Environment(EnvType.CLIENT)
public interface TexturePack {
    void unload(TextureManager textureManager);

    void bindIcon(TextureManager textureManager);

    InputStream getResource(String string, boolean bl);

    InputStream getResource(String string);

    String getKey();

    String getName();

    String getDescriptionLine1();

    String getDescriptionLine2();

    boolean hasResource(String string, boolean bl);

    int getResolution();

    boolean isCompatible();
}

