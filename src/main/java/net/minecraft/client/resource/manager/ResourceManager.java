package net.minecraft.client.resource.manager;

import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.Resource;

@Environment(EnvType.CLIENT)
public interface ResourceManager {
    Set getNamespaces();

    Resource getResource(Identifier identifier);

    List getResources(Identifier identifier);
}

