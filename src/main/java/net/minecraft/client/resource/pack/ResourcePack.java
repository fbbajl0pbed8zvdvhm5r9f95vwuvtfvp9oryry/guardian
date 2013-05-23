package net.minecraft.client.resource.pack;

import java.io.InputStream;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;

@Environment(EnvType.CLIENT)
public interface ResourcePack {
    InputStream getResource(Identifier identifier);

    boolean hasResource(Identifier identifier);

    List getNamespaces();
}

