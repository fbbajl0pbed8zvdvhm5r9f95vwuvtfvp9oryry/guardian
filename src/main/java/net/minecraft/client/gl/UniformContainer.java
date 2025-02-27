package net.minecraft.client.gl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface UniformContainer {
    boolean hasUniform(String name);

    boolean isValid();
}

