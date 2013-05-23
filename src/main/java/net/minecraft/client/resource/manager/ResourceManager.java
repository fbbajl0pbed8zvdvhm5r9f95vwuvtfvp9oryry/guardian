package net.minecraft.client.resource.manager;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.Resource;

@Environment(EnvType.CLIENT)
public interface ResourceManager {
    Resource getResource(Identifier identifier);

    Resource getResource(String string);
}

