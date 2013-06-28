package net.minecraft.resource;

import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public interface ResourceManager {
    Set getAllNamespaces();

    Resource getResource(Identifier id);

    List getAllResources(Identifier id);
}

