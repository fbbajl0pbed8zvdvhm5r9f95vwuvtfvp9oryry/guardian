package net.minecraft.client.gl;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.ResourceFinder;
import net.minecraft.util.Identifier;

/**
 * Whether a vertex shader or a fragment shader.
 */
@Environment(EnvType.CLIENT)
public enum ShaderType {
    VERTEX("vertex", ".vsh"),
    FRAGMENT("fragment", ".fsh");

    private static final ShaderType[] VALUES = values();
    private final String name;
    private final String fileExtension;

    ShaderType(final String name, final String fileExtension) {
        this.name = name;
        this.fileExtension = fileExtension;
    }

    @Nullable
    public static ShaderType fromId(Identifier id) {
        for (ShaderType shaderType : VALUES) {
            if (id.getPath().endsWith(shaderType.fileExtension)) {
                return shaderType;
            }
        }

        return null;
    }

    public String getName() {
        return this.name;
    }

    public ResourceFinder createFinder() {
        return new ResourceFinder("shaders", this.fileExtension);
    }
}

