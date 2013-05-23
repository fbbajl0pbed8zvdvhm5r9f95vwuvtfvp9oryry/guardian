package net.minecraft.client.resource;

import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface Resource {
    InputStream asStream();

    boolean hasMetadata();
}

