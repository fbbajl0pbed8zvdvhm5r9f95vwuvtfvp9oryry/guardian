package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.manager.ResourceManager;

@Environment(EnvType.CLIENT)
public interface Texture {
    void load(ResourceManager resourceManager);

    int getGlId();
}

