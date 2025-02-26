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
public enum Type {
    VERTEX("vertex", ".vsh"),
    FRAGMENT("fragment", ".fsh");

    private static final Type[] VALUES = values();
    private final String name;
    private final String fileExtension;

    Type(final String name, final String extension) {
        this.name = name;
        this.fileExtension = extension;
    }

    @Nullable
    public static Type fromId(Identifier id) {
        for (Type type : VALUES) {
            if (id.getPath().endsWith(type.fileExtension)) {
                return type;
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

