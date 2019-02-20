package net.minecraft.resource.manager;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.pack.Pack;

public interface ResourceManager {
    @Environment(EnvType.CLIENT)
    Set<String> getNamespaces();

    Resource getResource(Identifier identifier) throws IOException;

    List<Resource> getResources(Identifier identifier) throws IOException;

    @Environment(EnvType.CLIENT)
    boolean m_12351820(Identifier identifier);

    Collection<Identifier> listResources(String string, Predicate<String> predicate);

    @Environment(EnvType.CLIENT)
    void add(Pack pack);
}

