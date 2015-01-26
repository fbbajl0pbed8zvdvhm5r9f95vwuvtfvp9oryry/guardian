package net.minecraft.client.texture;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.ResourceManager;

@Environment(EnvType.CLIENT)
public interface Texture {
    void pushFilter(boolean bilinear, boolean mipmap);

    void pop();

    void load(ResourceManager manager) throws IOException;

    int getGlId();
}

