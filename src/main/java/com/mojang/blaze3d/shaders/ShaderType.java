package com.mojang.blaze3d.shaders;

import com.mojang.blaze3d.DontObfuscate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
@DontObfuscate
public enum ShaderType {
    VERTEX("vertex", ".vsh"),
    FRAGMENT("fragment", ".fsh");

    private static final ShaderType[] TYPES = values();
    private final String name;
    private final String extension;

    ShaderType(final String name, final String extension) {
        this.name = name;
        this.extension = extension;
    }

    @Nullable
    public static ShaderType byLocation(ResourceLocation location) {
        for (ShaderType shaderType : TYPES) {
            if (location.getPath().endsWith(shaderType.extension)) {
                return shaderType;
            }
        }

        return null;
    }

    public String getName() {
        return this.name;
    }

    public FileToIdConverter idConverter() {
        return new FileToIdConverter("shaders", this.extension);
    }
}

