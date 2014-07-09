package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.manager.ResourceManager;

@Environment(EnvType.CLIENT)
public interface Texture {
    void pushFilter(boolean bl, boolean bl2);

    void popFilter();

    void load(ResourceManager resourceManager);

    int getGlId();
}

