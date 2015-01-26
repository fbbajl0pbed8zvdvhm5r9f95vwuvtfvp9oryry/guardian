package net.minecraft.client.resource.manager;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Resource;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public interface ResourceManager {
    Set<String> getNamespaces();

    Resource getResource(Identifier identifier) throws IOException;

    List<Resource> getResources(Identifier identifier) throws IOException;
}

