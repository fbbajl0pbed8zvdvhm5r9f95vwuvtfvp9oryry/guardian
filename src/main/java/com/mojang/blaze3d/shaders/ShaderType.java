package com.mojang.blaze3d.shaders;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.ResourceFinder;
import net.minecraft.util.Identifier;
import net.minecraft.util.annotation.DeobfuscateClass;

@Environment(EnvType.CLIENT)
@DeobfuscateClass
public enum ShaderType {
    VERTEX("vertex", ".vsh"),
    FRAGMENT("fragment", ".fsh");

    private static final ShaderType[] TYPES = values();
    private final String name;
    private final String extension;

    ShaderType(final String string, final String string2) {
        this.name = string;
        this.extension = string2;
    }

    @Nullable
    public static ShaderType byLocation(Identifier identifier) {
        for (ShaderType shaderType : TYPES) {
            if (identifier.getPath().endsWith(shaderType.extension)) {
                return shaderType;
            }
        }

        return null;
    }

    public String getName() {
        return this.name;
    }

    public ResourceFinder idConverter() {
        return new ResourceFinder("shaders", this.extension);
    }
}

